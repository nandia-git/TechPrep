package lld.orderbook;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

enum Side { BUY, SELL }

// Intrusive Doubly-Linked List Node inside each PriceLevel enables true O(1) cancelOrder!
class Order {
    final String orderId;
    final Side side;
    final long pricePaise;
    long remainingQty;
    Order prev, next;

    Order(String orderId, Side side, long pricePaise, long qty) {
        this.orderId = orderId;
        this.side = side;
        this.pricePaise = pricePaise;
        this.remainingQty = qty;
    }
}

class PriceLevelQueue {
    private Order head, tail;

    boolean isEmpty() { return head == null; }
    Order peekFirst() { return head; }

    void addLast(Order o) {
        o.prev = tail;
        o.next = null;
        if (tail != null) tail.next = o;
        else head = o;
        tail = o;
    }

    // O(1) unlink from anywhere in the price level!
    void remove(Order o) {
        if (o.prev != null) o.prev.next = o.next;
        else head = o.next;
        if (o.next != null) o.next.prev = o.prev;
        else tail = o.prev;
        o.prev = null;
        o.next = null;
    }
}

record Trade(String buyOrderId, String sellOrderId, long pricePaise, long qty) {}

// Price-Time Priority Limit Order Book (O(log P) best price + O(1) intrusive DLL cancel!)
class LimitOrderBook {
    private final TreeMap<Long, PriceLevelQueue> bids = new TreeMap<>(Comparator.reverseOrder());
    private final TreeMap<Long, PriceLevelQueue> asks = new TreeMap<>();
    private final Map<String, Order> activeOrders = new HashMap<>();

    public synchronized List<Trade> placeLimitOrder(Order incoming) {
        List<Trade> trades = new ArrayList<>();
        TreeMap<Long, PriceLevelQueue> oppBook = incoming.side == Side.BUY ? asks : bids;

        while (incoming.remainingQty > 0 && !oppBook.isEmpty()) {
            long bestPrice = oppBook.firstKey();
            boolean priceCrosses = incoming.side == Side.BUY
                ? incoming.pricePaise >= bestPrice
                : incoming.pricePaise <= bestPrice;
            if (!priceCrosses) break;

            PriceLevelQueue queue = oppBook.get(bestPrice);
            while (incoming.remainingQty > 0 && !queue.isEmpty()) {
                Order resting = queue.peekFirst();
                long matched = Math.min(incoming.remainingQty, resting.remainingQty);
                incoming.remainingQty -= matched;
                resting.remainingQty -= matched;

                String buyId = incoming.side == Side.BUY ? incoming.orderId : resting.orderId;
                String sellId = incoming.side == Side.SELL ? incoming.orderId : resting.orderId;
                trades.add(new Trade(buyId, sellId, bestPrice, matched));

                if (resting.remainingQty == 0) {
                    queue.remove(resting);
                    activeOrders.remove(resting.orderId);
                }
            }
            if (queue.isEmpty()) oppBook.remove(bestPrice);
        }

        if (incoming.remainingQty > 0) {
            TreeMap<Long, PriceLevelQueue> ownBook = incoming.side == Side.BUY ? bids : asks;
            ownBook.computeIfAbsent(incoming.pricePaise, p -> new PriceLevelQueue()).addLast(incoming);
            activeOrders.put(incoming.orderId, incoming);
        }
        return trades;
    }

    // True O(1) unlink from PriceLevelQueue + O(log P) map removal only if price level becomes empty
    public synchronized boolean cancelOrder(String orderId) {
        Order o = activeOrders.remove(orderId);
        if (o == null) return false;
        TreeMap<Long, PriceLevelQueue> ownBook = o.side == Side.BUY ? bids : asks;
        PriceLevelQueue q = ownBook.get(o.pricePaise);
        if (q != null) {
            q.remove(o);
            if (q.isEmpty()) ownBook.remove(o.pricePaise);
        }
        return true;
    }
}

public class OrderMatchingEngineDemo {
    public static void main(String[] args) throws InterruptedException {
        LimitOrderBook book = new LimitOrderBook();
        book.placeLimitOrder(new Order("S1", Side.SELL, 100_00L, 10));
        book.placeLimitOrder(new Order("S2", Side.SELL, 100_00L, 5)); // Same price, later time
        book.placeLimitOrder(new Order("S3", Side.SELL, 101_00L, 10));

        // Incoming BUY for 12 shares @ 100.50 -> must fill 10 from S1, then 2 from S2 (Price-Time Priority!)
        List<Trade> trades = book.placeLimitOrder(new Order("B1", Side.BUY, 100_50L, 12));
        if (trades.size() != 2 || !trades.get(0).sellOrderId().equals("S1") || trades.get(0).qty() != 10
            || !trades.get(1).sellOrderId().equals("S2") || trades.get(1).qty() != 2) {
            throw new AssertionError("Price-Time Priority failed: " + trades);
        }
        if (!book.cancelOrder("S3") || book.cancelOrder("S3")) {
            throw new AssertionError("O(1) cancel idempotency failed");
        }

        // Concurrent submission & cancel stress test (16 threads)
        LimitOrderBook stress = new LimitOrderBook();
        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch done = new CountDownLatch(16);
        AtomicInteger totalTrades = new AtomicInteger(0);
        for (int t = 0; t < 16; t++) {
            final int tid = t;
            pool.submit(() -> {
                try {
                    for (int i = 0; i < 200; i++) {
                        Side s = (tid % 2 == 0) ? Side.BUY : Side.SELL;
                        String oid = "O-" + tid + "-" + i;
                        totalTrades.addAndGet(stress.placeLimitOrder(new Order(oid, s, 100_00L + (i % 5) * 10L, 5)).size());
                        if (i % 4 == 0) stress.cancelOrder(oid);
                    }
                } finally { done.countDown(); }
            });
        }
        done.await();
        pool.shutdown();
        if (totalTrades.get() == 0) throw new AssertionError("Expected concurrent trades!");
        System.out.println("PASS [OrderMatchingEngineDemo]: Price-Time Priority + O(1) intrusive DLL cancel + 16-thread stress (" + totalTrades.get() + " trades).");
    }
}

package lld.orderbook;

import java.util.*;

enum Side { BUY, SELL }

class Order {
    final String orderId;
    final Side side;
    final long pricePaise;
    long remainingQty;

    Order(String orderId, Side side, long pricePaise, long qty) {
        this.orderId = orderId;
        this.side = side;
        this.pricePaise = pricePaise;
        this.remainingQty = qty;
    }
}

record Trade(String buyOrderId, String sellOrderId, long pricePaise, long qty) {}

// Price-Time Priority Limit Order Book (Single-threaded matching engine design like LMAX / NSE)
class LimitOrderBook {
    // Bids: Highest price first; Asks: Lowest price first
    private final TreeMap<Long, ArrayDeque<Order>> bids = new TreeMap<>(Comparator.reverseOrder());
    private final TreeMap<Long, ArrayDeque<Order>> asks = new TreeMap<>();
    private final Map<String, Order> activeOrders = new HashMap<>();

    public synchronized List<Trade> placeLimitOrder(Order incoming) {
        List<Trade> trades = new ArrayList<>();
        TreeMap<Long, ArrayDeque<Order>> oppBook = incoming.side == Side.BUY ? asks : bids;

        while (incoming.remainingQty > 0 && !oppBook.isEmpty()) {
            long bestPrice = oppBook.firstKey();
            boolean priceCrosses = incoming.side == Side.BUY
                ? incoming.pricePaise >= bestPrice
                : incoming.pricePaise <= bestPrice;
            if (!priceCrosses) break;

            ArrayDeque<Order> queue = oppBook.get(bestPrice);
            while (incoming.remainingQty > 0 && !queue.isEmpty()) {
                Order resting = queue.peekFirst();
                long matched = Math.min(incoming.remainingQty, resting.remainingQty);
                incoming.remainingQty -= matched;
                resting.remainingQty -= matched;

                String buyId = incoming.side == Side.BUY ? incoming.orderId : resting.orderId;
                String sellId = incoming.side == Side.SELL ? incoming.orderId : resting.orderId;
                trades.add(new Trade(buyId, sellId, bestPrice, matched));

                if (resting.remainingQty == 0) {
                    queue.pollFirst();
                    activeOrders.remove(resting.orderId);
                }
            }
            if (queue.isEmpty()) oppBook.remove(bestPrice);
        }

        if (incoming.remainingQty > 0) {
            TreeMap<Long, ArrayDeque<Order>> ownBook = incoming.side == Side.BUY ? bids : asks;
            ownBook.computeIfAbsent(incoming.pricePaise, p -> new ArrayDeque<>()).addLast(incoming);
            activeOrders.put(incoming.orderId, incoming);
        }
        return trades;
    }

    public synchronized boolean cancelOrder(String orderId) {
        Order o = activeOrders.remove(orderId);
        if (o == null) return false;
        TreeMap<Long, ArrayDeque<Order>> ownBook = o.side == Side.BUY ? bids : asks;
        ArrayDeque<Order> q = ownBook.get(o.pricePaise);
        if (q != null) {
            q.remove(o);
            if (q.isEmpty()) ownBook.remove(o.pricePaise);
        }
        return true;
    }
}

public class OrderMatchingEngineDemo {
    public static void main(String[] args) {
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
        if (!book.cancelOrder("S3")) throw new AssertionError("Cancel S3 failed");
        System.out.println("PASS [OrderMatchingEngineDemo]: Price-Time Priority matched -> " + trades);
    }
}

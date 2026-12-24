package lld.bookmyshow;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

enum SeatStatus { AVAILABLE, HELD, BOOKED }

record SeatHold(String holdId, String showId, String seatId, String userId, Instant expiresAt) {}
record Booking(String bookingId, String showId, String seatId, String userId, Instant confirmedAt) {}

class ShowSeat {
    final String seatId;
    private SeatStatus status = SeatStatus.AVAILABLE;
    private SeatHold activeHold;
    final ReentrantLock lock = new ReentrantLock();

    ShowSeat(String seatId) { this.seatId = seatId; }

    // Lazy expiry check inside lock: safe even if background sweeper lags!
    SeatStatus effectiveStatus(Instant now) {
        if (status == SeatStatus.HELD && activeHold != null && !now.isBefore(activeHold.expiresAt())) {
            status = SeatStatus.AVAILABLE;
            activeHold = null;
        }
        return status;
    }

    SeatHold applyHoldUnlocked(String showId, String userId, Instant now, Duration ttl) {
        SeatHold hold = new SeatHold("HLD-" + UUID.randomUUID().toString().substring(0, 8),
            showId, seatId, userId, now.plus(ttl));
        this.status = SeatStatus.HELD;
        this.activeHold = hold;
        return hold;
    }

    Optional<SeatHold> tryHold(String showId, String userId, Instant now, Duration ttl) {
        lock.lock();
        try {
            if (effectiveStatus(now) != SeatStatus.AVAILABLE) return Optional.empty();
            return Optional.of(applyHoldUnlocked(showId, userId, now, ttl));
        } finally {
            lock.unlock();
        }
    }

    Optional<Booking> confirmHold(String holdId, String userId, Instant now) {
        lock.lock();
        try {
            if (effectiveStatus(now) != SeatStatus.HELD) return Optional.empty();
            if (!activeHold.holdId().equals(holdId) || !activeHold.userId().equals(userId)) {
                return Optional.empty();
            }
            String showId = activeHold.showId();
            this.status = SeatStatus.BOOKED;
            this.activeHold = null;
            return Optional.of(new Booking("BKG-" + UUID.randomUUID().toString().substring(0, 8),
                showId, seatId, userId, now));
        } finally {
            lock.unlock();
        }
    }
}

class BookingService {
    private final Map<String, Map<String, ShowSeat>> shows = new ConcurrentHashMap<>();
    private final Clock clock;

    BookingService(Clock clock) { this.clock = clock; }

    void createShow(String showId, List<String> seatIds) {
        Map<String, ShowSeat> seatMap = new ConcurrentHashMap<>();
        for (String id : seatIds) seatMap.put(id, new ShowSeat(id));
        shows.put(showId, seatMap);
    }

    private ShowSeat requireSeat(String showId, String seatId) {
        Map<String, ShowSeat> seatMap = shows.get(showId);
        if (seatMap == null) throw new IllegalArgumentException("Unknown showId: " + showId);
        ShowSeat seat = seatMap.get(seatId);
        if (seat == null) throw new IllegalArgumentException("Unknown seatId: " + seatId + " in show " + showId);
        return seat;
    }

    Optional<SeatHold> holdSeat(String showId, String seatId, String userId, Duration ttl) {
        return requireSeat(showId, seatId).tryHold(showId, userId, clock.instant(), ttl);
    }

    // Deadlock-free atomic multi-seat hold: ALWAYS sort seatIds lexicographically before locking!
    List<SeatHold> holdSeats(String showId, List<String> seatIds, String userId, Duration ttl) {
        if (seatIds == null || seatIds.isEmpty()) throw new IllegalArgumentException("seatIds cannot be empty");
        List<String> sortedIds = seatIds.stream().distinct().sorted().toList();
        List<ShowSeat> targets = sortedIds.stream().map(id -> requireSeat(showId, id)).toList();

        List<ShowSeat> acquired = new ArrayList<>(targets.size());
        try {
            for (ShowSeat seat : targets) {
                seat.lock.lock();
                acquired.add(seat);
            }
            Instant now = clock.instant();
            for (ShowSeat seat : targets) {
                if (seat.effectiveStatus(now) != SeatStatus.AVAILABLE) {
                    return List.of(); // All-or-nothing atomicity
                }
            }
            List<SeatHold> holds = new ArrayList<>(targets.size());
            for (ShowSeat seat : targets) {
                holds.add(seat.applyHoldUnlocked(showId, userId, now, ttl));
            }
            return holds;
        } finally {
            for (int i = acquired.size() - 1; i >= 0; i--) {
                acquired.get(i).lock.unlock();
            }
        }
    }

    Optional<Booking> confirmBooking(String showId, String seatId, String holdId, String userId) {
        return requireSeat(showId, seatId).confirmHold(holdId, userId, clock.instant());
    }
}

class MutableClock extends Clock {
    private final AtomicReference<Instant> now;
    MutableClock(Instant start) { this.now = new AtomicReference<>(start); }
    void advance(Duration d) { now.updateAndGet(t -> t.plus(d)); }
    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { return this; }
    @Override public Instant instant() { return now.get(); }
}

public class BookMyShowDemo {
    public static void main(String[] args) throws InterruptedException {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T12:00:00Z"));
        BookingService service = new BookingService(clock);
        service.createShow("COLDPLAY-MUM", List.of("A1", "A2", "A3", "A4"));

        // 1. 50-thread race for the same seat A1
        int threads = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger holdWins = new AtomicInteger(0);
        AtomicReference<SeatHold> winningHold = new AtomicReference<>();

        for (int i = 0; i < threads; i++) {
            final String user = "U-" + i;
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    service.holdSeat("COLDPLAY-MUM", "A1", user, Duration.ofMinutes(10)).ifPresent(h -> {
                        holdWins.incrementAndGet();
                        winningHold.set(h);
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        ready.await();
        start.countDown();
        done.await();
        pool.shutdown();

        if (holdWins.get() != 1) throw new AssertionError("Double hold! Wins=" + holdWins.get());

        // 2. Advance clock past 10-min TTL -> old hold MUST fail to confirm, new user can acquire!
        clock.advance(Duration.ofMinutes(11));
        SeatHold expired = winningHold.get();
        if (service.confirmBooking("COLDPLAY-MUM", "A1", expired.holdId(), expired.userId()).isPresent()) {
            throw new AssertionError("Expired hold was wrongly confirmed!");
        }
        SeatHold secondHold = service.holdSeat("COLDPLAY-MUM", "A1", "U-LATE", Duration.ofMinutes(10))
            .orElseThrow(() -> new AssertionError("Seat should be free after TTL expiry"));
        Booking confirmed = service.confirmBooking("COLDPLAY-MUM", "A1", secondHold.holdId(), "U-LATE")
            .orElseThrow(() -> new AssertionError("Valid hold should confirm"));

        // 3. Even after advancing time, a BOOKED seat must NEVER expire!
        clock.advance(Duration.ofHours(5));
        if (service.holdSeat("COLDPLAY-MUM", "A1", "U-HACKER", Duration.ofMinutes(10)).isPresent()) {
            throw new AssertionError("Booked seat was re-held!");
        }
        // 4. Deadlock-free multi-seat concurrent race: threads request [A4, A2, A3] vs [A2, A4, A3]
        ExecutorService multiPool = Executors.newFixedThreadPool(20);
        CountDownLatch mStart = new CountDownLatch(1);
        CountDownLatch mDone = new CountDownLatch(20);
        AtomicInteger multiWins = new AtomicInteger(0);
        for (int i = 0; i < 20; i++) {
            final int idx = i;
            List<String> req = (idx % 2 == 0) ? List.of("A4", "A2", "A3") : List.of("A2", "A4", "A3");
            multiPool.submit(() -> {
                try {
                    mStart.await();
                    if (!service.holdSeats("COLDPLAY-MUM", req, "GRP-" + idx, Duration.ofMinutes(5)).isEmpty()) {
                        multiWins.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    mDone.countDown();
                }
            });
        }
        mStart.countDown();
        mDone.await();
        multiPool.shutdown();
        if (multiWins.get() != 1) throw new AssertionError("Multi-seat atomic race failed: wins=" + multiWins.get());

        // 5. Invalid show/seat throws IllegalArgumentException (never NPE)
        try {
            service.holdSeat("UNKNOWN", "A1", "U1", Duration.ofMinutes(5));
            throw new AssertionError("Expected IllegalArgumentException for unknown show");
        } catch (IllegalArgumentException expected) { /* ok */ }

        System.out.println("PASS [BookMyShowDemo]: 50-thread single-seat race + 20-thread sorted multi-seat race + lazy TTL expiry verified; booking " + confirmed.bookingId() + " immutable.");
    }
}

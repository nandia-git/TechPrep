package lld.ridedispatch;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

record GeoPoint(double lat, double lng) {
    double distanceTo(GeoPoint o) {
        double dx = lat - o.lat, dy = lng - o.lng;
        return Math.sqrt(dx * dx + dy * dy);
    }
}

enum RideStatus { REQUESTED, ASSIGNED, COMPLETED }

class Driver {
    final String driverId;
    volatile GeoPoint location;
    final AtomicReference<Boolean> available = new AtomicReference<>(true);

    Driver(String driverId, GeoPoint location) {
        this.driverId = driverId;
        this.location = location;
    }
}

class Ride {
    final String rideId;
    final String riderId;
    final GeoPoint pickup;
    private RideStatus status = RideStatus.REQUESTED;
    private String assignedDriverId;

    Ride(String rideId, String riderId, GeoPoint pickup) {
        this.rideId = rideId;
        this.riderId = riderId;
        this.pickup = pickup;
    }

    // Compound atomic invariant: at most ONE driver can win a ride!
    synchronized boolean tryAssign(Driver driver) {
        if (status != RideStatus.REQUESTED) return false;
        if (!driver.available.compareAndSet(true, false)) return false;
        this.status = RideStatus.ASSIGNED;
        this.assignedDriverId = driver.driverId;
        return true;
    }

    synchronized String assignedDriverId() { return assignedDriverId; }
}

class DispatchService {
    private final Map<String, Driver> drivers = new ConcurrentHashMap<>();
    private final Map<String, Ride> rides = new ConcurrentHashMap<>();

    void registerDriver(Driver d) { drivers.put(d.driverId, d); }

    Ride requestRide(String riderId, GeoPoint pickup) {
        Ride r = new Ride("RIDE-" + UUID.randomUUID().toString().substring(0, 6), riderId, pickup);
        rides.put(r.rideId, r);
        return r;
    }

    List<Driver> findNearestAvailableDrivers(GeoPoint pickup, int limit) {
        return drivers.values().stream()
            .filter(d -> Boolean.TRUE.equals(d.available.get()))
            .sorted(Comparator.comparingDouble(d -> d.location.distanceTo(pickup)))
            .limit(limit)
            .toList();
    }

    boolean acceptRide(String rideId, String driverId) {
        Ride ride = rides.get(rideId);
        Driver driver = drivers.get(driverId);
        if (ride == null || driver == null) return false;
        return ride.tryAssign(driver);
    }
}

public class RideDispatchDemo {
    public static void main(String[] args) throws InterruptedException {
        DispatchService dispatch = new DispatchService();
        for (int i = 0; i < 30; i++) {
            dispatch.registerDriver(new Driver("DRV-" + i, new GeoPoint(12.97 + i * 0.001, 77.59)));
        }
        Ride ride = dispatch.requestRide("RIDER-1", new GeoPoint(12.971, 77.59));

        // 30 drivers race to tap "Accept Ride" simultaneously -> ONLY 1 must win!
        ExecutorService pool = Executors.newFixedThreadPool(30);
        CountDownLatch ready = new CountDownLatch(30);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(30);
        AtomicInteger winners = new AtomicInteger(0);

        for (int i = 0; i < 30; i++) {
            final String drvId = "DRV-" + i;
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    if (dispatch.acceptRide(ride.rideId, drvId)) winners.incrementAndGet();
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

        if (winners.get() != 1) throw new AssertionError("Multiple drivers assigned! winners=" + winners.get());
        System.out.println("PASS [RideDispatchDemo]: 30 drivers raced -> exactly 1 won (" + ride.assignedDriverId() + ").");
    }
}

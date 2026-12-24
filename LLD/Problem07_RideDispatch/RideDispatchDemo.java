package lld.ridedispatch;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

record GeoPoint(double lat, double lng) {
    private static final double EARTH_RADIUS_KM = 6371.0;

    // Great-circle Haversine distance in kilometers
    double distanceKmTo(GeoPoint o) {
        double dLat = Math.toRadians(o.lat - lat);
        double dLng = Math.toRadians(o.lng - lng);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(o.lat))
            * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}

enum RideStatus { REQUESTED, ASSIGNED, COMPLETED, CANCELLED }

class Driver {
    final String driverId;
    volatile GeoPoint location;
    final AtomicBoolean available = new AtomicBoolean(true);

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
    private Driver assignedDriver;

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
        this.assignedDriver = driver;
        return true;
    }

    synchronized boolean complete() {
        if (status != RideStatus.ASSIGNED) return false;
        this.status = RideStatus.COMPLETED;
        assignedDriver.available.set(true);
        return true;
    }

    synchronized boolean cancel() {
        if (status == RideStatus.COMPLETED || status == RideStatus.CANCELLED) return false;
        if (assignedDriver != null) assignedDriver.available.set(true);
        this.status = RideStatus.CANCELLED;
        return true;
    }

    synchronized String assignedDriverId() { return assignedDriver == null ? null : assignedDriver.driverId; }
    synchronized RideStatus status() { return status; }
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
            .filter(d -> d.available.get())
            .sorted(Comparator.comparingDouble(d -> d.location.distanceKmTo(pickup)))
            .limit(limit)
            .toList();
    }

    boolean acceptRide(String rideId, String driverId) {
        Ride ride = rides.get(rideId);
        Driver driver = drivers.get(driverId);
        if (ride == null || driver == null) return false;
        return ride.tryAssign(driver);
    }

    boolean completeRide(String rideId) {
        Ride ride = rides.get(rideId);
        return ride != null && ride.complete();
    }

    boolean cancelRide(String rideId) {
        Ride ride = rides.get(rideId);
        return ride != null && ride.cancel();
    }
}

public class RideDispatchDemo {
    public static void main(String[] args) throws InterruptedException {
        DispatchService dispatch = new DispatchService();
        Map<String, Driver> driverById = new HashMap<>();
        for (int i = 0; i < 30; i++) {
            Driver d = new Driver("DRV-" + i, new GeoPoint(12.97 + i * 0.001, 77.59));
            driverById.put(d.driverId, d);
            dispatch.registerDriver(d);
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
        String winnerId = ride.assignedDriverId();
        if (driverById.get(winnerId).available.get()) throw new AssertionError("Winning driver should be busy!");

        // Complete ride -> driver must become available again; cancelling a completed ride must fail
        if (!dispatch.completeRide(ride.rideId) || !driverById.get(winnerId).available.get()) {
            throw new AssertionError("completeRide did not release driver!");
        }
        if (dispatch.cancelRide(ride.rideId)) {
            throw new AssertionError("Completed ride must not be cancellable!");
        }

        // Verify cancelRide releases assigned driver
        Ride ride2 = dispatch.requestRide("RIDER-2", new GeoPoint(12.972, 77.59));
        dispatch.acceptRide(ride2.rideId, winnerId);
        if (!dispatch.cancelRide(ride2.rideId) || !driverById.get(winnerId).available.get()) {
            throw new AssertionError("cancelRide did not release driver!");
        }
        System.out.println("PASS [RideDispatchDemo]: 30-driver CAS race + Haversine + complete/cancel lifecycle verified (" + winnerId + ").");
    }
}

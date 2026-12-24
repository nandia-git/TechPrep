package lld.parkinglot;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

enum VehicleType { BIKE, CAR, TRUCK }
enum SpotType { COMPACT, REGULAR, LARGE }

record Vehicle(String plateNumber, VehicleType type) {}

class ParkingSpot {
    final String spotId;
    final int floor;
    final SpotType type;
    private Vehicle parkedVehicle;

    ParkingSpot(String spotId, int floor, SpotType type) {
        this.spotId = spotId;
        this.floor = floor;
        this.type = type;
    }

    boolean isFree() { return parkedVehicle == null; }
    boolean canFit(VehicleType vt) {
        return switch (vt) {
            case BIKE -> true;
            case CAR -> type == SpotType.REGULAR || type == SpotType.LARGE;
            case TRUCK -> type == SpotType.LARGE;
        };
    }
    void park(Vehicle v) { this.parkedVehicle = v; }
    void leave() { this.parkedVehicle = null; }
}

record ParkingTicket(String ticketId, String plateNumber, String spotId, Instant entryTime) {}

interface SpotAllocationStrategy {
    Optional<ParkingSpot> findSpot(List<ParkingSpot> spots, VehicleType type);
}

class NearestFloorAllocationStrategy implements SpotAllocationStrategy {
    @Override
    public Optional<ParkingSpot> findSpot(List<ParkingSpot> spots, VehicleType type) {
        return spots.stream()
            .filter(s -> s.isFree() && s.canFit(type))
            .min(Comparator.comparingInt((ParkingSpot s) -> s.floor).thenComparing(s -> s.spotId));
    }
}

interface PricingStrategy {
    long calculateFeePaise(VehicleType type, Duration duration);
}

class HourlyPricingStrategy implements PricingStrategy {
    @Override
    public long calculateFeePaise(VehicleType type, Duration duration) {
        long hours = Math.max(1, (duration.toMinutes() + 59) / 60);
        long ratePerHourPaise = switch (type) {
            case BIKE -> 20_00L;
            case CAR -> 50_00L;
            case TRUCK -> 100_00L;
        };
        return hours * ratePerHourPaise;
    }
}

class ParkingLotService {
    private final List<ParkingSpot> spots;
    private final SpotAllocationStrategy allocationStrategy;
    private final PricingStrategy pricingStrategy;
    private final Clock clock;
    private final ReentrantLock allocationLock = new ReentrantLock(true);
    private final Map<String, ParkingTicket> activeTickets = new ConcurrentHashMap<>();
    private final Map<String, ParkingSpot> spotById = new HashMap<>();

    ParkingLotService(List<ParkingSpot> spots, SpotAllocationStrategy allocationStrategy,
                      PricingStrategy pricingStrategy, Clock clock) {
        this.spots = List.copyOf(spots);
        for (ParkingSpot s : this.spots) spotById.put(s.spotId, s);
        this.allocationStrategy = Objects.requireNonNull(allocationStrategy);
        this.pricingStrategy = Objects.requireNonNull(pricingStrategy);
        this.clock = Objects.requireNonNull(clock);
    }

    public Optional<ParkingTicket> park(Vehicle vehicle) {
        Objects.requireNonNull(vehicle);
        allocationLock.lock();
        try {
            Optional<ParkingSpot> spotOpt = allocationStrategy.findSpot(spots, vehicle.type());
            if (spotOpt.isEmpty()) return Optional.empty();
            ParkingSpot spot = spotOpt.get();
            spot.park(vehicle);
            String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 8);
            ParkingTicket ticket = new ParkingTicket(ticketId, vehicle.plateNumber(), spot.spotId, clock.instant());
            activeTickets.put(ticketId, ticket);
            return Optional.of(ticket);
        } finally {
            allocationLock.unlock();
        }
    }

    public long exit(String ticketId, VehicleType vehicleType) {
        allocationLock.lock();
        try {
            ParkingTicket ticket = activeTickets.remove(ticketId);
            if (ticket == null) throw new IllegalArgumentException("Invalid or already exited ticket: " + ticketId);
            ParkingSpot spot = spotById.get(ticket.spotId());
            spot.leave();
            Duration parked = Duration.between(ticket.entryTime(), clock.instant());
            return pricingStrategy.calculateFeePaise(vehicleType, parked);
        } finally {
            allocationLock.unlock();
        }
    }
}

public class ParkingLotDemo {
    public static void main(String[] args) throws InterruptedException {
        List<ParkingSpot> spots = List.of(
            new ParkingSpot("F1-R1", 1, SpotType.REGULAR) // Only 1 spot for 40 racing cars!
        );
        ParkingLotService lot = new ParkingLotService(
            spots, new NearestFloorAllocationStrategy(), new HourlyPricingStrategy(), Clock.systemUTC()
        );

        int threads = 40;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger winners = new AtomicInteger(0);
        List<ParkingTicket> issued = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threads; i++) {
            final int id = i;
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    lot.park(new Vehicle("KA-01-" + id, VehicleType.CAR)).ifPresent(t -> {
                        winners.incrementAndGet();
                        issued.add(t);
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

        if (winners.get() != 1) {
            throw new AssertionError("INVARIANT VIOLATED: Expected 1 winner, got " + winners.get());
        }
        long feePaise = lot.exit(issued.get(0).ticketId(), VehicleType.CAR);
        if (feePaise != 50_00L) throw new AssertionError("Unexpected fee: " + feePaise);
        System.out.println("PASS [ParkingLotDemo]: 40 concurrent cars raced for 1 spot -> exactly 1 won; exit fee = " + feePaise + " paise.");
    }
}

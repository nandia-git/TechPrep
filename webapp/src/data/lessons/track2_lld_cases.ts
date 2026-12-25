import type { Lesson } from '../../types/curriculum';
import parkingLotCode from '../../../../LLD/Problem01_ParkingLot/ParkingLotDemo.java?raw';
import bookMyShowCode from '../../../../LLD/Problem02_BookMyShow/BookMyShowDemo.java?raw';
import splitwiseCode from '../../../../LLD/Problem03_Splitwise/SplitwiseDemo.java?raw';
import lruCacheCode from '../../../../LLD/Problem04_LruCache/LruCacheDemo.java?raw';
import rateLimiterCode from '../../../../LLD/Problem05_RateLimiter/RateLimiterDemo.java?raw';
import kvStoreCode from '../../../../LLD/Problem06_TransactionalKVStore/TransactionalKVStoreDemo.java?raw';
import rideDispatchCode from '../../../../LLD/Problem07_RideDispatch/RideDispatchDemo.java?raw';
import featureFlagCode from '../../../../LLD/Problem08_FeatureFlagEngine/FeatureFlagEngineDemo.java?raw';
import taskSchedulerCode from '../../../../LLD/Problem09_TaskScheduler/TaskSchedulerDemo.java?raw';
import orderBookCode from '../../../../LLD/Problem10_OrderMatchingEngine/OrderMatchingEngineDemo.java?raw';
import paymentSmCode from '../../../../LLD/Problem11_PaymentStateMachine/PaymentStateMachineDemo.java?raw';
import miniKafkaCode from '../../../../LLD/Problem12_MiniKafkaAndCircuitBreaker/MiniKafkaCircuitBreakerDemo.java?raw';

export const TRACK2_LESSONS: Lesson[] = [
  {
    id: 'lld-parking-lot',
    number: 10,
    trackId: 'lld-cases',
    title: 'Multi-Floor Parking Lot (Strategy + Concurrent Allocation)',
    subtitle: 'Your warm-up 90-min machine coding round: clean domain modeling, pluggable allocation/pricing, and proving zero double-allocation.',
    difficulty: 'Foundation',
    estimatedMinutes: 35,
    companies: ['Amazon', 'Flipkart', 'Microsoft', 'Swiggy', 'Google'],
    tags: ['Strategy Pattern', 'ReentrantLock', 'CountDownLatch', 'Machine Coding'],
    oneLineTakeaway: 'A Parking Lot is easy to model and surprisingly easy to fail under concurrency — protect findSpot + markOccupied inside ONE atomic critical section.',
    learningObjectives: [
      'Model VehicleType, SpotType, ParkingSpot, and immutable ParkingTicket cleanly',
      'Decouple SpotAllocationStrategy and PricingStrategy for OCP extensibility',
      'Prevent the classic check-then-act race when 40 cars arrive at the last free spot',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Scope, Entities & Core Invariant',
        durationHint: '5 min',
        instructorNarrative: [
          'Core Invariant: At most ONE vehicle can occupy a given ParkingSpot at any instant, and an active ticket can be exited at most once.',
          'Extract Nouns: Vehicle (record), ParkingSpot (entity), ParkingTicket (immutable record), ParkingLotService (aggregate coordinator). Extract Variation Axes: SpotAllocationStrategy (nearest floor, EV priority) and PricingStrategy (hourly, flat, surge).',
        ],
      },
      {
        stepNumber: 2,
        title: 'Concurrency Trap: Why ConcurrentHashMap Alone Fails',
        durationHint: '8 min',
        instructorNarrative: [
          'If Thread A scans free spots, finds F1-R1 free, and then marks it occupied without holding an allocation lock, Thread B scanning simultaneously also picks F1-R1 and issues a second ticket for the exact same spot!',
          'We guard `findSpot() + spot.park()` inside a fair `ReentrantLock(true)`. For a multi-entry gate lot with 10,000 spots, you can later optimize to per-SpotType priority queues or per-floor locks — but always start with the simplest provably correct lock!',
        ],
        callout: {
          type: 'invariant',
          title: 'Integer Money Rule',
          body: 'Notice `HourlyPricingStrategy` returns `long` in paise (`50_00L` = INR 50.00) and rounds partial hours up with `(minutes + 59) / 60`. Zero floating-point drift.',
        },
      },
    ],
    diagrams: [
      {
        id: 'lld-parking-class',
        title: 'Parking Lot Class Diagram',
        caption: 'Clean Strategy injection with immutable Java 17 records for Vehicle and ParkingTicket.',
        mermaid: `classDiagram
  class ParkingLotService {
    -ReentrantLock allocationLock
    -SpotAllocationStrategy allocationStrategy
    -PricingStrategy pricingStrategy
    +park(Vehicle) Optional~ParkingTicket~
    +exit(String ticketId, VehicleType) long
  }
  class SpotAllocationStrategy {
    <<interface>>
    +findSpot(List~ParkingSpot~, VehicleType) Optional~ParkingSpot~
  }
  class PricingStrategy {
    <<interface>>
    +calculateFeePaise(VehicleType, Duration) long
  }
  ParkingLotService --> SpotAllocationStrategy
  ParkingLotService --> PricingStrategy`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Concurrency',
        l4: 'No locks, or puts `synchronized` only on `spot.park()` leaving `findSpot()` racing.',
        l5: 'Atomic `findSpot + park` under `ReentrantLock` + `CountDownLatch` 40-thread race test.',
        l6: 'Explains scaling to per-SpotType `PriorityQueue` (`O(log n)` instead of `O(n)` scan) and multi-instance DB row locks.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run 40-Thread Parking Lot Race Lab',
      objective: 'Verify exactly 1 of 40 simultaneous cars wins the last spot and pays the exact hourly fee.',
      repoPath: 'LLD/Problem01_ParkingLot/ParkingLotDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem01_ParkingLot/ParkingLotDemo.java && java -cp /tmp/lld-out lld.parkinglot.ParkingLotDemo',
      starterPrompt: 'Implement `ParkingLotService` with pluggable allocation & pricing strategies, then add an `EVPriorityAllocationStrategy` without modifying `ParkingLotService`.',
      verificationChecklist: [
        '40 concurrent cars racing for 1 spot -> strictly 1 ticket issued',
        'Exiting the same ticket twice throws IllegalArgumentException',
        'Adding EV spot type requires zero edits to ParkingLotService',
      ],
      files: [{ filename: 'ParkingLotDemo.java', language: 'java', description: 'Compiled & verified Java 17 implementation + 40-thread stress test.', code: parkingLotCode }],
    },
    quiz: [
      {
        id: 'pl-q1',
        question: 'If `findSpot()` is outside the lock and only `spot.park()` is synchronized, what happens when 2 cars arrive simultaneously for the last spot?',
        options: [
          'Everything works fine.',
          'Both threads select the same spot from `findSpot()`, and the second thread overwrites the first car\'s vehicle reference!',
          'Java throws ConcurrentModificationException.',
          'Deadlock occurs.',
        ],
        correctIndex: 1,
        explanation: 'Check-then-act must be atomic as a single compound operation.',
      },
      {
        id: 'pl-q2',
        question: 'How would you optimize `NearestFloorAllocationStrategy` from `O(N)` linear scan to `O(log N)` for a 50,000-spot airport garage?',
        options: [
          'Use a LinkedList.',
          'Maintain a Min-Heap (`PriorityQueue<ParkingSpot>`) per `SpotType` ordered by `(floor, spotId)` — poll on park, offer on exit.',
          'Sort the list on every park() call.',
          'Use volatile on ParkingSpot.',
        ],
        correctIndex: 1,
        explanation: 'A per-SpotType min-heap gives `O(log N)` allocation and `O(log N)` release instead of scanning 50,000 spots.',
      },
    ],
    pushbacks: [
      {
        id: 'pl-p1',
        interviewerQuestion: 'Mutation Twist: Add EV Charging spots where EV cars get priority on EV spots, and charge INR 10/kWh on top of hourly parking.',
        whatTripsSde2: 'Adding `if (isEv)` branches everywhere inside `ParkingLotService`.',
        sde3ModelAnswer: '"Add `SpotType.EV_REGULAR`, implement `EvPriorityAllocationStrategy implements SpotAllocationStrategy`, and wrap `HourlyPricingStrategy` with an `EvChargingPricingDecorator implements PricingStrategy`. Zero changes to `ParkingLotService`!"',
      },
    ],
  },
  {
    id: 'lld-bookmyshow',
    number: 11,
    trackId: 'lld-cases',
    title: 'BookMyShow / Movie Ticket Booking (Seat Holds & Lazy TTL)',
    subtitle: 'Master per-seat locking, lazy TTL expiry (safe even if sweepers lag), injectable Clock testing, and 50-thread race verification.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 40,
    companies: ['Flipkart', 'Amazon', 'Uber', 'Swiggy', 'PhonePe', 'Razorpay'],
    tags: ['Seat Locking', 'Lazy TTL', 'Injectable Clock', 'Per-Seat Lock', 'BookMyShow'],
    oneLineTakeaway: 'Never rely solely on a background cleanup thread for seat hold expiry — always enforce lazy expiry (`now >= expiresAt`) inside the seat lock!',
    learningObjectives: [
      'Model ShowSeat state transitions: AVAILABLE -> HELD (with TTL) -> BOOKED (immutable)',
      'Implement lazy expiry inside the per-seat lock so stale holds can never block or confirm after TTL',
      'Use an injectable `java.time.Clock` to test 10-minute TTL expiry in <1 millisecond',
      'Explain how per-seat JVM locks translate to multi-node Postgres conditional UPDATEs',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why Background Expiry Sweepers Alone Cause Bugs',
        durationHint: '7 min',
        instructorNarrative: [
          'Many SDE-2 candidates schedule a `ScheduledExecutorService` every 30 seconds to reset expired holds back to `AVAILABLE`. What happens if the sweeper stalls under GC pause and User A calls `confirmBooking()` at minute 11? Without lazy expiry checking `now >= hold.expiresAt()`, User A confirms an expired hold!',
          'In our SDE-3 design, `effectiveStatus(Instant now)` checks expiry lazily inside `ShowSeat.lock` on EVERY `tryHold` and `confirmHold`. A background sweeper is purely an optional memory-reclamation optimization, never a correctness dependency.',
        ],
      },
      {
        stepNumber: 2,
        title: 'Multi-Seat Booking & Deadlock Avoidance',
        durationHint: '6 min',
        instructorNarrative: [
          'When a user books 4 seats together (`[A3, A1, A4, A2]`), ALWAYS sort `seatIds` lexicographically before acquiring each `ShowSeat.lock`! If User 1 locks `A1 -> A2` and User 2 locks `A2 -> A1`, you deadlock instantly. Sorting guarantees a strict global lock order.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-bms-state',
        title: 'ShowSeat Finite State Machine',
        caption: 'Lazy expiry protects transitions even without a background sweeper.',
        mermaid: `stateDiagram-v2
  [*] --> AVAILABLE
  AVAILABLE --> HELD: tryHold(user, ttl=10m)
  HELD --> AVAILABLE: now >= expiresAt (Lazy Expiry)
  HELD --> BOOKED: confirmHold(holdId, user) [before TTL]
  BOOKED --> [*]: Immutable (never expires)`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Hold Expiry & Testing',
        l4: 'Uses `Thread.sleep` in tests and relies on a background cron thread for expiry.',
        l5: 'Per-seat `ReentrantLock`, lazy expiry check inside lock, injectable `Clock` for instant deterministic tests.',
        l6: 'Sorted multi-seat lock acquisition (deadlock-free), distinguishes JVM lock vs Postgres `UPDATE ... WHERE status=AVAILABLE OR expires_at < NOW()`.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run 50-Thread BookMyShow Seat Contention Lab',
      objective: 'Verify 50 threads racing for seat A1 produce 1 hold, expired holds cannot confirm, and booked seats never expire.',
      repoPath: 'LLD/Problem02_BookMyShow/BookMyShowDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem02_BookMyShow/BookMyShowDemo.java && java -cp /tmp/lld-out lld.bookmyshow.BookMyShowDemo',
      starterPrompt: 'Extend `BookingService` to support atomic multi-seat booking `holdSeats(showId, List<String> seatIds, ...)` without deadlocks.',
      verificationChecklist: [
        '50 concurrent threads -> strictly 1 winning hold',
        'Expired hold rejected on `confirmBooking()` even with zero background sweeper',
        'Confirmed `BOOKED` seat stays locked forever even after clock advances 5 hours',
      ],
      files: [{ filename: 'BookMyShowDemo.java', language: 'java', description: 'Compiled & verified Java 17 implementation + 50-thread race + MutableClock TTL tests.', code: bookMyShowCode }],
    },
    quiz: [
      {
        id: 'bms-q1',
        question: 'Two users try to book seats `[A1, A2]` and `[A2, A1]` simultaneously using per-seat ReentrantLocks. How do you prevent deadlock?',
        options: [
          'Use volatile on SeatStatus.',
          'Sort the requested seatIds deterministically (e.g., lexicographically) before acquiring locks in order.',
          'Use ConcurrentHashMap.',
          'Reduce the hold TTL to 1 minute.',
        ],
        correctIndex: 1,
        explanation: 'Sorting seatIds establishes a total order on lock acquisition, mathematically eliminating circular wait.',
      },
      {
        id: 'bms-q2',
        question: 'Why must `confirmHold()` check BOTH `holdId` AND `userId` AND `now < expiresAt` inside the seat lock?',
        options: [
          'To make the method slower.',
          'To prevent a delayed payment callback from confirming a seat whose hold expired and was already re-held by a different user.',
          'To satisfy Java compiler rules.',
          'Only `userId` is needed.',
        ],
        correctIndex: 1,
        explanation: 'Verifying `(holdId, userId, !expired)` atomically guarantees that a stale hold can never steal another user\'s reservation.',
      },
    ],
    pushbacks: [
      {
        id: 'bms-p1',
        interviewerQuestion: 'User A\'s hold expired at minute 10:00, User B booked the seat at 10:01, and User A\'s UPI payment webhook finally succeeded at 10:02. What happens?',
        whatTripsSde2: 'Saying "we let User A also have the seat" or "we crash."',
        sde3ModelAnswer: '"Seat A1 is already BOOKED by User B, so `confirmHold` returns rejected/expired. The Payment Orchestrator detects `BOOKING_CONFLICT` and automatically triggers an idempotent UPI refund to User A + notifies them. The invariant (at most 1 confirmed owner per seat) is NEVER violated."',
      },
    ],
  },
  {
    id: 'lld-splitwise',
    number: 12,
    trackId: 'lld-cases',
    title: 'Splitwise (Exact Paise Math + Debt Simplification Graph)',
    subtitle: 'Strategy pattern for splits, zero-paise-loss remainder distribution, and Greedy Max-Heap Min-Cash-Flow simplification.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Flipkart', 'Uber', 'Cred', 'PhonePe', 'Amazon'],
    tags: ['Splitwise', 'Strategy Pattern', 'PriorityQueue', 'Integer Money', 'Graph'],
    oneLineTakeaway: 'Never split INR 100 among 3 users as `33.33` (losing 1 paise!) — use integer paise with deterministic remainder distribution and Max-Heap debt simplification.',
    learningObjectives: [
      'Implement Equal, Exact, and Percent SplitStrategies with strict sum == totalPaise invariant',
      'Distribute integer division remainders deterministically so zero paise are created or destroyed',
      'Implement O(N log N) Greedy Min-Cash-Flow debt simplification using two PriorityQueues',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'The 1-Paise Conservation Invariant',
        durationHint: '6 min',
        instructorNarrative: [
          'If Alice pays INR 100 (10,000 paise) for 3 people, `10000 / 3 = 3333` with remainder `1`. If you assign `3333` to everyone, 1 paise vanishes from the universe (`sum(netBalances) != 0`)!',
          'In `EqualSplitStrategy`, give `base + 1` to the first `rem` participants so `sum(shares) == totalPaise` holds mathematically on every single expense.',
        ],
      },
      {
        stepNumber: 2,
        title: 'Debt Simplification: Greedy Max-Heap vs NP-Complete Exact Min',
        durationHint: '7 min',
        instructorNarrative: [
          'Finding the absolute minimum number of transactions in a general debt graph is NP-Complete (reduces to Subset Sum). State that explicitly in the interview! Then implement the clean `O(N log N)` Greedy heuristic: match the largest creditor with the largest debtor using two max-heaps, settling `min(credit, debt)` each step (at most `N - 1` transactions).',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-sw-flow',
        title: 'Net-Balance Ledger & Greedy Debt Simplification',
        caption: 'All expenses collapse into a single net balance per user before heap matching.',
        mermaid: `flowchart LR
  E[Expenses] --> S[SplitStrategy<br/>Equal / Exact / Percent]
  S --> NB[Net Balances Map<br/>sum == 0 invariant]
  NB --> CR[Creditors Max-Heap]
  NB --> DB[Debtors Max-Heap]
  CR & DB --> M[Match Top Pair<br/>settled = min]
  M --> P[Minimal Settlement List]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Financial Accuracy & Algo',
        l4: 'Uses `double`, loses rounding pennies, stores O(N^2) pairwise maps without simplification.',
        l5: 'Integer paise + remainder distribution, Strategy pattern, Greedy two-heap simplification.',
        l6: 'Notes exact min-transactions is NP-Complete (Subset Sum), preserves audit log of immutable Expense records alongside derived net balances.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run Splitwise Paise-Exact Lab',
      objective: 'Verify INR 100 / 3 loses 0 paise and debt simplification minimizes cash transfers.',
      repoPath: 'LLD/Problem03_Splitwise/SplitwiseDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem03_Splitwise/SplitwiseDemo.java && java -cp /tmp/lld-out lld.splitwise.SplitwiseDemo',
      starterPrompt: 'Add a `PercentSplitStrategy` using basis points (`10000` = 100.00%) so percentages like `33.33%` never use floating-point arithmetic.',
      verificationChecklist: [
        'Sum of all net balances across users is strictly 0 after every expense',
        'Exact split mismatch throws IllegalArgumentException',
        'Greedy heap produces <= N-1 settlements',
      ],
      files: [{ filename: 'SplitwiseDemo.java', language: 'java', description: 'Compiled & verified Java 17 Splitwise + Greedy Debt Simplification.', code: splitwiseCode }],
    },
    quiz: [
      {
        id: 'sw-q1',
        question: 'What is the theoretical time complexity of finding the mathematically MINIMUM number of transactions to settle debts across N users?',
        options: ['O(N)', 'O(N log N)', 'NP-Complete (exponential worst-case via Subset Sum)', 'O(N^2)'],
        correctIndex: 2,
        explanation: 'Partitioning net balances into the maximum number of zero-sum subsets is NP-Complete. In production/interviews, state this and use the O(N log N) greedy two-heap heuristic (guaranteed <= N-1 transfers).',
      },
    ],
    pushbacks: [
      {
        id: 'sw-p1',
        interviewerQuestion: 'What if a user edits or deletes an expense from 2 weeks ago? Your `netBalances` map only stores the running sum.',
        whatTripsSde2: 'Having discarded the original Expense objects.',
        sde3ModelAnswer: '"Never treat `netBalances` as the source of truth — store an append-only list of immutable `Expense` records (or reversal entries like an accounting ledger). Editing an expense writes a compensating reversal + new entry and updates `netBalances` incrementally, keeping full auditability."',
      },
    ],
  },
  {
    id: 'lld-lru-cache',
    number: 13,
    trackId: 'lld-cases',
    title: 'High-Throughput Thread-Safe LRU Cache (O(1) + TTL + Striping)',
    subtitle: 'Why ReadWriteLock corrupts LRU `get()`, how Caffeine eliminates global lock contention, and passive vs active TTL expiry.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Google', 'Amazon', 'Uber', 'Rubrik', 'Databricks', 'Flipkart'],
    tags: ['LRU Cache', 'Doubly Linked List', 'Lock Striping', 'Caffeine', 'TTL'],
    oneLineTakeaway: 'An LRU `get()` mutates recency pointers — it is a WRITE operation, so never put it under a shared ReadLock; scale reads via sharded/striped segments or Caffeine\'s ring buffer.',
    learningObjectives: [
      'Implement O(1) `get()` and `put()` with HashMap + sentinel Doubly-Linked List',
      'Explain why `ReentrantReadWriteLock` breaks LRU correctness under concurrent reads',
      'Scale beyond a single lock using N striped cache shards (`hash(key) % N`) or Caffeine\'s lock-free read buffer',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Sentinel Head/Tail Nodes & Zero-Null-Check Pointer Math',
        durationHint: '6 min',
        instructorNarrative: [
          'Using dummy `head` and `tail` sentinel nodes eliminates 100% of null-pointer edge cases when inserting into an empty list or evicting the last item. `head.next` is always MRU; `tail.prev` is always LRU.',
        ],
      },
      {
        stepNumber: 2,
        title: 'Scaling Beyond Global Lock Contention (Caffeine Insight)',
        durationHint: '8 min',
        instructorNarrative: [
          'Our baseline uses one clean `ReentrantLock` for strict global LRU ordering. When the interviewer asks "How do you scale this to 500k QPS on a 64-core box?", give two crisp SDE-3 answers:',
          '1. Lock Striping (Sharded LRU): Partition keys into `K=16` independent `ThreadSafeLruCache` shards (`capacity / K` each). Contention drops 16x; trade-off is approximate global LRU (strict LRU per shard).',
          '2. Caffeine Architecture: Readers append accessed keys into a lock-free striped Ring Buffer; a single background/draining thread batch-updates the eviction policy (W-TinyLFU) asynchronously!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-lru-struct',
        title: 'O(1) LRU Cache Memory Layout',
        caption: 'HashMap gives O(1) node lookup; Doubly Linked List gives O(1) move-to-front and tail eviction.',
        mermaid: `flowchart LR
  HM[HashMap<br/>Key -> Node*] --> N1[Node A - MRU]
  HM --> N2[Node B]
  H[Sentinel Head] <--> N1 <--> N2 <--> T[Sentinel Tail]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Concurrency & Scaling',
        l4: 'Uses `LinkedHashMap` without synchronization or mistakenly uses `ReadWriteLock` on `get()`.',
        l5: 'Custom O(1) DLL+Map with exclusive `ReentrantLock`, lazy TTL check, and 32-thread stress test.',
        l6: 'Explains Lock Striping trade-off (approximate global LRU) and Caffeine\'s asynchronous ring-buffer + W-TinyLFU.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run 32-Thread LRU Cache Stress Lab',
      objective: 'Verify O(1) eviction order, TTL expiry, and capacity invariant under 32 concurrent threads.',
      repoPath: 'LLD/Problem04_LruCache/LruCacheDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem04_LruCache/LruCacheDemo.java && java -cp /tmp/lld-out lld.lrucache.LruCacheDemo',
      starterPrompt: 'Wrap `ThreadSafeLruCache` in a `ShardedLruCache(totalCapacity, numShards)` using `Math.floorMod(key.hashCode(), numShards)`.',
      verificationChecklist: [
        'Handles `capacity == 0` gracefully without NPE',
        '32 threads hammering get/put never corrupt DLL pointers or exceed capacity',
        'Expired entries are evicted lazily on `get()`',
      ],
      files: [{ filename: 'LruCacheDemo.java', language: 'java', description: 'Compiled & verified Java 17 ThreadSafeLruCache + 32-thread stress test.', code: lruCacheCode }],
    },
    quiz: [
      {
        id: 'lru-q1',
        question: 'What is the trade-off when scaling an LRU cache using 16 independent lock-striped shards?',
        options: [
          'get() becomes O(N).',
          'Contention drops ~16x, at the cost of approximate global LRU (eviction is strictly LRU within each shard, not globally across shards).',
          'TTL stops working.',
          'Memory usage triples.',
        ],
        correctIndex: 1,
        explanation: 'Sharding trades strict global recency for massive multi-core throughput — an almost universal win in production caches.',
      },
    ],
    pushbacks: [
      {
        id: 'lru-p1',
        interviewerQuestion: 'If a key is written with a 5-minute TTL and NEVER read again, won\'t lazy eviction leak memory?',
        whatTripsSde2: 'Saying "no, the GC will collect it" (wrong — the HashMap still holds a strong reference!).',
        sde3ModelAnswer: '"Yes, if the cache never reaches capacity, dead keys stay in RAM. Combine passive lazy eviction on `get()` with either (a) Redis-style randomized active sampling (every 100ms sample 20 keys and purge expired ones) or (b) a hierarchical Timing Wheel for O(1) active expiry."',
      },
    ],
  },
  {
    id: 'lld-rate-limiter',
    number: 14,
    trackId: 'lld-cases',
    title: 'Lock-Free Pluggable Rate Limiter Library (CAS Token Bucket)',
    subtitle: 'Zero global locks: per-tenant `AtomicReference` CAS Token Bucket, monotonic `System.nanoTime()`, and pluggable storage SPI.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Stripe', 'Uber', 'Atlassian', 'Amazon', 'Razorpay'],
    tags: ['Rate Limiter', 'CAS', 'AtomicReference', 'Token Bucket', 'nanoTime'],
    oneLineTakeaway: 'Use `System.nanoTime()` (monotonic) instead of `currentTimeMillis()` (NTP wall-clock jumps backwards!), and CAS an immutable `BucketState` record for lock-free per-tenant throttling.',
    learningObjectives: [
      'Implement lock-free CAS Token Bucket using `ConcurrentHashMap<String, AtomicReference<BucketState>>`',
      'Explain why `System.nanoTime()` prevents NTP clock-skew bugs in rate limiters',
      'Compare Token Bucket vs Leaky Bucket vs Sliding Window Counter',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why `System.currentTimeMillis()` Breaks Rate Limiters',
        durationHint: '5 min',
        instructorNarrative: [
          'Wall-clock time (`currentTimeMillis`) can jump backward when NTP corrects clock drift, causing `elapsed < 0` and freezing or corrupting token refills. Always use `System.nanoTime()` (monotonic elapsed time) for local rate limiters!',
        ],
      },
      {
        stepNumber: 2,
        title: 'Lock-Free CAS Loop on an Immutable `BucketState` Record',
        durationHint: '8 min',
        instructorNarrative: [
          'Instead of synchronizing on a mutable bucket object, store `record BucketState(double tokens, long lastRefillNanos)` inside an `AtomicReference`. Each thread computes the refilled tokens locally and executes `compareAndSet(cur, next)`. If another thread won the race, it loops and retries in nanoseconds — zero OS thread parking!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-rl-cas',
        title: 'Lock-Free CAS Token Bucket Execution',
        caption: 'Optimistic compareAndSet loop eliminates per-tenant monitor locks.',
        mermaid: `flowchart TD
  R[allowRequest clientId] --> G[Read AtomicReference BucketState]
  G --> C[Compute refilled = min capacity, tokens + dt*rate]
  C --> D{refilled >= 1.0?}
  D -->|No| F[Return false 429]
  D -->|Yes| CAS{compareAndSet cur -> next}
  CAS -->|Success| OK[Return true 200]
  CAS -->|Contention| G`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Concurrency & Clock Safety',
        l4: 'Uses `synchronized` globally across all clients and `System.currentTimeMillis()`.',
        l5: 'Per-client lock-free CAS on immutable `BucketState`, monotonic `System.nanoTime()`, 50-thread burst test.',
        l6: 'Adds pluggable `RateLimitStore` SPI (local CAS vs Redis Lua script) + idle bucket eviction to prevent unbounded memory growth.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run 50-Thread CAS Rate Limiter Lab',
      objective: 'Verify exactly 10 of 50 simultaneous burst requests pass a capacity-10 Token Bucket.',
      repoPath: 'LLD/Problem05_RateLimiter/RateLimiterDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem05_RateLimiter/RateLimiterDemo.java && java -cp /tmp/lld-out lld.ratelimiter.RateLimiterDemo',
      starterPrompt: 'Add a `SlidingWindowCounterRateLimiter implements RateLimiter` and a `RateLimiterFactory` so tenants can choose algorithms by config.',
      verificationChecklist: [
        '50 simultaneous threads -> strictly 10 allowed, 40 rejected',
        'Uses monotonic `System.nanoTime()`',
        'Zero global locks across different clientIds',
      ],
      files: [{ filename: 'RateLimiterDemo.java', language: 'java', description: 'Compiled & verified Java 17 CAS TokenBucket + 50-thread stress test.', code: rateLimiterCode }],
    },
    quiz: [
      {
        id: 'rl-q1',
        question: 'Why should an in-memory Token Bucket use `System.nanoTime()` instead of `System.currentTimeMillis()`?',
        options: [
          'nanoTime() returns UTC epoch time.',
          'nanoTime() is monotonic and immune to NTP wall-clock backward adjustments.',
          'currentTimeMillis() is not thread-safe.',
          'nanoTime() syncs across distributed servers.',
        ],
        correctIndex: 1,
        explanation: 'Wall clocks can jump backward or forward on NTP sync; monotonic clocks strictly measure elapsed duration.',
      },
    ],
    pushbacks: [
      {
        id: 'rl-p1',
        interviewerQuestion: 'A DDoS attacker sends requests from 10 million random spoofed `clientId`s. What happens to your `ConcurrentHashMap<String, AtomicReference<BucketState>>`?',
        whatTripsSde2: 'Not realizing the map grows forever and causes an OutOfMemoryError.',
        sde3ModelAnswer: '"Unbounded `ConcurrentHashMap` will OOM under random-IP DDoS! Replace it with a bounded Caffeine/LRU cache with `expireAfterAccess(5, MINUTES)` and `maximumSize(1_000_000)`, plus an edge WAF/IP-prefix rate limiter."',
      },
    ],
  },
  {
    id: 'lld-transactional-kv',
    number: 15,
    trackId: 'lld-cases',
    title: 'Transactional In-Memory KV Store (Nested BEGIN/COMMIT/ROLLBACK)',
    subtitle: 'The iconic Razorpay, Stripe, Rubrik & Databricks LLD round: nested transactions, tombstones, read-your-own-writes, and MVCC.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 40,
    companies: ['Razorpay', 'Stripe', 'Rubrik', 'Databricks', 'Coinbase'],
    tags: ['Transactions', 'Nested TX', 'Tombstone', 'ThreadLocal', 'MVCC', 'Database Internals'],
    oneLineTakeaway: 'Model nested transactions as a `ThreadLocal<Deque<Map<String, Object>>>` with a sentinel `TOMBSTONE` object so deletes inside a transaction cleanly shadow committed keys without corrupting them before COMMIT.',
    learningObjectives: [
      'Design nested `BEGIN / SET / DELETE / GET / ROLLBACK / COMMIT` with O(depth) read-your-own-writes',
      'Use a sentinel `TOMBSTONE` object to distinguish "deleted in this TX" from "never touched in this TX"',
      'Explain how to upgrade from ReadWriteLock to full MVCC Snapshot Isolation (versioned values + conflict detection)',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'The Tombstone Trick (Where 70% of Candidates Slip)',
        durationHint: '7 min',
        instructorNarrative: [
          'Suppose `balance = 100` is committed. Inside `BEGIN`, the user runs `DELETE balance` and then `GET balance`. If you just remove `balance` from the transaction map, `GET` falls through to the committed map and wrongly returns `100`!',
          'The clean fix: insert a private sentinel `Object TOMBSTONE = new Object()` into the active transaction frame. When `GET` sees `TOMBSTONE`, it immediately returns `Optional.empty()`. On `ROLLBACK`, popping the frame automatically restores `100`!',
        ],
      },
      {
        stepNumber: 2,
        title: 'Upgrading to MVCC Snapshot Isolation (Staff Extension)',
        durationHint: '8 min',
        instructorNarrative: [
          'Our runnable lab uses `ThreadLocal` transaction stacks + `ReentrantReadWriteLock` on the committed store. When the Bar Raiser asks "How do you support Repeatable Read / Snapshot Isolation so long readers never block writers?", explain MVCC: assign every commit a monotonic `txId`, store `Map<String, TreeMap<Long, Object>>` (version chain per key), and let each `BEGIN` capture `readSnapshotVersion = latestCommittedTxId`!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-kv-stack',
        title: 'Nested Transaction Frame Stack & Lookup Order',
        caption: 'Reads walk innermost frame -> outer frame -> committed store; TOMBSTONE short-circuits.',
        mermaid: `flowchart TD
  G[GET key] --> F2[Innermost TX Frame<br/>e.g. balance -> TOMBSTONE]
  F2 -->|Not Found| F1[Outer TX Frame<br/>e.g. balance -> 200]
  F1 -->|Not Found| CM[Committed Store<br/>balance -> 100]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Transaction Semantics',
        l4: 'Copies the entire DB HashMap on every `BEGIN()` (O(N) memory explosion!).',
        l5: 'Delta-frame stack (`Deque<Map>`) with `TOMBSTONE` sentinel, nested commit merging, and `ReadWriteLock`.',
        l6: 'Extends to MVCC version chains, First-Committer-Wins write-conflict detection, and WAL persistence.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run Transactional KV Store Lab',
      objective: 'Verify nested BEGIN/SET/DELETE/ROLLBACK/COMMIT and tombstone shadowing.',
      repoPath: 'LLD/Problem06_TransactionalKVStore/TransactionalKVStoreDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem06_TransactionalKVStore/TransactionalKVStoreDemo.java && java -cp /tmp/lld-out lld.kvstore.TransactionalKVStoreDemo',
      starterPrompt: 'Add a `countValues(String value)` O(1) secondary index that stays accurate across nested `BEGIN/ROLLBACK/COMMIT`!',
      verificationChecklist: [
        'O(1) `BEGIN()` without copying the entire database',
        'DELETE inside nested TX shadows outer value via `TOMBSTONE`',
        'ROLLBACK discards only the innermost frame cleanly',
      ],
      files: [{ filename: 'TransactionalKVStoreDemo.java', language: 'java', description: 'Compiled & verified Java 17 Transactional KV Store with nested transactions.', code: kvStoreCode }],
    },
    quiz: [
      {
        id: 'kv-q1',
        question: 'Why is deep-copying the entire `committed` HashMap on `BEGIN()` an automatic rejection at SDE-3?',
        options: [
          'HashMap cannot be copied in Java.',
          'Copying 10M keys on every transaction is O(N) time and memory; delta frames only store keys modified inside that transaction (O(writes)).',
          'It breaks garbage collection.',
          'Nested transactions cannot work with copies.',
        ],
        correctIndex: 1,
        explanation: 'Delta-overlay frames make `BEGIN()` O(1) and memory proportional only to the keys mutated in the transaction.',
      },
    ],
    pushbacks: [
      {
        id: 'kv-p1',
        interviewerQuestion: 'Two concurrent threads both BEGIN, read `x = 10`, and commit `x = x + 5`. How do you detect the lost update?',
        whatTripsSde2: 'Not tracking read/write versions.',
        sde3ModelAnswer: '"Add Optimistic Concurrency Control (OCC): each key stores a monotonic `version` long. Each transaction records `(key -> readVersion)` for every key it reads/writes. At `commit()`, under the write lock, verify `committed.get(k).version == readVersion` for all touched keys; if any changed, abort and throw `ConcurrentTransactionException` for client retry."',
      },
    ],
  },
  {
    id: 'lld-ride-dispatch',
    number: 16,
    trackId: 'lld-cases',
    title: 'Ride-Sharing & Quick-Commerce Dispatch Engine',
    subtitle: 'Uber / Swiggy / Zepto machine coding favorite: geospatial driver search, surge pricing hooks, and atomic single-winner ride acceptance.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Uber', 'Swiggy', 'Zomato', 'Ola', 'Flipkart'],
    tags: ['Dispatch', 'Geospatial', 'CAS', 'Single-Winner Race', 'Uber'],
    oneLineTakeaway: 'When broadcasting a ride offer to 30 nearby drivers simultaneously, BOTH the Ride status AND the Driver availability must transition atomically so neither gets double-booked.',
    learningObjectives: [
      'Model Rider, Driver, GeoPoint, and Ride lifecycle cleanly',
      'Protect the two-entity invariant (1 ride -> 1 driver AND 1 driver -> at most 1 active ride)',
      'Prove single-winner correctness with a 30-driver concurrent accept stress test',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'The Dual-Invariant Race (Ride + Driver)',
        durationHint: '7 min',
        instructorNarrative: [
          'In ride dispatch, two races happen simultaneously: (1) 30 drivers tap Accept on Ride-1 at the same millisecond; (2) Driver-7 taps Accept on Ride-1 and Ride-2 simultaneously. Inside `Ride.tryAssign(driver)`, we check `status == REQUESTED` under the ride lock AND execute `driver.available.compareAndSet(true, false)`! If the driver was already claimed by another ride, `CAS` returns false and the ride stays `REQUESTED`.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-ride-seq',
        title: 'Concurrent Ride Offer & Single-Winner Acceptance',
        caption: 'Synchronized Ride state + Driver AtomicReference CAS prevents both double-assignment and double-booking a driver.',
        mermaid: `sequenceDiagram
  participant D1 as Driver 1
  participant D2 as Driver 2
  participant R as Ride (Lock)
  par Simultaneous Tap
    D1->>R: tryAssign(D1)
    D2->>R: tryAssign(D2)
  end
  R-->>D1: status=ASSIGNED + D1.CAS(true->false) = WIN
  R-->>D2: status!=REQUESTED = REJECT`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Concurrency & Matching',
        l4: 'Boolean `isAvailable` without CAS/locks; multiple drivers win the same ride.',
        l5: 'Compound Ride lock + Driver CAS `available`, pluggable matching strategy, 30-driver race test.',
        l6: 'Replaces O(N) driver scan with spatial grid/H3 buckets and adds offer timeout + cascade re-dispatch.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run 30-Driver Ride Dispatch Race Lab',
      objective: 'Verify 30 drivers racing for 1 ride result in strictly 1 winner.',
      repoPath: 'LLD/Problem07_RideDispatch/RideDispatchDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem07_RideDispatch/RideDispatchDemo.java && java -cp /tmp/lld-out lld.ridedispatch.RideDispatchDemo',
      starterPrompt: 'Add a `SurgePricingStrategy` that computes a multiplier (`1.0x`, `1.5x`, `2.0x`) from `(activeRequests / availableDrivers)` in the pickup zone.',
      verificationChecklist: [
        '30 racing drivers -> strictly 1 assigned driver',
        'Winning driver\'s `available` flag flipped to false atomically',
      ],
      files: [{ filename: 'RideDispatchDemo.java', language: 'java', description: 'Compiled & verified Java 17 Ride Dispatch + 30-driver race test.', code: rideDispatchCode }],
    },
    quiz: [
      {
        id: 'rd-q1',
        question: 'If you check `if (driver.isAvailable)` before `synchronized(ride)` and set `driver.isAvailable = false` after, what bug occurs?',
        options: [
          'None.',
          'The same driver can accept two different rides concurrently (double-booked driver).',
          'The rider gets charged twice.',
          'GeoPoint distance overflows.',
        ],
        correctIndex: 1,
        explanation: 'Driver availability must be claimed atomically (`compareAndSet(true, false)`) inside the assignment critical section.',
      },
    ],
    pushbacks: [
      {
        id: 'rd-p1',
        interviewerQuestion: 'What if there are 200,000 active drivers in Bengaluru? Your `findNearestAvailableDrivers` streams all 200k drivers!',
        whatTripsSde2: 'Saying "Java parallelStream will make it fast."',
        sde3ModelAnswer: '"Index drivers into a spatial hash grid (e.g., Uber H3 hexagons or QuadTree) mapping `cellId -> Set<Driver>`. On a ride request, query only the rider\'s cell + 6 immediate ring-1 neighbor cells (expanding to ring-2 only if needed), cutting candidates from 200,000 to ~30 drivers in O(1)."',
      },
    ],
  },
  {
    id: 'lld-feature-flag',
    number: 17,
    trackId: 'lld-cases',
    title: 'Feature Flag & Rule Evaluation Engine (AST + Lock-Free Hot Reload)',
    subtitle: 'Atlassian / Rippling / LaunchDarkly LLD: Composite Boolean AST, deterministic CRC32 percentage rollouts, and zero-lock `AtomicReference` config swaps.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 30,
    companies: ['Atlassian', 'Rippling', 'Stripe', 'Amazon', 'Uber'],
    tags: ['Composite Pattern', 'Specification', 'Consistent Bucketing', 'AtomicReference', 'Hot Reload'],
    oneLineTakeaway: 'Read paths execute 100k+ times/sec while flag config changes once a minute — swap an immutable `Map<String, Rule>` via `AtomicReference` for 100% lock-free reads.',
    learningObjectives: [
      'Model arbitrarily nested AND/OR/NOT targeting rules using the Composite / Specification pattern',
      'Implement deterministic percentage rollouts (`CRC32(flagKey + ":" + userId) % 100 < pct`) so a user never flickers ON/OFF',
      'Achieve zero-contention config hot-reloading using `AtomicReference<Map<String, Rule>>` + `Map.copyOf()`',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why `Math.random()` Ruins Percentage Rollouts',
        durationHint: '5 min',
        instructorNarrative: [
          'If you evaluate a 25% rollout with `ThreadLocalRandom.nextInt(100) < 25`, the same user sees the new UPI checkout on page load 1 and the old checkout on page load 2! Hashing `flagKey + ":" + userId` with CRC32/Murmur3 makes bucketing 100% deterministic AND independent across different flags (including `flagKey` prevents the same 25% of users from being guinea pigs for every feature!).',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-ff-ast',
        title: 'Composite Boolean Rule AST',
        caption: 'Arbitrarily deep rules compose cleanly via a single Rule.evaluate(UserContext) contract.',
        mermaid: `flowchart TD
  AND[AndRule] --> IN[CountryRule: IN]
  AND --> OR[OrRule]
  OR --> PRO[TierRule: PRO]
  OR --> PCT[PercentageRolloutRule: 25%]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Rule Extensibility & Reads',
        l4: 'Hardcoded `if (country.equals("IN") && ...)` + `synchronized` read map.',
        l5: 'Composite AST `Rule` interface, deterministic salted hash bucketing, lock-free `AtomicReference` hot reload.',
        l6: 'Adds monotonic rollout expansion (increasing 25% -> 50% keeps all existing 25% users enabled!) and evaluation audit telemetry.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run Feature Flag Engine Lab',
      objective: 'Verify nested Boolean AST evaluation, lock-free hot reload, and deterministic ~25% bucketing.',
      repoPath: 'LLD/Problem08_FeatureFlagEngine/FeatureFlagEngineDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem08_FeatureFlagEngine/FeatureFlagEngineDemo.java && java -cp /tmp/lld-out lld.featureflag.FeatureFlagEngineDemo',
      starterPrompt: 'Add a `NotRule(Rule child)` and a `UserAllowlistRule(Set<String> userIds)` without touching `FeatureFlagEngine`.',
      verificationChecklist: [
        'Same user always gets the exact same rollout boolean on repeated calls',
        'Config reload swaps the entire immutable map atomically with zero reader blocking',
      ],
      files: [{ filename: 'FeatureFlagEngineDemo.java', language: 'java', description: 'Compiled & verified Java 17 Feature Flag Engine.', code: featureFlagCode }],
    },
    quiz: [
      {
        id: 'ff-q1',
        question: 'Why must the percentage-rollout hash include `flagKey` alongside `userId` (`hash(flagKey + ":" + userId)`)?',
        options: [
          'CRC32 requires a colon character.',
          'Without salting by `flagKey`, the exact same 10% of users would receive every experimental rollout across the entire company, biasing A/B experiments.',
          'It makes hashing faster.',
          'It prevents NullPointerException.',
        ],
        correctIndex: 1,
        explanation: 'Salting by `flagKey` decorrelates experiment cohorts across different feature flags.',
      },
    ],
    pushbacks: [
      {
        id: 'ff-p1',
        interviewerQuestion: 'What happens if we ramp a flag from 10% to 30%? Will any user who had it ON at 10% suddenly lose access?',
        whatTripsSde2: 'Not checking monotonicity.',
        sde3ModelAnswer: '"No! Because `bucket = CRC32(flagKey:userId) % 100` is fixed per user, buckets `0..9` are a strict subset of `0..29`. Every user enabled at 10% stays enabled at 30% (monotonic ramp-up)."',
      },
    ],
  },
  {
    id: 'lld-task-scheduler',
    number: 18,
    trackId: 'lld-cases',
    title: 'DAG Task Scheduler & Concurrent Job Orchestrator',
    subtitle: 'Parallel topological execution using atomic in-degree counters, cycle detection, and bounded worker pools.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Amazon', 'Google', 'Uber', 'Databricks', 'Atlassian'],
    tags: ['DAG', 'Topological Sort', 'AtomicInteger', 'ThreadPoolExecutor', 'Scheduler'],
    oneLineTakeaway: 'Combining Kahn\'s topological in-degree with `AtomicInteger.decrementAndGet() == 0` triggers downstream tasks with zero polling and zero global locks.',
    learningObjectives: [
      'Execute independent DAG branches in parallel while strictly honoring upstream dependencies',
      'Detect DAG cycles before hanging worker threads indefinitely',
      'Extend cleanly to delayed/cron jobs using a PriorityBlockingQueue + Condition variable',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Event-Driven DAG Execution (Zero Polling)',
        durationHint: '7 min',
        instructorNarrative: [
          'Instead of a coordinator thread polling `while (!allDepsDone)` every 100ms, each task tracks its unmet upstream count in an `AtomicInteger`. When an upstream task finishes, it decrements each downstream task\'s counter; the thread that observes `decrementAndGet() == 0` immediately submits the downstream task to the worker pool!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-dag-flow',
        title: 'Parallel DAG Execution Graph',
        caption: 'FETCH_USER and FETCH_ORDERS run concurrently; BUILD_INVOICE fires the instant its in-degree hits 0.',
        mermaid: `flowchart LR
  U[FETCH_USER<br/>inDegree=0] --> B[BUILD_INVOICE<br/>inDegree=2 -> 0]
  O[FETCH_ORDERS<br/>inDegree=0] --> B
  B --> E[SEND_EMAIL<br/>inDegree=1 -> 0]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Parallelism & Failure Handling',
        l4: 'Runs tasks sequentially or uses busy-wait `while` loops.',
        l5: 'Lock-free atomic in-degree fan-in on `ExecutorService` + cycle detection.',
        l6: 'Adds per-task timeout, retry with backoff, fail-fast cancellation of downstream DAG on upstream failure, and delayed `PriorityQueue` scheduling.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run Parallel DAG Scheduler Lab',
      objective: 'Verify parallel root execution and strict dependency ordering.',
      repoPath: 'LLD/Problem09_TaskScheduler/TaskSchedulerDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem09_TaskScheduler/TaskSchedulerDemo.java && java -cp /tmp/lld-out lld.scheduler.TaskSchedulerDemo',
      starterPrompt: 'Add a `failFast` mode: if `FETCH_USER` throws an exception, mark `BUILD_INVOICE` and `SEND_EMAIL` as `SKIPPED` and unblock `executeAll()` immediately.',
      verificationChecklist: [
        'Root tasks execute concurrently on worker pool',
        'Downstream tasks never start before all upstreams finish',
        'Cycles are detected instead of hanging forever',
      ],
      files: [{ filename: 'TaskSchedulerDemo.java', language: 'java', description: 'Compiled & verified Java 17 DAG Task Scheduler.', code: taskSchedulerCode }],
    },
    quiz: [
      {
        id: 'ts-q1',
        question: 'In the atomic in-degree DAG scheduler, how many threads can observe `inDegree.decrementAndGet() == 0` for a given downstream task?',
        options: ['All upstream threads.', 'Strictly ONE thread (the last upstream task to complete), guaranteeing the downstream task is submitted exactly once.', 'Zero threads.', 'Depends on CPU cores.'],
        correctIndex: 1,
        explanation: 'Atomic `decrementAndGet()` is linearizable; only the single thread transitioning `1 -> 0` submits the task.',
      },
    ],
    pushbacks: [
      {
        id: 'ts-p1',
        interviewerQuestion: 'What if your DAG has a cycle among non-root nodes (A -> B -> C -> B, where A has in-degree 0)?',
        whatTripsSde2: 'Only checking `roots.isEmpty()` and missing disconnected cycles.',
        sde3ModelAnswer: '"Run a quick O(V + E) Kahn\'s topological validation upfront (before executing any side effects!) verifying `visitedCount == totalTasks`. That rejects partial cycles immediately before Task A runs."',
      },
    ],
  },
  {
    id: 'lld-order-matching',
    number: 19,
    trackId: 'lld-cases',
    title: 'Stock Exchange Limit Order Matching Engine (Price-Time Priority)',
    subtitle: 'High-frequency trading & fintech LLD: `TreeMap` price levels + FIFO queues, partial fills, O(1) cancel, and why LMAX uses a single-threaded matching loop.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 40,
    companies: ['Coinbase', 'Uber', 'Rubrik', 'Razorpay', 'Goldman Sachs', 'Tower Research'],
    tags: ['Order Book', 'Price-Time Priority', 'TreeMap', 'LMAX Disruptor', 'Fintech'],
    oneLineTakeaway: 'Real stock exchanges (NSE, NASDAQ, LMAX) run matching per symbol on a SINGLE pinned thread to eliminate lock contention and guarantee deterministic Price-Time Priority.',
    learningObjectives: [
      'Implement Price-Time Priority using descending `TreeMap` for Bids and ascending `TreeMap` for Asks',
      'Handle partial fills, multi-level price sweeps, and order cancellation cleanly',
      'Explain why single-threaded per-symbol matching outperforms multi-threaded locking for order books',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Price-Time Priority Mechanics',
        durationHint: '7 min',
        instructorNarrative: [
          'A BUY order @ 100.50 matches the LOWEST ASK first (100.00 before 101.00). At the same price level (100.00), earlier resting orders fill strictly before later ones (FIFO `ArrayDeque` / Doubly-Linked List). Every trade executes at the resting maker\'s price (`bestPrice`)!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-ob-struct',
        title: 'Limit Order Book Data Structure',
        caption: 'TreeMap gives O(log P) best price; FIFO queue per price gives O(1) time-priority fills.',
        mermaid: `flowchart LR
  IN[Incoming BUY @ 100.50] --> ASK[Asks TreeMap Asc<br/>100.00 -> S1, S2<br/>101.00 -> S3]
  ASK -->|Match S1 then S2| TR[Trades Emitted]
  IN -->|Unfilled Remainder| BID[Bids TreeMap Desc]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Latency & Cancellation',
        l4: 'Linear scans a `List<Order>` on every match (`O(N)`).',
        l5: '`TreeMap<Long, Queue>` for bids/asks + `HashMap<orderId, Order>` lookup + integer paise.',
        l6: 'Replaces `ArrayDeque.remove(o)` (`O(K)`) with intrusive Doubly-Linked List for `O(1)` cancel, and runs single-threaded LMAX Disruptor ring buffer per ticker.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run Limit Order Matching Engine Lab',
      objective: 'Verify Price-Time Priority across partial fills and order cancellation.',
      repoPath: 'LLD/Problem10_OrderMatchingEngine/OrderMatchingEngineDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem10_OrderMatchingEngine/OrderMatchingEngineDemo.java && java -cp /tmp/lld-out lld.orderbook.OrderMatchingEngineDemo',
      starterPrompt: 'Upgrade `ArrayDeque<Order>` to a custom intrusive Doubly-Linked List so `cancelOrder(orderId)` is strictly O(1) instead of O(K).',
      verificationChecklist: [
        'BUY @ 100.50 fills S1 (10 @ 100.00) before S2 (2 @ 100.00)',
        'Trade executes at resting price (100.00), not incoming price (100.50)',
        'Empty price levels are pruned from the TreeMap',
      ],
      files: [{ filename: 'OrderMatchingEngineDemo.java', language: 'java', description: 'Compiled & verified Java 17 Limit Order Book.', code: orderBookCode }],
    },
    quiz: [
      {
        id: 'ob-q1',
        question: 'Why do real exchanges (LMAX, NASDAQ) use a single-threaded event loop per stock symbol instead of 32 threads locking the order book?',
        options: [
          'Java does not support 32 threads.',
          'Lock acquisition, context switching, and CPU cache-line bouncing across cores are slower than a single pinned thread processing millions of deterministic matches/sec in L1 cache.',
          'TreeMap is already thread-safe.',
          'Multi-threading is illegal in finance.',
        ],
        correctIndex: 1,
        explanation: 'A single-threaded matching loop stays hot in L1 CPU cache, avoids all lock contention, and makes event-sourced replay 100% deterministic.',
      },
    ],
    pushbacks: [
      {
        id: 'ob-p1',
        interviewerQuestion: 'In your code, `q.remove(o)` on `ArrayDeque` is O(K) if 10,000 orders sit at the same price level. How do you make cancel O(1)?',
        whatTripsSde2: 'Not noticing `ArrayDeque.remove(Object)` is linear.',
        sde3ModelAnswer: '"Use an intrusive Doubly-Linked List per price level (`prev`/`next` pointers directly on `OrderNode`) paired with `Map<String, OrderNode> activeOrders`. Cancellation unlinks `node.prev.next = node.next` in strict O(1) time with zero GC allocation."',
      },
    ],
  },
  {
    id: 'lld-payment-state-machine',
    number: 20,
    trackId: 'lld-cases',
    title: 'Payment Orchestrator (Idempotency Keys + State Machine + Saga)',
    subtitle: 'Prevent double charges under 25 concurrent network retries using `CompletableFuture` coalescing and explicit legal state transitions.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Stripe', 'Razorpay', 'PhonePe', 'Amazon', 'Swiggy', 'Cred'],
    tags: ['Idempotency', 'State Machine', 'Saga Compensation', 'CompletableFuture', 'Payments'],
    oneLineTakeaway: 'Storing `CompletableFuture<PaymentReceipt>` in `putIfAbsent(idempotencyKey, promise)` guarantees 25 simultaneous retries wait for and share the single bank charge instead of racing!',
    learningObjectives: [
      'Enforce an explicit legal state transition matrix (`INITIATED -> AUTHORIZED -> CAPTURED / REFUNDED`)',
      'Coalesce concurrent duplicate retries with the same `idempotencyKey` via `putIfAbsent` + `CompletableFuture`',
      'Trigger Saga compensation (`REFUNDED`) when capture fails after authorization',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why `if (cache.containsKey(idemKey))` Fails Under Concurrent Retries',
        durationHint: '7 min',
        instructorNarrative: [
          'If a mobile app retries a slow UPI request after 2 seconds while Request #1 is STILL talking to the bank, Request #1 has NOT written its final receipt to the cache yet! Request #2 checks `containsKey()`, sees nothing, and charges the customer a SECOND time!',
          'The SDE-3 fix: atomically insert an in-flight `CompletableFuture` placeholder using `idempotencyStore.putIfAbsent(key, promise)` BEFORE calling the bank. Concurrent Request #2 gets the existing future and calls `.join()`, receiving the exact same receipt once Request #1 completes!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-pay-fsm',
        title: 'Payment State Machine & Saga Compensation',
        caption: 'Illegal transitions (e.g., FAILED -> CAPTURED) are rejected deterministically.',
        mermaid: `stateDiagram-v2
  [*] --> INITIATED
  INITIATED --> AUTHORIZED: Bank Auth OK
  INITIATED --> FAILED: Auth Declined
  AUTHORIZED --> CAPTURED: Capture OK
  AUTHORIZED --> REFUNDED: Capture Failed (Saga Compensate)
  CAPTURED --> REFUNDED: Customer Refund`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Idempotency & Retries',
        l4: 'Stores receipt only AFTER bank call succeeds -> concurrent retries double-charge.',
        l5: 'In-flight `CompletableFuture` coalescing via `putIfAbsent`, strict state transition table, Saga compensation.',
        l6: 'Validates request payload hash against original idempotency key (rejecting key reuse with different amount!) and translates to DB unique key + `PENDING` row across pods.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run 25-Thread Payment Idempotency Lab',
      objective: 'Verify 25 concurrent retries execute strictly 1 bank call and capture failure triggers Saga compensation.',
      repoPath: 'LLD/Problem11_PaymentStateMachine/PaymentStateMachineDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem11_PaymentStateMachine/PaymentStateMachineDemo.java && java -cp /tmp/lld-out lld.payment.PaymentStateMachineDemo',
      starterPrompt: 'Add payload-mismatch detection: if a second request reuses `"idem-order-999"` with a DIFFERENT `amountPaise`, throw `IdempotencyConflictException` (HTTP 409).',
      verificationChecklist: [
        '25 simultaneous threads with same key -> `bankChargeCalls() == 1`',
        'All 25 threads receive the identical `paymentId`',
        'Capture failure transitions `AUTHORIZED -> REFUNDED`',
      ],
      files: [{ filename: 'PaymentStateMachineDemo.java', language: 'java', description: 'Compiled & verified Java 17 Payment State Machine & Idempotency lab.', code: paymentSmCode }],
    },
    quiz: [
      {
        id: 'pay-q1',
        question: 'What happens if Request #1 fails with a transient 503 network timeout before reaching the bank? Should the failed future stay in `idempotencyStore` forever?',
        options: [
          'Yes, block the user forever.',
          'No — remove the placeholder on transient failure (or only cache terminal outcomes) so a subsequent retry can succeed safely.',
          'Ignore the exception.',
          'Generate a random idempotency key.',
        ],
        correctIndex: 1,
        explanation: 'Notice our `catch` block calls `idempotencyStore.remove(idempotencyKey, promise)` on unexpected failure; in distributed payments with an uncertain timeout, you first query the bank\'s status API before retrying!',
      },
    ],
    pushbacks: [
      {
        id: 'pay-p1',
        interviewerQuestion: 'What if the bank ALREADY charged the card, and THEN your JVM crashed before completing the `CompletableFuture`?',
        whatTripsSde2: 'Saying "in-memory store handles it."',
        sde3ModelAnswer: '"In production, we persist `(idempotency_key, state=PENDING, bank_ref)` in Postgres BEFORE calling the bank AND pass `idempotency_key` to the bank API itself. After a crash, a reconciliation worker queries the bank using `idempotency_key` to settle the true outcome without ever blind-charging again."',
      },
    ],
  },
  {
    id: 'lld-mini-kafka-cb',
    number: 21,
    trackId: 'lld-cases',
    title: 'In-Memory Partitioned Broker (Mini-Kafka) & Lock-Free Circuit Breaker',
    subtitle: 'Build two core infrastructure libraries in Java 17: partitioned commit logs with consumer-group offsets + Resilience4j-style CAS Circuit Breaker.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 35,
    companies: ['Confluent', 'Uber', 'Amazon', 'Flipkart', 'Atlassian', 'Razorpay'],
    tags: ['Kafka LLD', 'Partitioning', 'Offsets', 'Circuit Breaker', 'Resilience4j', 'CAS'],
    oneLineTakeaway: 'Key-hash partitioning guarantees strict per-key ordering with horizontal parallelism; CAS `OPEN -> HALF_OPEN` guarantees only ONE probe request tests a recovering downstream.',
    learningObjectives: [
      'Implement Topics, Partitions (`hash(key) % P`), append-only logs, and Consumer Group offset commits',
      'Implement a lock-free `CLOSED -> OPEN -> HALF_OPEN` Circuit Breaker using `AtomicReference` CAS',
      'Explain why `HALF_OPEN` must allow only a single (or bounded N) probe call instead of flooding a recovering service',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why Partitioning Enables Ordering + Parallelism',
        durationHint: '6 min',
        instructorNarrative: [
          'Global total ordering across all events limits throughput to 1 consumer. By hashing `orderId -> partitionIdx`, all events for `order-42` (`CREATED`, `PAID`, `SHIPPED`) land in the exact same partition in order, while `order-43` processes concurrently on another partition!',
        ],
      },
      {
        stepNumber: 2,
        title: 'The `HALF_OPEN` Thundering-Herd Trap in Circuit Breakers',
        durationHint: '6 min',
        instructorNarrative: [
          'When `openCooldownMs` expires, 500 threads call `allowCall()` simultaneously. If you do `if (expired) { state = HALF_OPEN; return true; }`, all 500 threads slam the fragile recovering server! Using `state.compareAndSet(State.OPEN, State.HALF_OPEN)` guarantees strictly ONE probe thread passes while the other 499 keep failing fast.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'lld-cb-fsm',
        title: 'Lock-Free Circuit Breaker State Machine',
        caption: 'CAS on OPEN -> HALF_OPEN ensures single-probe recovery.',
        mermaid: `stateDiagram-v2
  [*] --> CLOSED
  CLOSED --> OPEN: failures >= threshold
  OPEN --> HALF_OPEN: cooldown elapsed (CAS 1 probe)
  HALF_OPEN --> CLOSED: probe succeeds
  HALF_OPEN --> OPEN: probe fails`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Infrastructure Design',
        l4: 'Single synchronized queue for broker; plain boolean flag for circuit breaker.',
        l5: 'Key-hashed partitions + consumer-group offsets; CAS `CLOSED/OPEN/HALF_OPEN` circuit breaker.',
        l6: 'Upgrades circuit breaker to a ring-buffer sliding window (% error rate over last N calls) and adds blocking `Condition` wakeup for idle Kafka consumers.',
      },
    ],
    handsOnLab: {
      title: 'Compile & Run Mini-Kafka + Circuit Breaker Lab',
      objective: 'Verify per-key partition ordering, offset commits, and single-probe HALF_OPEN recovery.',
      repoPath: 'LLD/Problem12_MiniKafkaAndCircuitBreaker/MiniKafkaCircuitBreakerDemo.java',
      runCommand: 'javac -d /tmp/lld-out LLD/Problem12_MiniKafkaAndCircuitBreaker/MiniKafkaCircuitBreakerDemo.java && java -cp /tmp/lld-out lld.broker.MiniKafkaCircuitBreakerDemo',
      starterPrompt: 'Upgrade `CircuitBreaker` from consecutive-failure count to a sliding window of the last 20 calls tripping when error rate >= 50%.',
      verificationChecklist: [
        'Same key always routes to the same partition',
        'Committed offset advances consumer cursor cleanly',
        'CircuitBreaker trips OPEN, fast-fails during cooldown, allows 1 HALF_OPEN probe, and recovers to CLOSED',
      ],
      files: [{ filename: 'MiniKafkaCircuitBreakerDemo.java', language: 'java', description: 'Compiled & verified Java 17 Mini-Kafka + Lock-Free Circuit Breaker.', code: miniKafkaCode }],
    },
    quiz: [
      {
        id: 'mk-q1',
        question: 'In `CircuitBreaker.allowCall()`, why is `state.compareAndSet(OPEN, HALF_OPEN)` critical when the cooldown expires?',
        options: [
          'It saves 1 byte of memory.',
          'It ensures only ONE thread wins the transition to HALF_OPEN to send a single health-probe request instead of letting hundreds of concurrent threads flood the recovering service.',
          'It resets the system clock.',
          'It makes CLOSED state faster.',
        ],
        correctIndex: 1,
        explanation: 'Without CAS, every thread seeing an expired cooldown would enter HALF_OPEN simultaneously and re-crash the recovering downstream.',
      },
    ],
    pushbacks: [
      {
        id: 'mk-p1',
        interviewerQuestion: 'In your Mini-Kafka, what happens if a consumer crashes AFTER reading a batch of 10 messages and BEFORE calling `commitOffset()`?',
        whatTripsSde2: 'Saying "those 10 messages are lost."',
        sde3ModelAnswer: '"Nothing is lost! Because the offset was not committed, the next consumer in the group re-polls from the last committed offset — giving At-Least-Once delivery. Therefore downstream consumers MUST be idempotent (e.g., deduplicate by message offset or eventId)."',
      },
    ],
  },
];

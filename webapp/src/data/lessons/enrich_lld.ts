import type { LessonStep, DiagramSpec, DepthLadderRow, CodeFile, QuizQuestion, PushbackCard } from '../../types/curriculum';

export interface LessonEnrichment {
  extraSteps?: LessonStep[];
  extraDiagrams?: DiagramSpec[];
  extraDepthRows?: DepthLadderRow[];
  extraLabFiles?: CodeFile[];
  extraQuiz?: QuizQuestion[];
  extraPushbacks?: PushbackCard[];
}

export const LLD_ENRICHMENTS: Record<string, LessonEnrichment> = {
  'playbook-sde3-rubric': {
    extraPushbacks: [
      {
        id: 'pb-01-2',
        interviewerQuestion: 'You spent 8 minutes on requirements and math — now we only have 25 minutes left. How do you recover without looking rushed?',
        whatTripsSde2: 'Panicking, skipping the API/data model, and rushing into drawing 15 disconnected boxes.',
        sde3ModelAnswer: 'Explicitly time-box aloud: "Let me lock the 2 core invariants and draw the minimal v1 write/read path in 5 minutes so we reserve 15 minutes for the deep dive on [sharding/contention/failover]." Interviewers reward conscious time ownership over robotic template completion.',
        mutationTwist: 'What if the interviewer interrupts at minute 10 and says "Skip capacity math, jump straight to failure modes"?',
      },
    ],
  },
  'playbook-interview-tooling': {
    extraDepthRows: [
      { dimension: 'Local Verification', l4: 'Never tests concurrency or DB locks locally', l5: 'Runs `CountDownLatch` Java stress tests + local Docker Postgres/Redis', l6: 'Profiles p99 tail latency with `k6`/`wrk` and inspects `EXPLAIN ANALYZE` plans' },
    ],
    extraPushbacks: [
      {
        id: 'pb-02-2',
        interviewerQuestion: 'During a 90-minute machine coding round, your IDE autocomplete breaks or you are forced into a plain browser editor like CoderPad. How do you keep pace?',
        whatTripsSde2: 'Getting flustered by missing imports or boilerplate getters/setters and running out of time before testing concurrency.',
        sde3ModelAnswer: 'Use Java 17 `record` types for all immutable Value Objects and DTOs (cuts 60% of boilerplate), import `java.util.*` and `java.util.concurrent.*` upfront, keep everything in clean static/package-private classes inside one runnable file if needed, and write the `CountDownLatch` concurrency test at minute 55 before adding bonus features.',
        mutationTwist: 'How do you structure a 45-minute OOD round where no code execution is allowed vs a 90-minute executable machine coding round?',
      },
    ],
  },
  'playbook-security-privacy': {
    extraDepthRows: [
      { dimension: 'Compliance & PII', l4: 'Logs raw PAN/phone numbers in Splunk/CloudWatch', l5: 'Redacts PII in logs + uses TLS 1.3 + KMS Envelope Encryption', l6: 'Blind HMAC search indexes + per-tenant KMS DEKs + RBI data residency isolation' },
    ],
    extraPushbacks: [
      {
        id: 'pb-03-2',
        interviewerQuestion: 'Our RBI audit says a compromised DB replica must NEVER expose customer PAN/Aadhaar numbers, yet support agents still need to search by exact PAN. How do you design this?',
        whatTripsSde2: 'Saying "encrypt the whole disk with AWS EBS encryption" (useless if an attacker dumps SQL rows) or hashing PAN without a secret salt (vulnerable to rainbow tables over the small PAN space).',
        sde3ModelAnswer: 'Use **Envelope Encryption** via KMS (per-tenant DEK wrapped by KMS KEK) to AES-256-GCM encrypt the `pan_ciphertext` column, AND store a separate indexed `pan_blind_index = HMAC-SHA256(pepper_from_KMS, normalized_pan)` column for O(1) exact-match lookups without decrypting the table. Enforce short-lived RBAC + audit log on every decrypt call.',
        mutationTwist: 'How do you rotate the KMS KEK or HMAC pepper with zero downtime across 500M rows?',
      },
    ],
  },
  'playbook-migrations-rfcs': {
    extraDepthRows: [
      { dimension: 'Schema Evolution', l4: 'Runs blocking `ALTER TABLE ADD COLUMN ... NOT NULL` in prod', l5: 'Uses Expand-Contract (nullable column -> dual-write -> backfill -> enforce -> drop)', l6: 'Zero-downtime online DDL (`gh-ost`/`pt-online-schema-change`) + automated rollback runbook' },
      { dimension: 'Cutover Verification', l4: 'Flips traffic 100% overnight and hopes for the best', l5: 'Shadow reads + diff comparator + canary rollout (1% -> 10% -> 100%)', l6: 'Delayed semantic drift re-verifier + reverse dual-write safety net for instant post-cutover rollback' },
    ],
    extraPushbacks: [
      {
        id: 'pb-04-2',
        interviewerQuestion: 'During dual-write migration from MySQL to DynamoDB, your shadow-read comparator finds 0.03% drift. Do you cut over or abort?',
        whatTripsSde2: 'Saying "0.03% is small, let us cut over and fix later" or "stop the entire migration and start over."',
        sde3ModelAnswer: 'Classify the drift first: is it **replication lag** (eventual consistency window between async dual-write and shadow read) or **semantic bug** (timezone/rounding/missing delete tombstone)? Add a delayed re-verification queue (re-check drifted keys after 5 seconds). Only cut over once true semantic drift is 0.00% for 48 hours on financial/authoritative tables.',
        mutationTwist: 'How do you safely roll back 2 hours AFTER cutover if a p99 latency regression appears in the new store?',
      },
    ],
  },
  'playbook-sre-finops': {
    extraDepthRows: [
      { dimension: 'Cloud FinOps', l4: 'Ignores cloud costs in HLD interviews', l5: 'Estimates storage/RAM/egress costs and compares 3x replication vs Erasure Coding', l6: 'Eliminates Cross-AZ transfer via Topology-Aware Routing, VPC Gateway Endpoints, and GPU KV-cache sizing' },
    ],
    extraPushbacks: [
      {
        id: 'pb-05-2',
        interviewerQuestion: 'Our AWS bill jumped $120k/month after launching a multi-AZ microservice mesh. Where do you look first?',
        whatTripsSde2: 'Immediately proposing to rewrite Java services in Rust or downsizing EC2 instances without profiling network transfer.',
        sde3ModelAnswer: 'Check **Cross-AZ Data Transfer** ($0.01/GB each way = $0.02/GB round-trip) and **NAT Gateway processing** ($0.045/GB) first. Enabling **Topology-Aware Routing** (keep Kafka consumers, Redis reads, and gRPC calls within the same AZ), adding **VPC Gateway Endpoints** for S3/DynamoDB, and enabling zstd/LZ4 compression on Kafka/gRPC typically cuts 40–60% of cloud bills in one sprint.',
        mutationTwist: 'What is the trade-off of AZ-local routing when one AZ has a traffic imbalance or hot shard?',
      },
    ],
  },

  // TRACK 1: LLD FOUNDATIONS
  'lld-oop-solid-invariants': {
    extraDepthRows: [
      { dimension: 'Domain Invariants', l4: 'Validates fields in Controller/Service with if-checks', l5: 'Encapsulates invariants inside immutable Value Objects (`Money`, `Email`)', l6: 'Uses sealed interfaces + illegal-state-unrepresentable types across bounded contexts' },
      { dimension: 'Financial Math', l4: 'Uses `double` for prices/balances', l5: 'Uses `long` minor units (paise/cents) or `BigDecimal` with explicit RoundingMode', l6: 'Enforces currency-tagged `Money` records + deterministic remainder distribution so sum == total' },
    ],
    extraQuiz: [
      {
        id: 'q-06-extra-1',
        question: 'Why does exposing `public List<OrderItem> getItems()` returning the internal `ArrayList` violate encapsulation even if the field is `private final`?',
        options: [
          'Because `final` only freezes the reference, not the list contents — callers can call `order.getItems().clear()` bypassing total-price invariants',
          'Because `ArrayList` is not Serializable',
          'Because Java 17 forbids `private final` collections',
          'Because `getItems()` allocates too much heap memory',
        ],
        correctIndex: 0,
        explanation: 'A `private final List` reference prevents reassignment, not mutation. Return `List.copyOf(items)` or `Collections.unmodifiableList(...)` so all mutations go through domain methods that enforce invariants.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-06-2',
        interviewerQuestion: 'When does applying SOLID (specifically DIP + OCP) actually HURT an LLD interview solution?',
        whatTripsSde2: 'Dogmatically creating `IFoo` + `FooImpl` for every single DTO and helper class, wasting 20 minutes on empty interfaces.',
        sde3ModelAnswer: 'Introduce an interface ONLY at genuine variation seams (Pricing, Eviction, Persistence, External Gateway) or test boundaries (`Clock`, `IdGenerator`). Keep pure domain entities and Value Objects concrete (`record`) so the design stays readable and changes stay localized.',
        mutationTwist: 'Show where you would deliberately NOT add an interface in a Parking Lot design.',
      },
    ],
  },
  'lld-pragmatic-patterns': {
    extraDepthRows: [
      { dimension: 'State Management', l4: 'Nested `if/else` checking enum status across 4 services', l5: 'Explicit State transition table or State Pattern with illegal-transition exceptions', l6: 'Event-sourced or guarded finite state machine with idempotency + audit log' },
      { dimension: 'Extensibility', l4: 'Hardcodes new rules inside `Service.process()`', l5: 'Pluggable Strategy/Specification injected via constructor', l6: 'Composable AST/Pipeline (Chain of Responsibility + Composite) with hot-reloadable config' },
    ],
    extraQuiz: [
      {
        id: 'q-07-extra-1',
        question: 'In a payment orchestrator, why is a `Map<State, Set<State>>` or State Pattern strictly safer than scattering `if (order.status == PAID)` across methods?',
        options: [
          'It centralizes every legal transition in one place so impossible jumps (e.g. `FAILED -> CAPTURED`) fail fast with `IllegalStateException`',
          'It makes the JVM skip garbage collection',
          'It eliminates the need for database transactions',
          'It replaces all unit tests automatically',
        ],
        correctIndex: 0,
        explanation: 'Centralizing legal state transitions prevents silent state corruption when concurrent retries or webhook callbacks arrive out of order.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-07-2',
        interviewerQuestion: 'Why do Staff interviewers hate the classic `Singleton.getInstance()` pattern in machine coding rounds?',
        whatTripsSde2: 'Defending Singleton as "memory efficient" or "standard GoF pattern".',
        sde3ModelAnswer: 'Global static Singletons hide dependencies, leak state across parallel unit tests, and make injecting a deterministic `Clock` or mock repository impossible. Instead, instantiate a single instance in `main()` / Spring DI and pass it via **Constructor Injection**.',
        mutationTwist: 'How do you enforce single-instance semantics cleanly in Java without static `getInstance()`?',
      },
    ],
  },
  'lld-jmm-concurrency': {
    extraDepthRows: [
      { dimension: 'Lock Granularity', l4: 'Puts `synchronized` on entire service methods', l5: 'Uses per-entity locks, lock striping, or `ConcurrentHashMap.compute`', l6: 'Uses lock-free CAS (`AtomicReference` immutable snapshots) and measures contention vs cache-line bouncing' },
      { dimension: 'Visibility & Atomicity', l4: 'Assumes `volatile int count; count++` is thread-safe', l5: 'Distinguishes visibility (`volatile`) from compound atomicity (`AtomicInteger`/lock)', l6: 'Reasons explicitly about happens-before edges, false sharing, and `StampedLock` optimistic reads' },
    ],
    extraQuiz: [
      {
        id: 'q-08-extra-1',
        question: 'Why is `ConcurrentHashMap` NOT sufficient by itself to make `if (map.get(k) < limit) map.put(k, map.get(k) + 1)` thread-safe?',
        options: [
          'Because `get()` and `put()` are two separate operations; another thread can interleave between them (check-then-act race). Use `compute()` or `merge()` instead.',
          'Because `ConcurrentHashMap` does not support `Integer` keys',
          'Because `ConcurrentHashMap` is only safe for single-threaded reads',
          'Because `put()` does not flush CPU caches',
        ],
        correctIndex: 0,
        explanation: 'Thread-safe collections only make *individual* method calls atomic. Compound check-then-act invariants require `map.compute(k, ...)` or an explicit lock/CAS loop.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-08-2',
        interviewerQuestion: 'When is `ReadWriteLock` actually SLOWER than a plain `ReentrantLock`?',
        whatTripsSde2: 'Claiming ReadWriteLock is always faster whenever reads > writes.',
        sde3ModelAnswer: 'When critical sections are ultra-short (nanoseconds, like a HashMap lookup), updating the shared reader-count atomic variable causes L1/L2 cache-line bouncing across CPU cores, making `ReadWriteLock` slower than `ReentrantLock` or `StampedLock.tryOptimisticRead()`. Also, for LRU Cache, `get()` mutates the DLL so it is a WRITE, not a read!',
        mutationTwist: 'Explain how `StampedLock.tryOptimisticRead()` avoids cache-line writes on the read path.',
      },
    ],
  },
  'lld-clean-arch-ddd': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Deterministic Concurrency Testing with `CountDownLatch` & `MutableClock`',
        instructorNarrative: [
          'The fastest way to prove SDE-3 mastery in a 90-minute machine coding round is ending with a **deterministic concurrent stress test** that proves your invariants hold under 30–50 simultaneous threads. Never rely on `Thread.sleep(100)` — use a 3-latch barrier (`ready`, `start`, `done`) so every thread hits your critical section on the exact same microsecond!',
          'Combine that with an injectable `MutableClock` (subclassing `java.time.Clock`) so you can verify 10-minute seat-hold TTL expiry, hourly parking fees, and circuit-breaker cooldowns in <5 milliseconds with zero test flakiness.',
        ],
        bulletPoints: [
          'Use `ready.await(); start.countDown(); done.await();` to force maximum lock/CAS contention in tests.',
          'Assert exact domain invariants (`winners.get() == 1`, `bankCalls == 1`, `sum(balances) == 0`) instead of printing logs.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Layering & DI', l4: 'Mixes `System.out`, SQL, and business rules in one class', l5: 'Separates Model, Repository interface, Strategy, and Service with constructor DI', l6: 'Hexagonal Architecture (Ports & Adapters) with injectable `Clock`, `IdGenerator`, and zero framework coupling in domain' },
      { dimension: 'Concurrency Verification', l4: 'Writes 1-thread happy-path `main()` prints', l5: 'Uses `CountDownLatch` barrier to slam 30–50 threads simultaneously', l6: 'Verifies exact invariants (1 winner, 0 lost paise, 0 deadlocks) with deterministic `MutableClock` and failure injection' },
    ],
    extraQuiz: [
      {
        id: 'q-09-extra-1',
        question: 'Why should your LLD domain service accept a `java.time.Clock` via constructor injection instead of calling `Instant.now()` directly?',
        options: [
          'So unit tests can inject a deterministic `MutableClock` and test 10-minute TTL expiry in 1 millisecond without flaky `Thread.sleep()`',
          'Because `Instant.now()` is deprecated in Java 17',
          'Because `Clock` runs on a GPU thread',
          'Because `Instant.now()` cannot measure milliseconds',
        ],
        correctIndex: 0,
        explanation: 'Injecting `Clock` turns time-dependent logic (TTLs, cooldowns, hourly pricing) into deterministic, instant, zero-flake unit tests — a huge SDE-3 signal in machine coding rounds.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-09-2',
        interviewerQuestion: 'In a 90-minute machine coding round, how do you decide how many packages/files to create without over-engineering?',
        whatTripsSde2: 'Creating 25 tiny files with DTO mappers and factories, then failing to finish the core business logic.',
        sde3ModelAnswer: 'Stick to 4 clean layers: `model/` (entities + records), `strategy/` (pluggable policies), `repository/` (in-memory interfaces), `service/` (orchestration + concurrency). Spend minutes 0–10 designing invariants, 10–65 coding core + concurrency, 65–80 writing the `CountDownLatch` stress test, and 80–90 handling edge cases.',
        mutationTwist: 'What is the very first thing you refactor if the interviewer adds a persistent SQL database requirement at minute 75?',
      },
    ],
  },

  // TRACK 2: 12 JAVA LLD CASE STUDIES
  'lld-parking-lot': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Production Hardening: Immutable Ticket Ownership & Contention Scaling',
        instructorNarrative: [
          'Look closely at `exit(ticketId)`: an SDE-2 often writes `exit(ticketId, vehicleType)`, trusting the caller to pass the vehicle type at exit! If a malicious or buggy gate scanner passes `BIKE` for a `TRUCK`, you undercharge by 5x. Always store `vehicleType` immutably inside `ParkingTicket` at entry time.',
          'Second, notice `activeTickets`: when all mutations happen inside `allocationLock`, wrapping `activeTickets` in `ConcurrentHashMap` is redundant overhead — a plain `HashMap` protected by the lock clearly communicates the thread-confinement contract. To scale beyond one global lock for a 10-floor airport garage, shard locks **per floor** or maintain per-`SpotType` concurrent `PriorityQueue`/heaps.',
        ],
        bulletPoints: [
          'Store `vehicleType` on `ParkingTicket` so `exit(ticketId)` computes fees from authoritative entry state.',
          'Match lock scope to data structure: never stack `ConcurrentHashMap` unnecessarily under an exclusive lock.',
          'Upgrade `NearestFloorAllocationStrategy` from O(N) linear scan to O(log N) min-heap per `(SpotType)` when spots > 10,000.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Spot Allocation Complexity', l4: 'O(N) scan over all spots on every entry', l5: 'Pluggable `SpotAllocationStrategy` + `ReentrantLock(true)` fairness', l6: 'Per-`SpotType` Min-Heaps keyed by `(floor, distanceToGate)` -> O(log N) park & exit' },
      { dimension: 'Multi-Gate Concurrency', l4: 'No locking; two gates assign the same spot', l5: 'Single fair `ReentrantLock` guaranteeing 1 winner per spot', l6: 'Per-floor lock striping + idempotent gate-entry tokens to handle sensor retries' },
    ],
    extraQuiz: [
      {
        id: 'q-10-2',
        question: 'Why should `ParkingTicket` store `VehicleType` instead of accepting `VehicleType` as a parameter to `exit(ticketId)`?',
        options: [
          'Prevents caller spoofing/mismatch bugs and keeps the ticket self-contained as the authoritative billing record',
          'Because Java records require at least 5 fields',
          'Because `PricingStrategy` cannot read enums',
          'To reduce JVM heap usage',
        ],
        correctIndex: 0,
        explanation: 'Authoritative state belongs on the domain entity (`ParkingTicket`), not trusted from untrusted exit-gate callers.',
      },
      {
        id: 'q-10-3',
        question: 'How do you scale `findSpot()` from O(N) to O(log N) for a 50,000-spot airport parking complex with 4 entry gates?',
        options: [
          'Maintain a `PriorityQueue<ParkingSpot>` (min-heap) per `(EntryGate, SpotType)` ordered by walking distance, popping on `park()` and re-inserting on `exit()`',
          'Add more `synchronized` blocks around the linear scan',
          'Convert the `ArrayList` to a `LinkedList`',
          'Store all spots in a `ThreadLocal`',
        ],
        correctIndex: 0,
        explanation: 'Per-gate, per-type min-heaps make allocation O(log N) and cleanly handle multi-gate nearest-spot requirements.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-10-2',
        interviewerQuestion: 'What if a car parks in a LARGE spot because all REGULAR spots are full, and later we want to add EV charging spots with per-kWh billing?',
        whatTripsSde2: 'Adding `boolean isEv` flags and `if/else` chains inside `ParkingLotService`.',
        sde3ModelAnswer: 'Extend `SpotType` / `SpotCapability` (e.g., `Set<Capability>`) for matching, and compose `PricingStrategy` via the **Decorator Pattern** (`EvChargingPricingDecorator` wrapping `HourlyPricingStrategy`) so base parking math stays untouched (OCP).',
        mutationTwist: 'How do you handle a driver who loses their physical ticket at the exit gate?',
      },
    ],
  },
  'lld-bookmyshow': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Atomic Multi-Seat Holds Without Deadlocks (Lexicographical Lock Ordering)',
        instructorNarrative: [
          'Real BookMyShow / Coldplay users rarely book 1 seat — they select `[A4, A2, A3]` together. If User 1 locks `A4 -> A2` while User 2 locks `A2 -> A4`, both threads deadlock permanently!',
          'The textbook SDE-3 invariant is **Total Lock Ordering**: deduplicate and sort `seatIds` lexicographically (`A2 -> A3 -> A4`), acquire every `ShowSeat.lock` in that exact global order, verify ALL seats are `AVAILABLE` (applying lazy TTL expiry inside each lock), and either hold ALL or hold NONE (releasing locks in reverse order in `finally`). Also validate `showId` and `seatId` upfront so invalid inputs throw `IllegalArgumentException`, never `NullPointerException`.',
        ],
        bulletPoints: [
          'Deadlock freedom requires breaking circular-wait via strict lexicographical lock ordering (`sorted()`).',
          'All-or-nothing check: verify every seat is `AVAILABLE` before mutating any seat to `HELD`.',
          'Always validate `showId` and `seatId` with `IllegalArgumentException` instead of risking NPE.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Multi-Seat Locking', l4: 'Loops over `seatIds` locking in user-clicked order (deadlock!)', l5: 'Sorts `seatIds` globally before acquiring per-seat `ReentrantLock`s', l6: 'Combines sorted locks in-memory with Redis Lua / Postgres `SELECT ... ORDER BY seat_id FOR UPDATE` in distributed mode' },
      { dimension: 'Hold Expiration', l4: 'Relies only on a background cron job every 60 seconds', l5: 'Lazy expiry check (`effectiveStatus(clock.instant())`) inside the seat lock', l6: 'Lazy expiry for correctness + async sweeper only for UI seat-map cache & metrics' },
    ],
    extraQuiz: [
      {
        id: 'q-11-2',
        question: 'User A requests seats `[A3, A1]` and User B requests `[A1, A3]` simultaneously. How does `holdSeats()` prevent deadlock?',
        options: [
          'Deduplicate and sort `seatIds` lexicographically (`A1` then `A3`) before acquiring per-seat locks, eliminating circular wait',
          'Use `Thread.sleep(random)` before locking',
          'Put seats in a `ConcurrentHashMap` with no locks',
          'Allow partial holds so User A gets A3 and User B gets A1',
        ],
        correctIndex: 0,
        explanation: 'A strict global lock ordering (`A1 < A3`) mathematically eliminates circular wait, making deadlock impossible while preserving all-or-nothing atomicity.',
      },
      {
        id: 'q-11-3',
        question: 'Why must `effectiveStatus(now)` run INSIDE the `ShowSeat` lock even if you have a background TTL cleanup thread?',
        options: [
          'Because the background sweeper can lag or GC-pause; lazy expiry inside the lock guarantees a newly expired hold can never be confirmed and is immediately reusable',
          'Because Java cannot run background threads',
          'Because `ReentrantLock` automatically deletes expired objects',
          'Because it eliminates the need for `Clock`',
        ],
        correctIndex: 0,
        explanation: 'Correctness must NEVER depend on background-job timing. Lazy expiry inside the critical section enforces exact TTL semantics.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-11-2',
        interviewerQuestion: 'Payment webhook arrives 3 seconds AFTER the 10-minute seat hold expired, and another user has already booked seat A1. What happens?',
        whatTripsSde2: 'Force-overwriting the booking or ignoring the webhook and keeping the customer money.',
        sde3ModelAnswer: '`confirmHold` checks `effectiveStatus(now) == HELD && activeHold.holdId == holdId` atomically and returns `Empty`. The Payment Orchestrator treats a failed confirmation after successful capture as a **Late Payment Conflict** and automatically triggers an idempotent **Saga Refund** + notifies the user.',
        mutationTwist: 'How do you extend a hold by 2 minutes if the user is actively completing 3DS OTP?',
      },
    ],
  },
  'lld-splitwise': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Complete Strategy Registry (EQUAL, EXACT, PERCENT) & Min-Cash-Flow Limits',
        instructorNarrative: [
          'Notice a classic interview bug: declaring `PERCENT` in `SplitType` enum without registering `PercentSplitStrategy` in `strategies` causes a runtime `NullPointerException`! Use **basis points** (`10_000 = 100.00%`) instead of `double` percentages, validate `sum == 10_000`, compute `(totalPaise * bps) / 10_000`, and distribute any integer-division remainder paise deterministically so `sum(shares) == totalPaise` strictly.',
          'For `simplifyDebts()`, our two Max-Heaps greedy algorithm runs in `O(U log U)` and guarantees at most `U - 1` transactions. Mention to the Bar Raiser that finding the *absolute* minimum number of transactions is NP-Complete (Subset Sum), and greedy max-creditor vs max-debtor matching is the optimal practical heuristic used in production.',
        ],
        bulletPoints: [
          'Every `SplitType` enum value MUST have a registered strategy and unit test (`EQUAL`, `EXACT`, `PERCENT`).',
          'Represent percentages in integer basis points (`10_000 = 100%`) and distribute remainder paise so zero money is created or destroyed.',
          'Call out NP-Completeness of exact min-transactions vs `O(U log U)` max-heap greedy simplification.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Split Math Accuracy', l4: 'Uses `double` and rounds each share to 2 decimals (loses Rs 0.01)', l5: 'Uses `long` paise + deterministic remainder distribution on `EQUAL` and `PERCENT`', l6: 'Multi-currency ledger with FX rate snapshot at expense time + audit-proof double-entry postings' },
      { dimension: 'Debt Simplification', l4: 'Tracks pairwise N^2 matrix without simplification', l5: 'Net balance per user + two Max-Heaps greedy matching (`O(U log U)`)', l6: 'Group-scoped vs global simplification + NP-Complete Subset-Sum discussion + incremental update' },
    ],
    extraQuiz: [
      {
        id: 'q-12-2',
        question: 'Rs 100.01 (10001 paise) is split by PERCENT: 33.33% (3333 bps), 33.33% (3333 bps), 33.34% (3334 bps). Integer division gives 3333 + 3333 + 3334 = 10000 paise. What happens to the missing 1 paise?',
        options: [
          'Distribute the remainder (`totalPaise - allocated = 1`) deterministically (+1 paise to the first participant) so `sum(shares) == 10001` strictly',
          'Drop the 1 paise as rounding error',
          'Switch to `float` so everyone pays 33.33666',
          'Throw an exception whenever an amount is not divisible by 100',
        ],
        correctIndex: 0,
        explanation: 'Conservation of money is a non-negotiable financial invariant: `sum(netBalances)` across all users MUST always equal exactly 0 paise.',
      },
      {
        id: 'q-12-3',
        question: 'What is the time complexity of the Max-Heap greedy `simplifyDebts()` algorithm for `U` users in a group?',
        options: [
          'O(U log U), producing at most U - 1 settlement transfers',
          'O(2^U) exponential time',
          'O(U^3) matrix multiplication',
          'O(1) constant time',
        ],
        correctIndex: 0,
        explanation: 'Each poll settles at least one user (creditor or debtor) completely, so the while loop executes at most `U - 1` iterations, each doing O(log U) heap ops.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-12-2',
        interviewerQuestion: 'Can two users in a group be simplified so that Alice pays Dave even though Alice never shared an expense with Dave? What if users hate that?',
        whatTripsSde2: 'Not realizing net-balance simplification creates transitive edges between strangers.',
        sde3ModelAnswer: 'Yes — collapsing pairwise balances to net balances creates transitive settlements. In Splitwise, `simplifyDebts` is a **group-level opt-in toggle**. When disabled, you keep the pairwise `Map<UserPair, Long>` edge balances; when enabled, you project to net balances and run max-heap simplification.',
        mutationTwist: 'How do you support editing or deleting a past expense without corrupting historical settlement receipts?',
      },
    ],
  },
  'lld-lru-cache': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'TTL Purge-Before-Evict & Scaling Beyond a Single Lock (Sharded Striping)',
        instructorNarrative: [
          'A subtle bug in naive LRU+TTL caches: when `map.size() == capacity`, blindly evicting `tail.prev` can evict a **live** entry while an **expired** entry sits near the head! Always purge expired entries first (or maintain a min-heap by `expiresAtMs`) before evicting a live LRU entry.',
          'For 100k+ QPS read-heavy workloads, a single `ReentrantLock` becomes a bottleneck because `get()` mutates the doubly-linked list. Scale by **Lock Striping** (partition keys across `N = 16` or `64` independent `ThreadSafeLruCache` shards using `hash(key) & (N - 1)`) or adopt Caffeine-style **ring-buffer read batching** (`W-TinyLFU`).',
        ],
        bulletPoints: [
          'Purge expired entries before evicting live `tail.prev` entries during `put()`.',
          'Never use `ReadWriteLock` for LRU — `get()` writes `prev`/`next` pointers!',
          'Scale throughput linearly with 16–64 lock-striped LRU shards (at the cost of approximate global LRU order).',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Concurrency Scaling', l4: '`synchronized` on all methods', l5: 'Single `ReentrantLock` (explicitly rejecting `ReadWriteLock` because `get()` mutates DLL)', l6: 'Sharded Lock Striping (`N` independent LRU segments) + Caffeine-style batched recency ring buffer' },
      { dimension: 'TTL Eviction', l4: 'No TTL or only checks TTL on `get()` (expired entries leak memory)', l5: 'Lazy expiry on `get()` + purge expired entries before evicting live LRU on `put()`', l6: 'Hierarchical Timing Wheel / min-heap expiry queue + bounded background sweeper' },
    ],
    extraQuiz: [
      {
        id: 'q-13-2',
        question: 'Cache capacity is 2. Key `"live"` (TTL 60s) is LRU, and key `"short"` (TTL 0.5s) is MRU. After 0.6s, `put("fresh", ...)` is called. What MUST happen?',
        options: [
          'Purge the expired `"short"` entry first so live key `"live"` is preserved alongside `"fresh"`',
          'Evict `"live"` because it is at `tail.prev`, keeping the expired `"short"`',
          'Throw `OutOfMemoryError`',
          'Increase capacity to 3 automatically',
        ],
        correctIndex: 0,
        explanation: 'Evicting a valid entry while retaining a dead expired entry hurts hit ratio. Purging expired nodes before capacity eviction protects live working sets.',
      },
      {
        id: 'q-13-3',
        question: 'How does Lock Striping (e.g. 16 shards) scale an in-memory LRU cache, and what is the exact trade-off?',
        options: [
          '16x less lock contention because different keys lock different shards, at the trade-off of per-shard (approximate global) LRU eviction order',
          'Zero memory overhead and exact global LRU order',
          'Eliminates the HashMap completely',
          'Allows `ReadWriteLock` to work on `get()`',
        ],
        correctIndex: 0,
        explanation: 'Sharding trades strict global eviction order for near-linear multi-core throughput — the exact trade-off used by Guava Cache and `ConcurrentHashMap`.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-13-2',
        interviewerQuestion: 'A single scan of 10 million cold keys hits your 100k-entry LRU cache and wipes out the entire hot working set. How do you defend against scan pollution?',
        whatTripsSde2: 'Saying "just increase cache RAM" or "switch to FIFO".',
        sde3ModelAnswer: 'Replace pure LRU with **SLRU (Segmented LRU)** (Probationary + Protected segments — a key must be hit twice to enter Protected) or **W-TinyLFU** (used in Java Caffeine: a Count-Min Sketch admission filter compares incoming frequency against the eviction victim before admitting).',
        mutationTwist: 'How would you implement an O(1) LFU cache in Java using a frequency-indexed map of doubly-linked lists?',
      },
    ],
  },
  'lld-rate-limiter': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Subtle CAS Pitfall: Monotonic Clock Rewind & Strategy Pluggability',
        instructorNarrative: [
          'Look at our `TokenBucketRateLimiter.allowRequest()` CAS loop: a notorious bug even senior engineers miss is reading `long now = System.nanoTime()` **before** `while (true)`. If Thread A reads `T1`, gets preempted by the OS, and Thread B commits `T2 > T1`, then Thread A retries CAS with stale `T1` and rewinds `lastRefillNanos` backwards!',
          'The fix is two lines: read `System.nanoTime()` **inside** the `while (true)` loop AND clamp `long now = Math.max(cur.lastRefillNanos(), System.nanoTime())`. Always use `System.nanoTime()` (monotonic) rather than `System.currentTimeMillis()` (which jumps backwards on NTP sync!).',
        ],
        bulletPoints: [
          'ALWAYS read `System.nanoTime()` inside the CAS retry loop and clamp `>= cur.lastRefillNanos()`.',
          'Never use wall-clock `currentTimeMillis()` for elapsed durations — NTP clock adjustments break refill math.',
          'Keep `RateLimiter` as a Strategy interface so Sliding Window Log / Leaky Bucket can be swapped per tenant tier.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Concurrency Primitive', l4: '`synchronized` method on the entire RateLimiter across all clients', l5: '`ConcurrentHashMap<clientId, AtomicReference<BucketState>>` lock-free CAS', l6: 'Monotonic `nanoTime()` inside CAS loop + bounded idle-bucket eviction (LRU/TTL) to prevent OOM on million-IP DDoS' },
      { dimension: 'Algorithm Trade-offs', l4: 'Fixed Window counter (suffers 2x boundary burst spike)', l5: 'Token Bucket (allows controlled bursts) vs Leaky Bucket (smooth egress)', l6: 'Sliding Window Counter (O(1) memory, smooths boundary) + weighted cost (`allowRequest(id, cost)` for LLM tokens)' },
    ],
    extraQuiz: [
      {
        id: 'q-14-2',
        question: 'Why MUST `System.nanoTime()` be called INSIDE the `while (true)` CAS retry loop in `TokenBucketRateLimiter`?',
        options: [
          'If read outside the loop, a preempted thread retrying CAS can overwrite `lastRefillNanos` with a stale earlier timestamp, rewinding the bucket clock',
          'Because `System.nanoTime()` throws an exception if called outside a loop',
          'Because `AtomicReference` cannot store `long` values',
          'To force a GC pause between retries',
        ],
        correctIndex: 0,
        explanation: 'Reading fresh monotonic time inside the loop and clamping `Math.max(cur.lastRefillNanos(), System.nanoTime())` prevents stale-timestamp clock rewind under contention.',
      },
      {
        id: 'q-14-3',
        question: 'What memory leak occurs in `ConcurrentHashMap<String, AtomicReference<BucketState>>` if an attacker sends requests from 50 million unique spoofed IP addresses?',
        options: [
          'Unbounded map growth causes `OutOfMemoryError`; fix by evicting idle buckets via a bounded LRU/Caffeine cache with `expireAfterAccess`',
          'No leak — `ConcurrentHashMap` auto-evicts old entries',
          'Only `BucketState` leaks, not the keys',
          'Java GC automatically removes map entries after 60 seconds',
        ],
        correctIndex: 0,
        explanation: 'Strong references in `ConcurrentHashMap` are never GC-ed. Production rate limiters bound bucket state with idle TTL eviction.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-14-2',
        interviewerQuestion: 'How do you extend this library to support multi-tier limits (e.g., 10 req/sec AND 1000 req/hour) without partial token deduction if the second tier rejects?',
        whatTripsSde2: 'Checking tier 1 (deducting a token) and then failing tier 2 without refunding tier 1.',
        sde3ModelAnswer: 'Use a **Composite RateLimiter** with a two-phase check (`canAcquire` / `tryAcquire` or atomic multi-bucket state object per client) so both the per-second and per-hour buckets are updated in a single `AtomicReference<MultiTierState>` CAS swap — zero leaked tokens on rejection!',
        mutationTwist: 'How do you adapt this for LLM API rate limiting where token cost is only known AFTER generation finishes?',
      },
    ],
  },
  'lld-transactional-kv': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Preventing Lost Updates (OCC Read-Set Validation) & ThreadLocal Hygiene',
        instructorNarrative: [
          'A naive nested-transaction KV store blindly overwrites `committed` on `commit()` — allowing **Lost Updates** when two threads both read `balance=200` and commit `250` and `275`. Upgrading to **Optimistic Concurrency Control (OCC)** solves this cleanly: each key tracks a monotonic `version`, every `get()` inside a transaction records `readVersions.putIfAbsent(key, curVersion)`, and outermost `commit()` verifies all read versions still match under the write lock (throwing `ConcurrentModificationException` on conflict!).',
          'Second, in production worker thread pools (Tomcat/Netty), forgetting `txStack.remove()` when the outermost transaction finishes leaks the `ThreadLocal` entry forever! Always clean up `txStack.remove()` on outermost `commit()` and `rollback()`.',
        ],
        bulletPoints: [
          'Track per-key `versions` + per-transaction `readVersions` to detect concurrent lost updates at commit time (OCC).',
          'Always call `txStack.remove()` when the transaction stack becomes empty to prevent thread-pool memory leaks.',
          'Nested `commit()` merges BOTH `writes` and `readVersions` into the parent frame.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Isolation Level', l4: 'No concurrency or blind last-write-wins overwrite', l5: 'Read-your-own-writes + OCC read-set version check preventing lost updates', l6: 'Full MVCC Snapshot Isolation (versioned value chains per key + watermark GC) or Serializable SSI' },
      { dimension: 'Nested Transactions & Hygiene', l4: 'Single flat `Map` (cannot nest `BEGIN` inside `BEGIN`)', l5: '`Deque<TxFrame>` stack with `TOMBSTONE` sentinel + `txStack.remove()` cleanup', l6: 'Explicit `TransactionContext` object passed per call (supports async/CompletableFuture across threads!)' },
    ],
    extraQuiz: [
      {
        id: 'q-15-2',
        question: 'Why must a `ThreadLocal<Deque<TxFrame>>` call `txStack.remove()` when the outermost transaction commits or rolls back?',
        options: [
          'Worker threads in pools (Tomcat/ExecutorService) live forever; without `remove()`, stale transaction frames leak memory and can pollute subsequent requests',
          'Because Java throws `NullPointerException` on the next `begin()`',
          'Because `ThreadLocal` is not thread-safe without `remove()`',
          'To release the `ReentrantReadWriteLock`',
        ],
        correctIndex: 0,
        explanation: 'Pooled threads are reused indefinitely; failing to call `ThreadLocal.remove()` is one of the most common production memory-leak and cross-request data-leak bugs in Java.',
      },
      {
        id: 'q-15-3',
        question: 'Thread 1 and Thread 2 both `begin()`, read `balance=200` (v1), and try to commit `250` and `275`. What does OCC do?',
        options: [
          'The first committer advances `balance` to v2; the second committer sees `currentVer (2) != readVer (1)` and aborts with `ConcurrentModificationException`',
          'Both succeed and the final balance is 325',
          'Both deadlock waiting on locks',
          'The second committer silently overwrites the first',
        ],
        correctIndex: 0,
        explanation: 'OCC avoids holding write locks during transaction execution while still guaranteeing zero lost updates at commit time.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-15-2',
        interviewerQuestion: 'What happens to your `ThreadLocal`-based transaction design if the caller uses `CompletableFuture.supplyAsync()` inside a transaction?',
        whatTripsSde2: 'Not realizing `ThreadLocal` does NOT propagate to worker pool threads.',
        sde3ModelAnswer: 'The async task runs on a different thread and won\'t see the `ThreadLocal` stack! For async/reactive Java services, return an explicit `Transaction` handle (`Transaction tx = db.begin(); tx.get(k); tx.commit();`) instead of relying on implicit `ThreadLocal` state.',
        mutationTwist: 'How would you add durability (crash recovery) to this in-memory KV store using a Write-Ahead Log (WAL)?',
      },
    ],
  },
  'lld-ride-dispatch': {
    extraSteps: [
      {
        stepNumber: 2,
        title: 'Domain Modeling, Haversine Geo-Math & Compound Atomic Assignment',
        instructorNarrative: [
          'Start with Linguistic Decomposition: **Nouns** (`Driver`, `Rider`, `Ride`, `GeoPoint`), **Verbs** (`requestRide`, `findNearestAvailableDrivers`, `acceptRide`, `completeRide`, `cancelRide`), **Adjectives** (atomic 1-driver-per-ride, real-time location updates, zero double-dispatch).',
          'Two subtle SDE-3 details in our Java 17 lab (`RideDispatchDemo.java`): first, use primitive `AtomicBoolean` (never boxed `AtomicReference<Boolean>`, which allocates and invites reference-equality bugs). Second, use the **Haversine great-circle formula** (`distanceKmTo`) instead of Euclidean `sqrt(dx^2 + dy^2)` because 1 degree of longitude shrinks by `cos(lat)` away from the equator!',
        ],
        bulletPoints: [
          'Compound atomicity: lock the `Ride` (`synchronized tryAssign`) AND atomically flip `driver.available.compareAndSet(true, false)` so a driver cannot win two rides simultaneously.',
          'Use `AtomicBoolean` for driver availability and `volatile GeoPoint` for lock-free GPS location updates.',
          'Model the full lifecycle: `REQUESTED -> ASSIGNED -> COMPLETED | CANCELLED`, always releasing `driver.available.set(true)` on complete/cancel.',
        ],
      },
      {
        stepNumber: 3,
        title: 'Scaling Geo-Queries & Handling Concurrent Multi-Ride Driver Races',
        instructorNarrative: [
          'Scanning all registered drivers (`O(D)`) works for a single city demo, but at Bengaluru peak (100k active drivers) you partition drivers into **H3 Hexagonal Cells / QuadTree buckets** so `findNearestAvailableDrivers` only inspects the pickup cell + 6 neighboring ring-1 cells (`O(k)`).',
          'What if Driver 1 simultaneously accepts Ride A and Ride B? Because `driver.available.compareAndSet(true, false)` is atomic, at most ONE `tryAssign` succeeds; the losing ride stays `REQUESTED` and stays eligible for another driver!',
        ],
        bulletPoints: [
          'A driver racing on two rides simultaneously can win at most one via `AtomicBoolean.compareAndSet(true, false)`.',
          'Swap linear scan for H3 / GeoHash cell index via a pluggable `DriverIndex` strategy without touching `DispatchService`.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Concurrency Invariant', l4: 'Checks `if (driver.isAvailable)` then assigns without CAS/lock', l5: 'Synchronized `Ride.tryAssign` + `AtomicBoolean.compareAndSet(true, false)` on Driver', l6: 'Distributed Redis Lua / Postgres conditional `UPDATE ... WHERE status=REQUESTED` + offer lease TTL' },
      { dimension: 'Geo-Spatial Indexing', l4: 'Euclidean distance over all drivers in a `List`', l5: 'Haversine `distanceKmTo` + pluggable `MatchingStrategy` (nearest, highest-rated, ETA)', l6: 'H3 hexagonal ring expansion + road-network ETA cache + batched dispatch (Hungarian algorithm)' },
      { dimension: 'Ride Lifecycle', l4: 'Only models `acceptRide`; driver stuck busy forever', l5: 'Full state machine (`REQUESTED -> ASSIGNED -> COMPLETED / CANCELLED`) releasing driver atomically', l6: 'Driver-cancel reassignment loop + surge pricing multiplier + rider cancellation fee rules' },
    ],
    extraQuiz: [
      {
        id: 'q-16-2',
        question: 'Why does `Ride.tryAssign(Driver)` need BOTH `synchronized` on `Ride` AND `driver.available.compareAndSet(true, false)` on `Driver`?',
        options: [
          '`synchronized` on `Ride` prevents 2 drivers winning the SAME ride; `AtomicBoolean.CAS` on `Driver` prevents 1 driver winning 2 DIFFERENT rides simultaneously',
          'Because Java requires two synchronization primitives in every method',
          'To make Haversine distance calculation faster',
          'Because `ConcurrentHashMap` does not allow `Driver` values',
        ],
        correctIndex: 0,
        explanation: 'There are TWO independent invariants: at most 1 driver per ride, and at most 1 active ride per driver. Locking the ride + CAS on driver enforces both with zero deadlock risk!',
      },
      {
        id: 'q-16-3',
        question: 'Why is `AtomicBoolean` strictly preferred over `AtomicReference<Boolean>` in Java concurrency?',
        options: [
          'Avoids autoboxing/unboxing overhead and eliminates identity-comparison pitfalls with `Boolean` objects',
          'Because `AtomicReference` is not thread-safe',
          'Because `AtomicBoolean` works across multiple JVMs',
          'Because `Boolean` is mutable in Java',
        ],
        correctIndex: 0,
        explanation: '`AtomicBoolean` stores a primitive `int` (0/1) directly with zero boxing overhead.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-16-2',
        interviewerQuestion: 'In Bengaluru traffic, a driver 400m away across a highway divider takes 12 minutes to U-turn, while a driver 900m away takes 2 minutes. How do you evolve your LLD?',
        whatTripsSde2: 'Hardcoding Google Maps API calls inside `GeoPoint.distanceKmTo()`.',
        sde3ModelAnswer: 'Keep Haversine/H3 as a fast **Stage 1 Candidate Filter** (top 20 drivers within 3 km in <1ms), then inject a `DriverRankingStrategy` (Stage 2) that calls a cached `EtaService` (OSRM/Valhalla road graph) only for those 20 candidates — keeping domain models pure and latency low.',
        mutationTwist: 'How do you handle a driver whose phone loses 4G right after tapping Accept?',
      },
    ],
  },
  'lld-feature-flag': {
    extraSteps: [
      {
        stepNumber: 2,
        title: 'Specification / Composite Pattern for Boolean Rule ASTs',
        instructorNarrative: [
          'Feature flag rules are recursive trees: `AND(Country in {IN}, OR(Tier == PRO, Rollout(25%)))`. Hardcoding `if (country.equals("IN") && ...)` violates Open-Closed Principle every time Product adds a new targeting attribute (app version, cohort, device OS).',
          'Modeling every predicate as a `Rule` interface (`boolean evaluate(UserContext ctx)`) with leaf records (`CountryRule`, `TierRule`, `PercentageRolloutRule`) and composite records (`AndRule`, `OrRule`, `NotRule`) makes arbitrarily complex JSON/YAML flag configs evaluable in O(nodes) with zero reflection.',
        ],
        bulletPoints: [
          'Composite + Specification pattern turns any boolean targeting expression into an immutable, thread-safe AST.',
          'Deterministic bucketing uses `CRC32(flagKey + ":" + userId) % 100` — including `flagKey` prevents the same 25% of users from being hit by EVERY experiment simultaneously (hash salt independence!).',
        ],
      },
      {
        stepNumber: 3,
        title: 'Zero-Contention Lock-Free Hot Reload via `AtomicReference<Map<String, Rule>>`',
        instructorNarrative: [
          'Feature flag evaluation sits on the **hot path** of every API request (100k+ calls/sec per JVM). Even a `ReadWriteLock` causes CPU cache-line bouncing across 32 cores!',
          'Instead, treat the entire rule table as an **immutable snapshot** (`Map.copyOf(newFlags)`) held in an `AtomicReference`. Readers call `snapshot.get().get(flagKey)` with **zero locks**, and config reloaders swap the pointer atomically in one `snapshot.set(...)` — verified by our 32-reader + 1-writer concurrent stress test in `FeatureFlagEngineDemo.java`.',
        ],
        bulletPoints: [
          'Immutable snapshot + `AtomicReference` gives true lock-free O(1) reads with zero torn-read risk during hot reloads.',
          'Always verify lock-free designs with a multi-threaded reader+writer stress test.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Rule Extensibility', l4: 'Hardcoded `if/else` per flag name in service code', l5: 'Composite/Specification AST (`AndRule`, `OrRule`, `CountryRule`, `PercentageRolloutRule`)', l6: 'DAG of reusable user segments + typed attribute evaluators + schema validation before reload' },
      { dimension: 'Hot-Reload Concurrency', l4: 'Mutates `HashMap` in place (throws `ConcurrentModificationException`)', l5: 'Lock-free `AtomicReference<Map<String, Rule>>` immutable pointer swap', l6: 'Atomic swap + versioned audit trail + instant rollback + SSE/polling delta sync from Control Plane' },
      { dimension: 'Rollout Hashing', l4: '`Math.random() < 0.25` (user flickers ON/OFF on refresh!)', l5: 'Deterministic `CRC32(flagKey + ":" + userId) % 100`', l6: 'MurmurHash3 with per-experiment salt + monotonic ramp-up (users in 10% stay in 25%)' },
    ],
    extraQuiz: [
      {
        id: 'q-17-2',
        question: 'Why MUST `PercentageRolloutRule` hash `flagKey + ":" + userId` instead of hashing `userId` alone?',
        options: [
          'Hashing `userId` alone puts the exact same users into the first 10% of EVERY experiment, biasing A/B metrics and overloading those users with every beta feature',
          'Because `CRC32` requires a colon character',
          'Because `userId` strings are too short',
          'To make `AtomicReference` faster',
        ],
        correctIndex: 0,
        explanation: 'Salting the hash with `flagKey` guarantees independent uniform bucketing across different feature flags while keeping each individual flag 100% deterministic for a given user.',
      },
      {
        id: 'q-17-3',
        question: 'Why is `AtomicReference<Map<String, Rule>>` with `Map.copyOf()` superior to `ConcurrentHashMap` for config hot-reloads?',
        options: [
          'It swaps an entire multi-flag config atomically so no reader ever observes a half-updated config, and reads require zero locking',
          'Because `ConcurrentHashMap` cannot store `Rule` objects',
          'Because `Map.copyOf()` compresses memory by 10x',
          'Because `AtomicReference` persists data to disk',
        ],
        correctIndex: 0,
        explanation: 'Updating 50 flags one-by-one in a `ConcurrentHashMap` exposes torn/inconsistent intermediate states; an immutable snapshot swap is all-or-nothing and wait-free for readers.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-17-2',
        interviewerQuestion: 'What happens if the central Feature Flag Control Plane goes down for 2 hours during a Flipkart Big Billion Day sale?',
        whatTripsSde2: 'Saying "every request calls the Flag Service over HTTP with a 500ms timeout."',
        sde3ModelAnswer: 'The SDK evaluates 100% **in-process** from the local `AtomicReference` snapshot (0ms network I/O). On startup, it loads a bundled local fallback snapshot (LKG — Last Known Good on disk/S3) and asynchronously polls/streams updates in the background, failing safe to LKG if the control plane is unreachable.',
        mutationTwist: 'How do you support a "kill switch" flag that must propagate globally to 5,000 pods within 2 seconds?',
      },
    ],
  },
  'lld-task-scheduler': {
    extraSteps: [
      {
        stepNumber: 2,
        title: 'Full-Graph Cycle Detection (Kahn\'s Algorithm) & Reusability',
        instructorNarrative: [
          'Watch out for a classic interview trap: checking only `if (roots.isEmpty())` to detect cycles! If your DAG has a valid root `A` AND a disconnected cycle `B <-> C`, `roots` contains `A` (non-empty!), so the naive check passes and `executeAll()` hangs until timeout!',
          'Always run a full **Kahn\'s Topological Sort** (`validateAcyclic()`) before submitting a single worker task: if `visited != tasks.size()`, throw `IllegalStateException` in O(V + E) immediately. Also, never mutate `baseInDegree` in-place — clone it into a fresh `runInDegree` map per `executeAll()` invocation so the DAG is cleanly reusable.',
        ],
        bulletPoints: [
          'Full Kahn\'s BFS catches both global cycles AND disconnected sub-graph cycles (`A` + `B <-> C`) in O(V + E).',
          'Keep `baseInDegree` immutable during execution; allocate fresh `AtomicInteger` counters per run for reusability.',
        ],
      },
      {
        stepNumber: 3,
        title: 'Fail-Fast Error Propagation Without Hanging on `CountDownLatch`',
        instructorNarrative: [
          'Another production bug: if you wait on `CountDownLatch(total)` and `STEP1` throws a `RuntimeException`, downstream `STEP2` is never submitted, so the latch never reaches 0 and `executeAll()` hangs for the entire 10-second timeout!',
          'Replace `CountDownLatch` with a `CompletableFuture<Void> completion`: when `remaining.decrementAndGet() == 0`, call `completion.complete(null)`; if ANY task throws, call `completion.completeExceptionally(t)` immediately and short-circuit pending submissions. Now failures propagate in <1ms!',
        ],
        bulletPoints: [
          '`CompletableFuture.completeExceptionally(t)` gives instant fail-fast propagation and avoids 10s latch hangs.',
          'Check `if (completion.isDone()) return;` before running queued tasks to avoid wasted work after an upstream failure.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Cycle Detection', l4: 'No cycle check or only checks `roots.isEmpty()` (misses disconnected cycles!)', l5: 'Full Kahn\'s topological sort (`visited == tasks.size()`) in O(V + E) before execution', l6: 'Incremental cycle check on `addDependency()` + reports the exact cyclic path for debugging' },
      { dimension: 'Failure Handling', l4: '`CountDownLatch` hangs until timeout when a task throws', l5: '`CompletableFuture` fail-fast via `completeExceptionally(t)` + reusable `runInDegree`', l6: 'Per-task retry policy (exponential backoff + jitter), timeout cancellation, and partial-DAG resume' },
      { dimension: 'Concurrency & Scheduling', l4: 'Runs tasks sequentially in topological order on 1 thread', l5: 'Event-driven parallel dispatch: decrement downstream `AtomicInteger` in-degree and submit when 0', l6: 'Bounded work-stealing pool + priority queues + per-task concurrency semaphore / bulkhead' },
    ],
    extraQuiz: [
      {
        id: 'q-18-2',
        question: 'A DAG has 3 tasks: `A` (no dependencies), `B -> C`, and `C -> B`. Why does `if (roots.isEmpty()) throw` FAIL to catch this cycle?',
        options: [
          'Because `A` has in-degree 0, so `roots` is `[A]` (non-empty); only full Kahn\'s topological sort (`visited != total`) catches disconnected cycles',
          'Because `B` and `C` are not valid task names',
          'Because `HashMap` removes cyclic keys automatically',
          'Because `ExecutorService` breaks cycles automatically',
        ],
        correctIndex: 0,
        explanation: 'A valid root elsewhere in the graph masks disconnected cycles unless you verify that Kahn\'s BFS visits every single vertex (`visited == tasks.size()`).',
      },
      {
        id: 'q-18-3',
        question: 'Why is `CompletableFuture<Void>` strictly better than `CountDownLatch` for awaiting parallel DAG completion?',
        options: [
          'If any task throws an exception, `completion.completeExceptionally(t)` wakes the caller immediately (fail-fast) instead of hanging until timeout',
          'Because `CountDownLatch` only supports 1 thread',
          'Because `CompletableFuture` runs without a thread pool',
          'Because `CountDownLatch` cannot count down from > 10',
        ],
        correctIndex: 0,
        explanation: 'When an upstream task fails, downstream tasks never run, so a `CountDownLatch(total)` would hang forever until timeout.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-18-2',
        interviewerQuestion: 'What if `FETCH_USER` returns a `User` object that `BUILD_INVOICE` needs as input — how do you pass typed data between DAG nodes?',
        whatTripsSde2: 'Using a global untyped `Map<String, Object>` with unsafe casts everywhere.',
        sde3ModelAnswer: 'Introduce a `ExecutionContext` (thread-safe `ConcurrentHashMap<TaskKey<T>, T>` with typed keys) OR model each node as a `CompletableFuture<T>` wired via `CompletableFuture.allOf(upstreams).thenApplyAsync(...)`, giving compile-time type safety and automatic exception propagation.',
        mutationTwist: 'How do you extend this DAG scheduler to support recurring cron schedules and delayed retries?',
      },
    ],
  },
  'lld-order-matching': {
    extraSteps: [
      {
        stepNumber: 2,
        title: 'Price-Time Priority Data Structures: `TreeMap` + Intrusive O(1) DLL',
        instructorNarrative: [
          'An exchange Limit Order Book (NSE/Zerodha/Coinbase) has two strict invariants: **Price Priority** (highest bid / lowest ask matches first) and **Time Priority** (FIFO within the same price level).',
          'An SDE-2 uses `TreeMap<Long, ArrayDeque<Order>>`, which makes `cancelOrder(orderId)` **O(N)** because `ArrayDeque.remove(o)` linearly scans the queue! In real exchanges, >90% of messages are cancellations. By giving `Order` intrusive `prev`/`next` pointers inside `PriceLevelQueue` + an `activeOrders` HashMap, `cancelOrder()` unlinks the node in **true O(1)**!',
        ],
        bulletPoints: [
          'Bids use `TreeMap(Comparator.reverseOrder())`; Asks use ascending `TreeMap()` -> O(log P) best price.',
          'Intrusive doubly-linked list (`Order.prev`/`next`) + `HashMap<orderId, Order>` makes `cancelOrder` O(1) unlink!',
          'Always execute trades at the **resting (maker) order\'s price** (`bestPrice`), never the aggressive incoming limit price.',
        ],
      },
      {
        stepNumber: 3,
        title: 'LMAX Disruptor Pattern: Why Exchanges Use Single-Threaded Matching',
        instructorNarrative: [
          'Why does `LimitOrderBook` serialize matching rather than using fine-grained locks per price level? Because cross-price sweeps touch multiple levels atomically, and lock contention destroys microsecond p99 latency!',
          'In production (LMAX / NASDAQ), each stock symbol (e.g., `RELIANCE`, `INFY`) is pinned to **one dedicated single-threaded matching loop** fed by a lock-free ring buffer (Disruptor) + append-only binary WAL. Zero locks, 100% L1 CPU cache residency, deterministic replay, and >1M orders/sec per symbol!',
        ],
        bulletPoints: [
          'Shard horizontally by `symbol` (each symbol = 1 independent single-threaded matching engine).',
          'Persist raw incoming order events to an append-only journal for deterministic crash replay.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Cancel Complexity', l4: '`ArrayDeque.remove(o)` or `PriorityQueue.remove(o)` — O(N) linear scan!', l5: 'Intrusive Doubly-Linked List (`PriceLevelQueue`) + `HashMap` -> O(1) unlink', l6: 'Pre-allocated off-heap primitive arrays / object pools (zero GC pauses in matching loop)' },
      { dimension: 'Concurrency Model', l4: 'Unprotected `TreeMap` (corrupts under multi-thread access)', l5: 'Serialized per-book matching (`synchronized` or single-threaded actor queue per symbol)', l6: 'LMAX Disruptor lock-free ring buffer + core-pinned thread per symbol + replicated Raft journal' },
      { dimension: 'Order Types', l4: 'Only basic Limit orders', l5: 'Pluggable `OrderType` (LIMIT, MARKET, IOC, FOK) without duplicating matching loop', l6: 'Stop-Loss triggers, Iceberg hidden liquidity, self-trade prevention (STP) per account' },
    ],
    extraQuiz: [
      {
        id: 'q-19-2',
        question: 'Why does using `ArrayDeque<Order>` for each price level fail the SDE-3 bar in a stock exchange Limit Order Book?',
        options: [
          'Because `cancelOrder(orderId)` calls `ArrayDeque.remove(order)`, which is O(N) linear scan — unacceptable when 90% of exchange traffic is cancellations; an intrusive DLL makes cancel O(1)',
          'Because `ArrayDeque` does not preserve FIFO order',
          'Because `ArrayDeque` cannot hold `Order` objects',
          'Because `ArrayDeque` is sorted alphabetically',
        ],
        correctIndex: 0,
        explanation: 'High-frequency market makers cancel and replace orders thousands of times per second. O(1) cancel via intrusive DLL + HashMap is a classic L5/L6 LLD differentiator.',
      },
      {
        id: 'q-19-3',
        question: 'A resting SELL order is at Rs 100.00. An incoming BUY limit order arrives at Rs 100.50. At what price does the trade execute?',
        options: [
          'Rs 100.00 (the resting maker\'s price — price improvement for the aggressive buyer)',
          'Rs 100.50 (the incoming buyer\'s price)',
          'Rs 100.25 (the midpoint)',
          'No trade occurs because prices are not identical',
        ],
        correctIndex: 0,
        explanation: 'Standard exchange rules always execute at the resting (maker) order\'s price.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-19-2',
        interviewerQuestion: 'How do you add Fill-Or-Kill (FOK) orders where an order for 100 shares must fill ALL 100 immediately or fill 0 without leaving partial fills on the book?',
        whatTripsSde2: 'Matching partially and then trying to "undo" trades that already happened.',
        sde3ModelAnswer: 'Maintain a `long totalQty` counter on each `PriceLevelQueue`. Before executing an FOK order, do a read-only O(k) sweep across crossing price levels summing `totalQty`; if `available < incoming.qty`, reject immediately with zero mutations to the book!',
        mutationTwist: 'How do you prevent a single user from accidentally matching against their own resting order (Self-Trade Prevention)?',
      },
    ],
  },
  'lld-payment-state-machine': {
    extraSteps: [
      {
        stepNumber: 2,
        title: 'Strict Finite State Machine & Stripe-Grade Idempotency (422 Mismatch Check)',
        instructorNarrative: [
          'In Razorpay / PhonePe / Stripe interviews, two bugs immediately down-level a candidate. First: allowing illegal state transitions when webhooks arrive out of order (e.g., `REFUNDED -> CAPTURED`). Enforcing an explicit `LEGAL_TRANSITIONS` table guarantees impossible jumps throw `IllegalStateException`.',
          'Second: naive idempotency caches only `idempotencyKey -> Future<Receipt>`. What if a buggy client reuses `idem-order-999` with `amountPaise = 999_00` instead of `499_00`? Stripe/Razorpay store the **request fingerprint (`amountPaise` / payload hash)** alongside the key and fail fast with HTTP **422 Unprocessable Entity** (`IllegalArgumentException`)!',
        ],
        bulletPoints: [
          'Single-flight `ConcurrentHashMap.putIfAbsent` + `CompletableFuture` coalesces 25 concurrent retries into exactly 1 bank call.',
          'Always verify `existing.amountPaise() == amountPaise` on duplicate `idempotencyKey` (Stripe 422 invariant).',
        ],
      },
      {
        stepNumber: 3,
        title: 'Never Evict an Idempotency Key After an External Side-Effect Started',
        instructorNarrative: [
          'Look at the `catch (RuntimeException ex)` block in `PaymentOrchestrator`: if an exception happens **before** `bankCalled = true` (e.g., input validation), it is safe to evict the key so the caller can retry. If an exception happens **after** `bankChargeCalls` was invoked (e.g., network timeout reading the bank response!), evicting the key allows the next retry to **double-charge the customer!**',
          'Instead, keep the key locked in `FAILED` / `UNKNOWN` state and hand it to an async **Reconciliation Poller** that queries the bank by `paymentId` to discover whether the charge actually succeeded or failed.',
        ],
        bulletPoints: [
          'Evicting an idempotency key after an external bank call has started is a P0 double-charge vulnerability.',
          'On capture failure after successful authorization, execute Saga compensation (`AUTHORIZED -> REFUNDED`) to release the bank hold.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Idempotency & Payload Safety', l4: 'Checks `if (!map.containsKey(k))` (race condition!)', l5: '`putIfAbsent` + `CompletableFuture` single-flight + 422 `amountPaise` mismatch check', l6: 'DB-backed idempotency table with request-hash, TTL, and `bankCalled` guard preventing post-call eviction' },
      { dimension: 'State Machine Integrity', l4: 'Mutable `status` string updated anywhere', l5: 'Explicit `LEGAL_TRANSITIONS` table rejecting illegal transitions', l6: 'Optimistic-locked DB state transitions (`WHERE state = :expected`) + immutable audit ledger' },
      { dimension: 'Failure & Compensation', l4: 'Leaves authorized funds locked on capture failure', l5: 'Automatic Saga compensation (`AUTHORIZED -> REFUNDED`) on capture failure', l6: 'Async bank reconciliation worker for `UNKNOWN` timeouts + dead-letter alerting' },
    ],
    extraQuiz: [
      {
        id: 'q-20-2',
        question: 'A client sends `idempotencyKey = "k1", amount = 500`, then retries with `idempotencyKey = "k1", amount = 900`. What MUST a Stripe/Razorpay-grade orchestrator do?',
        options: [
          'Reject immediately with an error (HTTP 422 / `IllegalArgumentException`) because reusing an idempotency key with a different payload indicates a client bug',
          'Silently return the 500 receipt',
          'Charge the extra 400 difference',
          'Overwrite the 500 receipt with 900',
        ],
        correctIndex: 0,
        explanation: 'Returning a 500 receipt for a 900 request silently lies to the caller; rejecting payload mismatches with 422 is a mandatory Stripe/Razorpay idempotency rule.',
      },
      {
        id: 'q-20-3',
        question: 'Why must you NEVER remove `idempotencyKey` from `idempotencyStore` if an exception occurs AFTER calling the external bank API?',
        options: [
          'Because the bank may have processed the charge before the timeout — removing the key allows the next retry to charge the customer a second time',
          'Because `ConcurrentHashMap.remove()` is not thread-safe',
          'Because Java garbage collects the receipt',
          'Because it slows down `CompletableFuture.join()`',
        ],
        correctIndex: 0,
        explanation: 'Once an external side-effect is in flight, its outcome is ambiguous until reconciled. Keeping the key prevents duplicate charges.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-20-2',
        interviewerQuestion: 'What if the JVM crashes 50ms AFTER the bank confirms AUTHORIZED, before our process writes the receipt to the database?',
        whatTripsSde2: 'Saying "we have `ConcurrentHashMap` in memory so it is fine."',
        sde3ModelAnswer: 'Persist the `INITIATED` row with the `idempotencyKey` and our generated `paymentId` to Postgres **BEFORE** calling the bank (passing our `paymentId` as the bank\'s external reference ID!). After a crash, the async reconciliation job finds `INITIATED` rows older than 60s, queries the bank by `paymentId`, and reconciles them to `CAPTURED` or `FAILED`.',
        mutationTwist: 'How do you handle a partial refund (refund Rs 200 of a Rs 500 captured payment) in this state machine?',
      },
    ],
  },
  'lld-mini-kafka-cb': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Lock-Free Circuit Breaker Atomicity & Preventing `HALF_OPEN` Deadlocks',
        instructorNarrative: [
          'Look closely at how a naive `CircuitBreaker` breaks under concurrency: storing `state`, `consecutiveFailures`, and `openedAtMs` in three separate fields allows Thread A to read `state=OPEN` with a stale `openedAtMs`, OR two threads to corrupt `consecutiveFailures` simultaneously.',
          'Wrapping all three fields into an immutable Java 17 `record Snapshot(State state, int consecutiveFailures, long stateChangedAtMs)` inside a single `AtomicReference<Snapshot>` makes every transition 100% atomic! Even better: adding `halfOpenProbeTimeoutMs` ensures that if the single `HALF_OPEN` probe thread crashes or hangs without calling `recordSuccess`/`recordFailure`, the breaker recovers after the probe timeout instead of deadlocking in `HALF_OPEN` forever!',
        ],
        bulletPoints: [
          'Pack correlated state fields into an immutable `record Snapshot` inside one `AtomicReference` for atomic CAS transitions.',
          'Always enforce a `halfOpenProbeTimeoutMs` so a crashed/hung probe thread cannot permanently wedge the circuit breaker.',
          'Verify single-probe admission with a 32-thread `CountDownLatch` CAS race test.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Circuit Breaker Atomicity', l4: 'Separate `volatile` fields mutated non-atomically', l5: 'Single `AtomicReference<Snapshot>` CAS guaranteeing 1 `HALF_OPEN` probe', l6: 'Sliding time/count ring-buffer failure-rate window (Resilience4j) + `halfOpenProbeTimeoutMs` anti-deadlock guard' },
      { dimension: 'Broker Partitioning & Offsets', l4: 'Single global queue (no ordering or consumer groups)', l5: 'Hash-routed `PartitionLog`s + per-`(groupId, topic, partition)` `AtomicLong` offsets', l6: 'Blocking long-poll (`Condition`), consumer group rebalance protocol, and Dead-Letter Queue (DLQ)' },
    ],
    extraQuiz: [
      {
        id: 'q-21-2',
        question: 'In a `CircuitBreaker`, what happens if the single thread allowed into `HALF_OPEN` dies with an uncaught `Error` before calling `recordSuccess()` or `recordFailure()`?',
        options: [
          'Without a `halfOpenProbeTimeoutMs`, the breaker stays wedged in `HALF_OPEN` rejecting all future traffic forever; with a probe timeout, a fresh probe is admitted via CAS',
          'The breaker automatically closes after 1 millisecond',
          'All other threads enter `HALF_OPEN` immediately',
          'The JVM resets the `AtomicReference`',
        ],
        correctIndex: 0,
        explanation: 'A `HALF_OPEN` probe timeout is a critical production reliability invariant — never assume a caller will always invoke your callback.',
      },
      {
        id: 'q-21-3',
        question: 'Why does `MiniKafkaBroker.publish()` use `Math.floorMod(key.hashCode(), parts.size())` instead of `key.hashCode() % parts.size()`?',
        options: [
          'Because `hashCode()` can be negative (even `Integer.MIN_VALUE`), making `%` return a negative index and throw `IndexOutOfBoundsException`',
          'Because `Math.floorMod` is cryptographically secure',
          'Because `%` is deprecated in Java 17',
          'Because `floorMod` makes all keys go to partition 0',
        ],
        correctIndex: 0,
        explanation: 'Negative `hashCode() % N` produces negative array indices in Java (`Math.abs(Integer.MIN_VALUE)` is ALSO negative!). `Math.floorMod` is always in `[0, N-1]`.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-21-2',
        interviewerQuestion: 'In a real service calling Razorpay, should your Circuit Breaker trip on HTTP 400 Bad Request errors?',
        whatTripsSde2: 'Counting every non-2xx HTTP status as a circuit breaker failure.',
        sde3ModelAnswer: 'NEVER! HTTP 4xx (400/401/404/422) are **client validation errors**, not downstream outages. Tripping the circuit on 400s lets one buggy client take down payments for every healthy user! Only count **5xx, connection timeouts, and network exceptions** toward the failure threshold.',
        mutationTwist: 'How do you combine a Circuit Breaker with a Bulkhead (bounded Semaphore) so one slow dependency cannot exhaust all Tomcat threads?',
      },
    ],
  },
};

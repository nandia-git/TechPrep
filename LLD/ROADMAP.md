# SDE-3 Low-Level Design (LLD) & Machine Coding Master Roadmap
### From Object-Oriented Foundations (0) to SDE-3 Concurrency & Enterprise Architecture (1)

---

## 1. Roadmap Philosophy: True "0 to 1" Progression

Writing production-grade Low-Level Design for SDE-3 is not about drawing a class diagram on a napkin. It requires:
1. Understanding object-oriented encapsulation and memory references from ground zero.
2. Knowing why deep inheritance hierarchies break down and how SOLID principles prevent enterprise code rot.
3. Conquering multi-threading and the Java Memory Model (JMM) at the hardware level (cache coherence, atomic instructions, lock contention).
4. Progressing from simple stateful games to multi-threaded, high-throughput financial and distributed infrastructure systems.

This curriculum follows a strict **6-Step Hierarchy**:

```text
[Step 0: Object-Oriented Fundamentals & Pitfalls]
                       ↓
[Step 1: Clean Code & SOLID Principles (With Code Refactoring)]
                       ↓
[Step 2: Complete Design Patterns Taxonomy (Creational, Structural, Behavioral)]
                       ↓
[Step 3: Java Concurrency & Multi-Threading Mastery (From 0 to Hardware Atomics)]
                       ↓
[Step 4: Domain-Driven Design (DDD) & Clean Architecture]
                       ↓
[Step 5: 15 Progressive Machine Coding Challenges (Tiers 1 to 3)]
```

---

## 2. Verified Authoritative Sources (100% Working Links)

All links below are verified official sources, courses, and documentation:

| Resource | Instructor / Source | Focus | Verified Link |
| :--- | :--- | :--- | :--- |
| **Concept && Coding** | Shrayansh Jain *(Ex-Media.net/PayPal)* | Comprehensive Java LLD playlist: SOLID, design patterns, and machine coding problems | [LLD YouTube Playlist](https://www.youtube.com/playlist?list=PL6W8uoQQ2c611H_IeIcNGnUATVcd2FOav) |
| **Refactoring.Guru** | Alexander Shvets | Complete visual guide to Design Patterns, UML diagrams, refactoring code, and trade-offs | [Refactoring.Guru Design Patterns](https://refactoring.guru/design-patterns) |
| **Defog Tech** | Senior Concurrency Engineer | Deep Java Concurrency: JMM, Volatile, CAS, StampedLock, AQS, Thread Pools | [YouTube Channel](https://www.youtube.com/@DefogTech) |
| **Java Concurrency in Practice** | Brian Goetz *(Java Language Architect)* | The definitive gold-standard text for thread safety and concurrent programming | Mandatory reading for SDE-3 (Chapters 1–8, 11–15) |
| **Clean Architecture** | Robert C. Martin *(Uncle Bob)* | Domain-driven boundaries, dependency inversion, and enterprise decoupling | Foundational reading for SDE-3 system modeling |
| **LMAX Disruptor Technical Guide** | LMAX Exchange | Ultra-low latency, lock-free inter-thread messaging via ring buffers | [Disruptor Guide](https://lmax-exchange.github.io/disruptor/) |

---

## 3. The Comprehensive "0 to 1" SDE-3 Curriculum

---

### Step 0: Object-Oriented Fundamentals & Pitfalls
*Goal: Understand how objects behave in memory and avoid fundamental modeling traps.*

- [ ] **0.1 Encapsulation & Defending Data Invariants**
  - **Concepts:** Data hiding, access modifiers, defending against mutability leakage (defensive copying of `Date`, collections, mutable objects). Why getter/setter obsession creates an anemic domain model.
- [ ] **0.2 Abstraction & Interface-Driven Contracts**
  - **Concepts:** Program to an interface, not an implementation. Abstract classes (code sharing, partial implementation) vs Interfaces (contract definition, multiple inheritance of type, default methods).
- [ ] **0.3 Polymorphism & The Virtual Method Table**
  - **Concepts:** Compile-time (Method Overloading) vs Runtime (Method Overriding) polymorphism. How the JVM executes dynamic method dispatch via the Virtual Method Table (vtable).
- [ ] **0.4 Composition Over Inheritance (The Fragile Base Class Problem)**
  - **Concepts:** Why deep inheritance hierarchies fail: tight coupling, fragile base classes, subclass explosion. Favoring composition and delegation to achieve runtime flexibility.
  - **Resources:** [Refactoring.Guru: Inheritance vs Composition](https://refactoring.guru/design-patterns)

---

### Step 1: Clean Code & SOLID Principles (With Code Refactoring)
*Goal: Master the 5 SOLID principles through practical code violations and refactorings.*

- [ ] **1.1 Single Responsibility Principle (SRP)**
  - **Violation:** A `UserService` class that validates user data, executes SQL queries, formats JSON responses, and sends confirmation emails.
  - **Refactoring:** Decoupling into `UserValidator`, `UserRepository`, `EmailNotificationService`, and `UserController`. High cohesion and single reason to change.
  - **Resources:** [Concept && Coding: SOLID Principles](https://www.youtube.com/playlist?list=PL6W8uoQQ2c611H_IeIcNGnUATVcd2FOav)
- [ ] **1.2 Open/Closed Principle (OCP)**
  - **Violation:** A `DiscountCalculator` containing a 20-case `switch` statement checking `userType` that must be edited every time marketing creates a new discount tier.
  - **Refactoring:** Extracting a `DiscountStrategy` interface with distinct implementations (`VipDiscount`, `FestivalDiscount`), making the calculator open for extension, closed for modification.
- [ ] **1.3 Liskov Substitution Principle (LSP)**
  - **Violation:** The classic `Square extends Rectangle` trap where `setHeight()` breaks the mathematical invariant of a square. Subclasses throwing `UnsupportedOperationException`.
  - **Refactoring:** Behavioral subtyping: Subtypes must preserve the invariants, preconditions, and postconditions of the parent contract.
- [ ] **1.4 Interface Segregation Principle (ISP)**
  - **Violation:** A monolithic `Worker` interface with `code()`, `test()`, `deploy()`, `manage()`, forcing developer classes to implement empty `manage()` methods.
  - **Refactoring:** Splitting into client-specific role interfaces (`Coder`, `Tester`, `Deployer`).
- [ ] **1.5 Dependency Inversion Principle (DIP)**
  - **Violation:** A high-level `PaymentService` instantiating a concrete `MySqlDatabaseConnection` directly with `new`.
  - **Refactoring:** High-level and low-level modules depend on abstractions (`PaymentRepository` interface). Pure Java Dependency Injection via constructor injection.
- [ ] **1.6 Fundamental Design Heuristics**
  - **Concepts:** DRY (Don't Repeat Yourself), KISS (Keep It Simple, Stupid), YAGNI (You Aren't Gonna Need It).
  - **The Law of Demeter (Principle of Least Knowledge):** Avoiding train-wreck method chains (`order.getCustomer().getAddress().getCity()`).

---

### Step 2: Complete Design Patterns Taxonomy (GoF + Enterprise Patterns)
*Goal: Master when, why, and how to use each design pattern with production Java code.*

- [ ] **2.1 Creational Patterns (Object Instantiation)**
  - **Singleton Pattern:** Thread-safe Double-Checked Locking (DCL) with `volatile`, Bill Pugh Static Inner Holder, Enum Singleton (bulletproof against reflection and serialization attacks).
  - **Factory Method:** Deferring instantiation to subclasses; decoupling client code from concrete constructors.
  - **Abstract Factory:** Creating families of related or dependent objects without specifying their concrete classes.
  - **Builder Pattern:** Fluent interface, step-by-step construction of complex, immutable domain objects with mandatory vs optional parameters.
  - **Prototype Pattern:** Cloning existing objects when direct instantiation is expensive (shallow vs deep copy mechanics).
  - **Resources:** [Refactoring.Guru: Creational Patterns](https://refactoring.guru/design-patterns/creational-patterns)
- [ ] **2.2 Structural Patterns (Class & Object Composition)**
  - **Adapter Pattern:** Converting the interface of a class into another interface clients expect (legacy wrappers, third-party library bridges).
  - **Decorator Pattern:** Attaching new responsibilities to objects dynamically without subclass explosion (Java `InputStream` / `BufferedReader` architecture).
  - **Facade Pattern:** Providing a unified, simplified high-level interface to a complex subsystem.
  - **Composite Pattern:** Composing objects into tree structures to represent part-whole hierarchies; treating individual objects and compositions uniformly.
  - **Proxy Pattern:** Controlling access to an object: Virtual Proxy (lazy loading), Protection Proxy (access control), Logging/Auditing Proxy.
  - **Flyweight Pattern:** Sharing fine-grained state to support massive numbers of objects without memory exhaustion (intrinsic vs extrinsic state).
  - **Resources:** [Refactoring.Guru: Structural Patterns](https://refactoring.guru/design-patterns/structural-patterns)
- [ ] **2.3 Behavioral Patterns (Object Interaction & Responsibility)**
  - **Strategy Pattern:** Defining a family of algorithms, encapsulating each one, and making them interchangeable at runtime.
  - **Observer Pattern:** One-to-many dependency where state change notifies and updates all dependents automatically (thread-safe listener registries).
  - **State Pattern:** Allowing an object to alter its behavior when its internal state changes (clean finite state machines).
  - **Chain of Responsibility:** Passing requests along a chain of handlers (middleware pipelines, authorization/validation interceptors).
  - **Command Pattern:** Encapsulating a request as an object, enabling parameterization with queues, undo/redo, and transactional execution.
  - **Iterator Pattern:** Sequential access to collection elements without exposing internal representations.
  - **Template Method:** Defining the skeleton of an algorithm in a base class, letting subclasses override specific steps.
  - **Mediator Pattern:** Reducing chaotic dependencies between objects by forcing communication through a mediator component.
  - **Resources:** [Refactoring.Guru: Behavioral Patterns](https://refactoring.guru/design-patterns/behavioral-patterns)

---

### Step 3: Java Concurrency & Multi-Threading Mastery (From 0 to SDE-3 Hardware Level)
*Goal: Write thread-safe, non-blocking, low-contention code capable of handling massive concurrency.*

- [ ] **3.1 Threading Foundations & Lifecycle**
  - **Concepts:** Processes vs Threads, user space vs kernel space threads. `Thread`, `Runnable`, `Callable<V>`, `Future<V>`.
  - **Thread Lifecycle States:** `NEW`, `RUNNABLE`, `BLOCKED`, `WAITING`, `TIMED_WAITING`, `TERMINATED`. Daemon threads, thread interruption mechanics (`Thread.interrupt()`).
- [ ] **3.2 Intrinsic Synchronization & Monitor Locks**
  - **Concepts:** Race conditions, critical sections. The `synchronized` keyword (method-level vs block-level).
  - **JVM Monitor Internals:** Object header (Mark Word), entry set, wait set. `wait()`, `notify()`, `notifyAll()` and the lost wake-up problem.
- [ ] **3.3 The Java Memory Model (JMM) & Hardware Coherence**
  - **Concepts:** CPU caches (L1, L2, L3), cache lines, cache coherence protocols (MESI), store buffers, out-of-order execution.
  - **The JMM Specification:** Visibility vs Atomicity. The `volatile` keyword: memory barriers (LoadLoad, LoadStore, StoreStore, StoreLoad) preventing instruction reordering.
  - **The Happens-Before Relationship:** Program order rule, monitor lock rule, volatile variable rule, thread start/join rules.
  - **Resources:** [Defog Tech: Java Memory Model & Volatile](https://www.youtube.com/@DefogTech) + [JCP Chapters 1–3, 16]
- [ ] **3.4 Explicit Locks & Low-Contention Synchronization**
  - **`ReentrantLock`:** Fair vs unfair locking, timed lock acquisition (`tryLock`), interruptible locks.
  - **`Condition` Variables:** Fine-grained signaling (e.g., separate `notFull` and `notEmpty` conditions for bounded buffers).
  - **`ReentrantReadWriteLock`:** Simultaneous reads, exclusive writes; write starvation trade-offs.
  - **`StampedLock` (Java 8+):** Optimistic reading without acquiring a lock; validating stamp before committing read results to eliminate read lock contention.
  - **Resources:** [Defog Tech: StampedLock & ReentrantLock](https://www.youtube.com/@DefogTech)
- [ ] **3.5 Lock-Free Programming & Hardware Atomics**
  - **Concepts:** Optimistic concurrency: Compare-And-Swap (CAS) CPU instructions (`cmpxchg`).
  - **Atomic Classes:** `AtomicInteger`, `AtomicBoolean`, `AtomicReference`.
  - **The ABA Problem & Resolution:** `AtomicStampedReference` (pairing references with integer version stamps).
  - **High-Contention Write Scaling:** `LongAdder` and `LongAccumulator` (internal cell striping across CPU cores to eliminate CAS spinning under high write load).
  - **Resources:** [Defog Tech: Lock-Free CAS & Atomics](https://www.youtube.com/@DefogTech)
- [ ] **3.6 Concurrent Collections Under the Hood**
  - **`ConcurrentHashMap` Internals:** Java 8 bucket-level CAS on empty slots + `synchronized` on bucket head; TreeBins for hash collisions; progressive resizing without global stop-the-world locks.
  - **`CopyOnWriteArrayList`:** Lock-free reads, copy-on-write modifications (ideal for listener registries).
  - **`BlockingQueue` Implementations:** `ArrayBlockingQueue` (single lock vs dual lock), `LinkedBlockingQueue`, `SynchronousQueue` (zero capacity, direct handoff).
- [ ] **3.7 Thread Pools & Asynchronous Pipelines**
  - **`ThreadPoolExecutor` Internals:** Core pool size, max pool size, keep-alive time, work queue choices.
  - **Rejection Policies:** `AbortPolicy`, `CallerRunsPolicy` (backpressure to caller), `DiscardPolicy`, `DiscardOldestPolicy`.
  - **Sizing Thread Pools:**
    - CPU-bound tasks: `N_threads = N_cpus + 1`.
    - I/O-bound tasks: `N_threads = N_cpus * (1 + Wait_Time / Compute_Time)`.
  - **Asynchronous Composition:** `CompletableFuture` (chaining asynchronous computations, `thenApply`, `thenCompose`, `allOf`, exception handling).
  - **Resources:** [Defog Tech: ThreadPoolExecutor Internals](https://www.youtube.com/@DefogTech)

---

### Step 4: Domain-Driven Design (DDD) & Clean Architecture
*Goal: Model complex enterprise systems with clear architectural boundaries.*

- [ ] **4.1 Clean / Hexagonal Architecture (Ports & Adapters)**
  - **Layers:** Domain Entities -> Application Use Cases -> Interface Adapters -> Frameworks & Drivers.
  - **Dependency Rule:** Source code dependencies point inward; domain logic has zero dependencies on external frameworks, databases, or UI.
- [ ] **4.2 Tactical Domain-Driven Design Building Blocks**
  - **Entities:** Objects with a unique identity that persists across state changes (e.g., `User`, `Order`).
  - **Value Objects:** Immutable objects defined solely by their attributes (e.g., `Money`, `Address`, `DateRange`). Value equality, no identity.
  - **Aggregates & Aggregate Roots:** A cluster of domain objects treated as a single unit for data changes. External objects hold references only to the Aggregate Root.
  - **Domain Events:** Capturing a business occurrence in the domain (`OrderPlacedEvent`, `PaymentFailedEvent`).
  - **Repositories:** Abstraction for domain object persistence and retrieval.
- [ ] **4.3 In-Memory Resilience Patterns**
  - **Rate Limiting:** Token Bucket and Sliding Window implementations.
  - **Circuit Breaker:** Closed, Open, Half-Open state machine protecting against downstream dependency failures.
  - **Retry with Jitter:** Exponential backoff algorithm to prevent retry storms.

---

### Step 5: 15 Progressive Machine Coding Challenges (From 0 to SDE-3 Bar)

---

#### Tier 1: Foundations (Easy - Modeling In-Memory Game State)
*Master pure OOP, state validation, and clean separation of concerns.*

- [ ] **Problem 01: Tic-Tac-Toe Game**
  - **Requirements:** Customizable N-by-N board, support for M players with custom symbols, O(1) time win condition checks (row, column, diagonal tracking), Strategy pattern for player moves (Human vs Bot).
  - **Resources:** [Concept && Coding: Tic-Tac-Toe LLD](https://www.youtube.com/playlist?list=PL6W8uoQQ2c611H_IeIcNGnUATVcd2FOav)
- [ ] **Problem 02: Snake and Ladder Game**
  - **Requirements:** Configurable board size, multiple snakes and ladders, customizable dice strategy (normal 6-sided dice vs crooked dice), multi-player turn management.

---

#### Tier 2: Classic Machine Coding (Intermediate - State, Patterns & Concurrency)
*Classic 90–120 minute interview challenges testing patterns, extensibility, and base thread-safety.*

- [ ] **Problem 03: Multi-Floor Parking Lot System**
  - **Requirements:** Multi-floor parking with spots for different vehicle types (Motorbike, Car, Truck). Spot allocation strategies (Nearest to entrance, Lowest floor first, Electric vehicle priority). Dynamic fee calculation (hourly rates, vehicle multipliers). Thread-safe spot reservation under concurrent arrivals.
  - **Resources:** [Concept && Coding: Parking Lot LLD](https://www.youtube.com/playlist?list=PL6W8uoQQ2c611H_IeIcNGnUATVcd2FOav)
- [ ] **Problem 04: Vending Machine System**
  - **Requirements:** State pattern implementation: `IdleState`, `HasMoneyState`, `DispensingState`, `SoldOutState`. Coin/note inventory management, change return calculation (Greedy/DP), inventory threshold tracking.
- [ ] **Problem 05: Splitwise (Expense Sharing with Debt Simplification)**
  - **Requirements:** Multiple split strategies: Equal, Exact amounts, Percentages, and Shares. User expense tracking across groups. Graph Debt Simplification algorithm: Minimizing total cash-flow transactions among users using a Greedy / PriorityQueue approach.
  - **Resources:** [Concept && Coding: Splitwise LLD](https://www.youtube.com/playlist?list=PL6W8uoQQ2c611H_IeIcNGnUATVcd2FOav)
- [ ] **Problem 06: Elevator Dispatcher System**
  - **Requirements:** Multi-car elevator scheduling across N floors. Dispatcher heuristics: Direction-biased SCAN / LOOK scheduling algorithm, nearest idle car assignment. Concurrency: Independent elevator event loops, synchronized floor request handling.
- [ ] **Problem 07: BookMyShow / Movie Ticket Booking System**
  - **Requirements:** Cities, Cinemas, Halls, Shows, and Seat layouts (Silver, Gold, Platinum). Seat allocation with temporary lock (10-minute hold while user pays). Preventing double-booking race conditions under high concurrent demand.
- [ ] **Problem 08: Sports Live Scoreboard & Commentary (Cricbuzz Clone)**
  - **Requirements:** Observer pattern: Live score publisher with multiple subscribers (Display Board, Push Notification service, Statistics Aggregator). Factory pattern for ball event creation (Wicket, Boundary, Normal run).

---

#### Tier 3: Advanced Concurrency & Enterprise Systems (SDE-3 Production Bar)
*High-throughput, thread-safe, low-latency infrastructure and financial systems.*

- [ ] **Problem 09: High-Throughput Thread-Safe In-Memory Cache (Guava / Caffeine Clone)**
  - **Requirements:** Pluggable eviction strategies (LRU via Doubly-Linked List + Map, LFU via Frequency Buckets, FIFO). Concurrency: Striped locking or non-blocking eviction buffer to eliminate global lock contention. Active cleanup thread + passive on-read TTL eviction. Asynchronous eviction listeners.
  - **Resources:** [Caffeine Cache Design](https://github.com/ben-manes/caffeine/wiki/Design)
- [ ] **Problem 10: Pluggable Rate Limiter Library**
  - **Requirements:** Pluggable algorithms: Token Bucket, Leaky Bucket, Sliding Window Counter. Zero global locks: CAS operations via `AtomicLong`. Pluggable storage SPI (in-memory atomic storage vs distributed Redis interface).
  - **Resources:** [Guava RateLimiter Internals](https://github.com/google/guava/blob/master/guava/src/com/google/common/util/concurrent/RateLimiter.java)
- [ ] **Problem 11: Task Scheduler / Job Orchestrator**
  - **Requirements:** Scheduling one-shot delayed tasks and recurring cron/interval jobs. DAG Task Dependencies: Task C only executes after Task A and Task B complete successfully. Worker thread pool execution, graceful task cancellation, timeout interruption, retry on failure.
- [ ] **Problem 12: Asynchronous High-Throughput Logging Framework (Log4j Clone)**
  - **Requirements:** Application threads write asynchronously to a ring buffer (Disruptor pattern) without blocking on disk I/O. Background worker batch-flushes to multiple appenders (Console, File). Log level filtering (DEBUG, INFO, WARN, ERROR). Backpressure strategy: Bounded buffer drop vs caller block.
  - **Resources:** [LMAX Disruptor Technical Guide](https://lmax-exchange.github.io/disruptor/)
- [ ] **Problem 13: Order Matching Engine (Stock Exchange / Limit Order Book)**
  - **Requirements:** Price-Time Priority matching algorithm using `TreeMap` for price levels and Doubly-Linked Lists for time priority. Order types: LIMIT, MARKET, CANCEL. High-throughput single-threaded event loop or low-contention order book concurrency.
- [ ] **Problem 14: Payment Processing Orchestrator & State Machine**
  - **Requirements:** Idempotency key handling to prevent duplicate charges on network retry. State machine: `INITIATED -> AUTHORIZED -> CAPTURED -> SETTLED` (or `FAILED -> COMPENSATED`). Automated compensation rollback triggering refunds if intermediate steps fail.
  - **Resources:** [Stripe: Designing Robust and Idempotent APIs](https://stripe.com/blog/idempotency)
- [ ] **Problem 15: In-Memory Message Broker (Kafka Clone)**
  - **Requirements:** Topics, Partitions, Consumer Groups, and Offset Tracking. At-least-once message delivery semantics with consumer acknowledgments. Concurrent consumer message pulling with partition-level exclusivity.

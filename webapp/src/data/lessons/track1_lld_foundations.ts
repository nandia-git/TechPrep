import type { Lesson } from '../../types/curriculum';

export const TRACK1_LESSONS: Lesson[] = [
  {
    id: 'lld-oop-solid-invariants',
    number: 6,
    trackId: 'lld-foundations',
    title: 'Object Modeling, Domain Invariants & SOLID in Java 17',
    subtitle: 'Move beyond textbook definitions: eliminate anemic models, defend immutability, and refactor real SOLID violations.',
    difficulty: 'Foundation',
    estimatedMinutes: 30,
    companies: ['Amazon', 'Flipkart', 'Swiggy', 'Atlassian', 'Uber', 'PhonePe'],
    tags: ['OOP', 'SOLID', 'Java 17 Records', 'Immutability', 'Invariants', 'Defensive Copy'],
    oneLineTakeaway: 'Good LLD is not about creating 20 classes; it is about making illegal domain states unrepresentable and isolating axes of change.',
    learningObjectives: [
      'Use Java 17 records and defensive copying to eliminate mutability leaks',
      'Spot and refactor SRP, OCP, LSP, ISP, and DIP violations in machine coding',
      'Choose composition over inheritance to avoid the Fragile Base Class trap',
      'Apply Law of Demeter and avoid Anemic Domain Models',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Defending Invariants & Avoiding Mutability Leakage',
        durationHint: '7 min read',
        instructorNarrative: [
          'The #1 silent bug in Java LLD interviews is returning a raw internal `List` or `Map` from a getter (`return this.seats;`). Any caller can call `show.getSeats().clear()` and bypass all your validation and locks!',
          'In Java 17, use `record` for immutable Value Objects (`Money`, `Location`, `TimeRange`) with compact constructors that enforce invariants at construction time, and return `List.copyOf(internalList)` or `Collections.unmodifiableList(...)` for entity collections.',
        ],
        codeSnippet: {
          language: 'java',
          title: 'Java 17 Immutable Value Object with Compact Constructor Guard',
          code: `import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public record Money(BigDecimal amount, Currency currency) {
    public Money {
        Objects.requireNonNull(amount, "amount required");
        Objects.requireNonNull(currency, "currency required");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Money cannot be negative: " + amount);
        }
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
}`,
        },
        callout: {
          type: 'redflag',
          title: 'Never Use double/float for Money in Indian Fintech LLD',
          body: 'In Java, `0.1 + 0.2 == 0.30000000000000004`. Always represent currency in integer minor units (`long amountPaise`) or `BigDecimal`. Using `double` in a Splitwise, OrderBook, or Payment round is an immediate red flag at Razorpay, Stripe, PhonePe, and Cred.',
        },
      },
      {
        stepNumber: 2,
        title: 'SOLID Applied Pragmatically (Not Dogmatically)',
        durationHint: '10 min read',
        instructorNarrative: [
          'Interviewers do NOT want you to recite Wikipedia definitions of SOLID. They test whether your code survives a mid-interview requirement pivot ("Now add Surge Pricing" or "Now add UPI Refund") without tearing apart 5 classes.',
        ],
        table: {
          headers: ['Principle', 'Classic Interview Violation', 'SDE-3 Java Refactor'],
          rows: [
            ['SRP', 'BookingService validates seats, charges card, sends email, and prints receipt.', 'Split into SeatInventoryService, PaymentGateway, NotificationDispatcher.'],
            ['OCP', '20-line switch(splitType) inside ExpenseManager.', 'Extract SplitStrategy interface + Map<SplitType, SplitStrategy>.'],
            ['LSP', 'Square extends Rectangle; setHeight() breaks Rectangle postcondition.', 'Make both implement Shape; never throw UnsupportedOperationException on inherited methods.'],
            ['ISP', 'Fat PaymentProvider with charge(), refund(), setupAutopay(), issueVirtualCard().', 'Split into Chargeable, Refundable, AutopayCapable interfaces.'],
            ['DIP', 'OrderService does `new MySqlOrderRepo()` inside constructor.', 'Constructor-inject `OrderRepository` interface (pure Java DI).'],
          ],
        },
      },
      {
        stepNumber: 3,
        title: 'Composition Over Inheritance & Law of Demeter',
        durationHint: '6 min read',
        instructorNarrative: [
          'Suppose you design a Notification system with `EmailNotification`, `RetryableEmailNotification`, `EncryptedRetryableEmailNotification`. With inheritance, 3 channels * 3 features = 27 subclasses!',
          'With composition (Decorator / Strategy), `NotificationChannel` is wrapped by `RetryDecorator` and `RateLimitDecorator`, giving arbitrary combinations with 6 clean classes. Also respect the Law of Demeter: prefer `order.applyDiscount(policy)` over `order.getCart().getItems().get(0).setPrice(...)`.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'solid-dip',
        title: 'Dependency Inversion (Pure Java DI)',
        caption: 'High-level business services depend only on interfaces, never concrete repositories or gateways.',
        mermaid: `classDiagram
  class BookingService {
    -SeatRepository repo
    -PricingStrategy pricing
    +bookSeat(showId, seatId, userId)
  }
  class SeatRepository {
    <<interface>>
    +reserveSeat(showId, seatId, userId)
  }
  class PricingStrategy {
    <<interface>>
    +calculate(show, seat) long
  }
  class InMemorySeatRepo
  class SurgePricingStrategy
  BookingService --> SeatRepository
  BookingService --> PricingStrategy
  InMemorySeatRepo ..|> SeatRepository
  SurgePricingStrategy ..|> PricingStrategy`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Modeling & Types',
        l4: 'Primitive obsession (String status, double price); public getters returning mutable lists.',
        l5: 'Enums for states, long paise / BigDecimal for money, Java records for Value Objects, defensive copies.',
        l6: 'Rich domain aggregates where illegal state transitions fail at compile-time or boundary construction.',
      },
      {
        dimension: 'SOLID & Abstractions',
        l4: 'Either one giant God class or 30 empty unnecessary interfaces.',
        l5: 'Clean interfaces at genuine variation points (Pricing, Allocation, Storage); pure constructor DI.',
        l6: 'Articulates the exact YAGNI trade-off: keeps simple parts concrete until a real extension vector demands an interface.',
      },
    ],
    handsOnLab: {
      title: 'Refactor a Monolithic Notification Service Using SOLID',
      objective: 'Break a God class into SRP/OCP/DIP-compliant interfaces with Decorator retry support.',
      starterPrompt: 'Refactor a single `send(type, msg)` switch-statement class into `NotificationChannel`, `RetryChannelDecorator`, and `NotificationRouter` with constructor injection.',
      verificationChecklist: [
        'Adding WhatsApp channel requires ZERO edits to existing classes (OCP)',
        'Retry logic is decoupled via Decorator rather than duplicated across channels',
        'All dependencies are injected via constructors (DIP)',
      ],
      files: [
        {
          filename: 'NotificationRefactor.java',
          language: 'java',
          description: 'Clean OCP + Decorator + DIP notification framework in Java 17.',
          code: `import java.util.*;

interface NotificationChannel {
    String channelName();
    void send(String recipient, String message);
}

class RetryChannelDecorator implements NotificationChannel {
    private final NotificationChannel delegate;
    private final int maxAttempts;

    RetryChannelDecorator(NotificationChannel delegate, int maxAttempts) {
        this.delegate = Objects.requireNonNull(delegate);
        this.maxAttempts = maxAttempts;
    }

    @Override
    public String channelName() { return delegate.channelName(); }

    @Override
    public void send(String recipient, String message) {
        RuntimeException last = null;
        for (int i = 1; i <= maxAttempts; i++) {
            try {
                delegate.send(recipient, message);
                return;
            } catch (RuntimeException ex) {
                last = ex;
            }
        }
        throw new IllegalStateException("Failed after " + maxAttempts + " tries", last);
    }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'lld1-q1',
        question: 'Why is returning `this.activeTickets` (an internal `ArrayList`) from a getter a serious LLD bug?',
        options: [
          'ArrayList cannot be returned from Java methods.',
          'Callers can mutate the internal list directly, bypassing validation invariants and thread-safety locks.',
          'It causes a NullPointerException.',
          'It doubles heap memory usage.',
        ],
        correctIndex: 1,
        explanation: 'Exposing mutable internal collections leaks encapsulation and breaks thread safety even if your service methods are synchronized. Always return `List.copyOf(...)` or an unmodifiable snapshot.',
      },
      {
        id: 'lld1-q2',
        question: 'Which SOLID principle is violated when `ReadOnlyFile extends File` throws `UnsupportedOperationException` on `write()`?',
        options: ['Single Responsibility', 'Liskov Substitution Principle (LSP)', 'Dependency Inversion', 'Open/Closed'],
        correctIndex: 1,
        explanation: 'LSP requires that any subtype can substitute for its supertype without breaking caller expectations. Split into `ReadableFile` and `WritableFile` (also satisfying ISP).',
      },
      {
        id: 'lld1-q3',
        question: 'Why should monetary amounts in Java LLD interviews use `long` (paise/cents) or `BigDecimal` instead of `double`?',
        options: [
          'double is slower than BigDecimal.',
          'Binary floating-point cannot accurately represent base-10 decimals like 0.1, causing rounding drift in financial ledgers.',
          'double cannot hold values above 1 million.',
          'Java 17 deprecated double.',
        ],
        correctIndex: 1,
        explanation: 'IEEE-754 binary floats accumulate silent penny/paise drift. Integer minor units (`long amountPaise`) are both exact and ultra-fast.',
      },
    ],
    pushbacks: [
      {
        id: 'lld1-p1',
        interviewerQuestion: 'You created 4 interfaces for a simple problem. Isn\'t this over-engineering (violating YAGNI)?',
        whatTripsSde2: 'Defending every interface blindly ("my textbook says everything needs an interface").',
        sde3ModelAnswer: '"Great check — I only introduce interfaces at two boundaries: (1) business variation points likely to change (PricingStrategy, AllocationStrategy) and (2) external I/O boundaries (Repository, PaymentGateway) for unit testability. Pure domain entities like Ticket and Money stay concrete classes/records with zero unnecessary interfaces."',
      },
    ],
  },
  {
    id: 'lld-pragmatic-patterns',
    number: 7,
    trackId: 'lld-foundations',
    title: 'Pragmatic GoF Design Patterns for SDE-3 Machine Coding',
    subtitle: 'The 8 high-ROI patterns that solve 95% of Indian SDE-3 LLD rounds — and exactly when NOT to use them.',
    difficulty: 'Foundation',
    estimatedMinutes: 30,
    companies: ['Flipkart', 'Amazon', 'Uber', 'Swiggy', 'Atlassian', 'Razorpay'],
    tags: ['Strategy', 'State', 'Factory', 'Builder', 'Decorator', 'Observer', 'Chain of Responsibility', 'Singleton'],
    oneLineTakeaway: 'Never force a pattern onto a problem; pick Strategy for swappable algorithms, State for lifecycle transitions, and Chain for ordered pipelines.',
    learningObjectives: [
      'Distinguish Strategy vs State pattern (structural twin, different intent)',
      'Implement bulletproof thread-safe Singletons (Enum & Bill Pugh Holder) and understand why Singleton hurts testability',
      'Apply Chain of Responsibility, Decorator, Observer, Command, and Composite cleanly in Java 17',
      'Recognize pattern anti-patterns interviewers penalize',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Strategy vs State: The Most Confused Pair in Interviews',
        durationHint: '7 min read',
        instructorNarrative: [
          'Structurally, Strategy and State look almost identical (an interface held by a context object). Interviewers love asking: "What is the actual difference?"',
          'In Strategy, the CLIENT chooses and injects the algorithm (e.g., `NearestSpotStrategy` vs `EvPriorityStrategy`), and strategies do not know about each other. In State, the CONTEXT transitions itself across a finite state machine (`IDLE -> HAS_MONEY -> DISPENSING -> IDLE`), and states often know the legal next state.',
        ],
        table: {
          headers: ['Pattern', 'Intent', 'Classic LLD Problems'],
          rows: [
            ['Strategy', 'Swap algorithm at runtime without editing caller', 'Parking pricing, Splitwise split, Cache eviction, Rate limiter'],
            ['State', 'Encapsulate state-specific behavior & legal transitions', 'Vending Machine, ATM, Payment Orchestrator, Circuit Breaker'],
            ['Factory / Registry', 'Centralize object creation from type/enum', 'PaymentProviderFactory, RateLimiterFactory'],
            ['Builder', 'Step-by-step construction of complex immutable objects', 'HttpRequest, QuerySpec, OrderBuilder'],
            ['Decorator', 'Stack orthogonal behaviors dynamically', 'Retry + Logging + Metrics wrappers, Java I/O streams'],
            ['Observer', 'One-to-many decoupled event broadcast', 'Cricbuzz Scoreboard, Stock Ticker, Cache Eviction Listener'],
            ['Chain of Resp.', 'Ordered processing / short-circuit pipeline', 'API Gateway middleware, ATM cash dispenser, Logger levels'],
            ['Composite', 'Uniform tree evaluation (leaf & group)', 'Feature Flag Boolean AST, File System, Spreadsheet'],
          ],
        },
      },
      {
        stepNumber: 2,
        title: 'Thread-Safe Singleton (And Why SDE-3s Prefer DI Instead)',
        durationHint: '6 min read',
        instructorNarrative: [
          'If asked to write a thread-safe Singleton in Java, know two bulletproof forms: (1) Enum Singleton (immune to reflection & serialization) and (2) Bill Pugh Static Inner Holder (lazy, zero synchronization overhead via JVM class-loading guarantee). If you write Double-Checked Locking, you MUST mark the instance `volatile` to prevent partially constructed object publication!',
          'Even better: tell the interviewer "In production I avoid global Singletons because they hide dependencies and break parallel unit tests; I prefer constructor-injected single-instance beans."',
        ],
        codeSnippet: {
          language: 'java',
          title: 'Double-Checked Locking (Why volatile Is Mandatory)',
          code: `public final class ConfigRegistry {
    // WITHOUT volatile, CPU/JIT can reorder:
    // 1. allocate memory -> 2. assign reference -> 3. run constructor
    // Another thread could see a non-null, half-constructed object!
    private static volatile ConfigRegistry instance;

    private ConfigRegistry() {}

    public static ConfigRegistry getInstance() {
        ConfigRegistry local = instance;
        if (local == null) {
            synchronized (ConfigRegistry.class) {
                local = instance;
                if (local == null) {
                    instance = local = new ConfigRegistry();
                }
            }
        }
        return local;
    }
}`,
        },
      },
      {
        stepNumber: 3,
        title: 'Thread-Safe Observer Pattern Without Deadlocks',
        durationHint: '6 min read',
        instructorNarrative: [
          'When implementing Observer (e.g., Cricbuzz live scores or Cache eviction listeners), NEVER invoke subscriber callbacks while holding your publisher\'s lock! If a slow or buggy subscriber calls back into the publisher or blocks on network I/O, it freezes or deadlocks the entire system.',
          'Use `CopyOnWriteArrayList<Listener>` for lock-free iteration during notification (ideal when listeners rarely change but events fire frequently), and dispatch slow listeners asynchronously on an `ExecutorService`.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'pattern-chain',
        title: 'Chain of Responsibility: API Gateway Middleware Pipeline',
        caption: 'Each handler either short-circuits with an error or delegates to next.',
        mermaid: `flowchart LR
  Req[Incoming Request] --> Auth[AuthHandler<br/>Verify JWT]
  Auth --> RL[RateLimitHandler<br/>Token Bucket]
  RL --> CB[CircuitBreakerHandler<br/>Check Downstream]
  CB --> Core[Business Handler]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Pattern Selection',
        l4: 'Forces Singleton + AbstractFactory into simple problems to "show patterns."',
        l5: 'Uses Strategy/State/Observer/Chain strictly where they remove branching or decouple lifecycles.',
        l6: 'Explains lock-safety of patterns (e.g., CopyOnWriteArrayList in Observer, volatile in DCL, stateless Strategy instances).',
      },
    ],
    handsOnLab: {
      title: 'Build a Composable Middleware Chain in Java 17',
      objective: 'Implement Chain of Responsibility with Auth and Rate-Limit filters.',
      starterPrompt: 'Create a Middleware interface with `handle(Request, Chain)` so handlers can run logic both before and after downstream execution.',
      verificationChecklist: [
        'Short-circuiting in Auth prevents RateLimit and Core handler from running',
        'Adding a LoggingMiddleware requires zero edits to existing middleware',
      ],
      files: [
        {
          filename: 'MiddlewarePipeline.java',
          language: 'java',
          description: 'Clean Chain of Responsibility middleware pipeline.',
          code: `import java.util.*;

record HttpRequest(String apiKey, String path) {}
record HttpResponse(int status, String body) {}

@FunctionalInterface
interface Handler {
    HttpResponse handle(HttpRequest req);
}

@FunctionalInterface
interface Middleware {
    HttpResponse invoke(HttpRequest req, Handler next);
}

class Pipeline {
    public static Handler build(List<Middleware> middlewares, Handler terminal) {
        Handler current = terminal;
        for (int i = middlewares.size() - 1; i >= 0; i--) {
            Middleware mw = middlewares.get(i);
            Handler next = current;
            current = req -> mw.invoke(req, next);
        }
        return current;
    }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'pat-q1',
        question: 'In Java Double-Checked Locking (DCL) Singleton, what happens if you omit the `volatile` keyword on the `instance` field?',
        options: [
          'The code fails to compile.',
          'Due to instruction reordering, another thread can observe a non-null reference to a partially constructed object.',
          'Synchronized stops working.',
          'Two threads can never enter the synchronized block.',
        ],
        correctIndex: 1,
        explanation: 'Without `volatile`, the JVM/CPU may assign the object pointer before finishing field initialization in the constructor. `volatile` establishes a happens-before memory barrier.',
      },
      {
        id: 'pat-q2',
        question: 'Why is `CopyOnWriteArrayList` preferred for Observer listener registries?',
        options: [
          'It is faster for frequent writes than ArrayList.',
          'Reads/iterations are completely lock-free and never throw ConcurrentModificationException even if a listener unsubscribes mid-notification.',
          'It uses half the memory of ArrayList.',
          'It automatically executes listeners in parallel.',
        ],
        correctIndex: 1,
        explanation: 'Listener registration is rare while event notifications are frequent. CopyOnWriteArrayList creates a fresh array snapshot on mutation so readers iterate lock-free.',
      },
    ],
    pushbacks: [
      {
        id: 'pat-p1',
        interviewerQuestion: 'What happens in your Observer implementation if one subscriber throws a RuntimeException or hangs for 30 seconds?',
        whatTripsSde2: 'Not catching exceptions inside the notification loop, causing remaining subscribers to never receive the event.',
        sde3ModelAnswer: '"Wrap each subscriber invocation in try/catch so one bad listener cannot abort delivery to others, and dispatch I/O-bound subscribers asynchronously via a bounded ThreadPoolExecutor with a bulkhead timeout so a slow listener never stalls the publisher thread."',
      },
    ],
  },
  {
    id: 'lld-jmm-concurrency',
    number: 8,
    trackId: 'lld-foundations',
    title: 'Java Memory Model (JMM) & Hardware-Level Concurrency',
    subtitle: 'Visibility vs Atomicity, Happens-Before, ReentrantLock, StampedLock, CAS/ABA, LongAdder, ConcurrentHashMap & ThreadPoolExecutor.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 40,
    companies: ['Google', 'Uber', 'Amazon', 'Rubrik', 'Databricks', 'Flipkart', 'Razorpay', 'Atlassian'],
    tags: ['JMM', 'volatile', 'CAS', 'StampedLock', 'LongAdder', 'ConcurrentHashMap', 'ThreadPoolExecutor'],
    oneLineTakeaway: 'Concurrency mastery separates 40 LPA SDE-2 from 1 Cr+ SDE-3: know why `volatile` is NOT atomic, how CAS/LongAdder scale, and where lock boundaries belong.',
    learningObjectives: [
      'Explain CPU L1/L2 caches, store buffers, `volatile` memory barriers, and the JMM Happens-Before guarantee',
      'Choose accurately between `synchronized`, `ReentrantLock`, `ReentrantReadWriteLock`, `StampedLock`, and lock-free CAS',
      'Explain the ABA problem (`AtomicStampedReference`) and high-contention `LongAdder` cell striping',
      'Size `ThreadPoolExecutor` pools properly and explain Java 8+ `ConcurrentHashMap` bucket-level locking',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Visibility vs Atomicity: Why `volatile int count; count++` Fails',
        durationHint: '8 min read',
        instructorNarrative: [
          'Modern CPUs have per-core L1/L2 caches and store buffers. Without synchronization, Thread A writing `running = false` may sit in Core 1\'s store buffer while Thread B on Core 2 spins forever reading a stale cached `true`!',
          '`volatile` inserts hardware memory fences (StoreLoad / LoadLoad) guaranteeing VISIBILITY and preventing reordering (Happens-Before: a write to a volatile variable happens-before every subsequent read of that variable).',
          'HOWEVER, `volatile` does NOT make compound read-modify-write operations like `count++` atomic! `count++` is 3 bytecode instructions: READ -> ADD 1 -> WRITE. Two threads can both read `5`, both add `1`, and both write `6` (lost update). For atomic increments, use `AtomicInteger` (CAS) or `LongAdder` (striped cells).',
        ],
      },
      {
        stepNumber: 2,
        title: 'Choosing the Right Synchronization Primitive in Java 17',
        durationHint: '10 min read',
        instructorNarrative: [
          'Start with the simplest correct lock, then optimize ONLY when you can name the exact contention bottleneck:',
        ],
        table: {
          headers: ['Primitive', 'Mechanism', 'When to Use at SDE-3'],
          rows: [
            ['synchronized', 'JVM monitor lock (fast adaptive spinning)', 'Default simple critical sections; clean auto-release on exception.'],
            ['ReentrantLock', 'AQS explicit lock', 'Need `tryLock(timeout)` (deadlock avoidance), fairness, or multiple `Condition` queues (notEmpty/notFull).'],
            ['ReentrantReadWriteLock', 'Shared reads, exclusive writes', 'Truly read-only reads (95%+ reads). WARNING: Do NOT use read lock for LRU `get()` because LRU mutates order!'],
            ['StampedLock', 'Optimistic read stamp + validate()', 'Ultra-high-read coordinates/caches where even read-lock counter contention hurts. Not reentrant!'],
            ['Atomic* (CAS)', 'CPU `cmpxchg` lock-free loop', 'Single-variable atomic state transitions (Circuit Breaker state, Token Bucket tokens).'],
            ['LongAdder', 'Striped Cell[] per CPU core', 'High-contention metrics/counters where CAS spinning degrades throughput; `sum()` is eventually consistent.'],
          ],
        },
        callout: {
          type: 'invariant',
          title: 'Deadlock Prevention in 1 Sentence',
          body: 'When acquiring multiple locks (e.g., transferring money between Account A and Account B), ALWAYS acquire locks in a deterministic global order (e.g., `min(idA, idB)` then `max(idA, idB)`), or use `tryLock(timeout)` with backoff.',
        },
      },
      {
        stepNumber: 3,
        title: 'ConcurrentHashMap Internals & ThreadPoolExecutor Sizing',
        durationHint: '10 min read',
        instructorNarrative: [
          'In Java 8+, `ConcurrentHashMap` dropped Segment locking in favor of **bucket-level CAS** (for inserting into an empty bin) + **`synchronized` on the single bin head node** (for collisions), converting long chains (>=8 nodes) into balanced Red-Black `TreeBin`s (`O(log n)` worst case). Reads (`get()`) are completely lock-free using `volatile` node fields!',
          'For `ThreadPoolExecutor`: NEVER use `Executors.newFixedThreadPool()` blindly in production — it uses an unbounded `LinkedBlockingQueue` that causes `OutOfMemoryError` under downstream slowdowns! Construct `ThreadPoolExecutor` explicitly with a **bounded** `ArrayBlockingQueue` and a `CallerRunsPolicy` (natural backpressure) or custom rejection metric.',
          'Pool Sizing Formula: CPU-bound = `N_cores + 1`. I/O-bound = `N_cores * (1 + WaitTime / ComputeTime)` (or Java 21 Virtual Threads for high-concurrency blocking I/O).',
        ],
      },
    ],
    diagrams: [
      {
        id: 'jmm-cas',
        title: 'Lock-Free CAS Loop vs Striped LongAdder',
        caption: 'Under 64-core contention, single-variable CAS spins; LongAdder stripes across per-core cells.',
        mermaid: `flowchart TD
  subgraph Single AtomicLong
    T1[Thread 1..64] -->|CAS Contention & Cache Line Bouncing| AL[Single 64B Cache Line]
  end
  subgraph LongAdder Striping
    A1[Threads Core 1] --> C1[Cell 0]
    A2[Threads Core 2] --> C2[Cell 1]
    A3[Threads Core N] --> C3[Cell N]
    C1 & C2 & C3 -->|sum on read| TOT[Aggregated Total]
  end`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Concurrency Reasoning',
        l4: 'Slaps `synchronized` on every method or assumes `ConcurrentHashMap` makes all multi-step code safe.',
        l5: 'Distinguishes visibility vs atomicity, uses lock ordering to prevent deadlocks, uses `compute()`/`ReentrantLock`/CAS accurately.',
        l6: 'Reasons about false sharing (64B cache lines), StampedLock optimistic reads, LongAdder striping, and bounded executor backpressure.',
      },
    ],
    handsOnLab: {
      title: 'Deadlock-Free Bank Transfer with Deterministic Lock Ordering',
      objective: 'Prove that lock ordering eliminates deadlocks when 50 threads transfer money in opposite directions simultaneously.',
      starterPrompt: 'Implement `transfer(Account from, Account to, long amountPaise)` acquiring locks in ascending `account.id` order.',
      verificationChecklist: [
        'Handles `from.id == to.id` safely without self-deadlock or double debit',
        'Total money across all accounts remains strictly invariant after 10,000 concurrent transfers',
        'Zero deadlocks under bidirectional contention',
      ],
      files: [
        {
          filename: 'DeadlockFreeTransfer.java',
          language: 'java',
          description: 'Deterministic lock-ordering transfer preventing classic AB-BA deadlocks.',
          code: `import java.util.concurrent.locks.ReentrantLock;

class BankAccount {
    final long id;
    long balancePaise;
    final ReentrantLock lock = new ReentrantLock();

    BankAccount(long id, long initialPaise) {
        this.id = id;
        this.balancePaise = initialPaise;
    }
}

public class DeadlockFreeTransfer {
    public static boolean transfer(BankAccount from, BankAccount to, long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Invalid amount");
        if (from.id == to.id) return true;

        // Deterministic global lock ordering eliminates circular wait (AB-BA deadlock)
        BankAccount first = from.id < to.id ? from : to;
        BankAccount second = from.id < to.id ? to : from;

        first.lock.lock();
        try {
            second.lock.lock();
            try {
                if (from.balancePaise < amount) return false;
                from.balancePaise -= amount;
                to.balancePaise += amount;
                return true;
            } finally {
                second.lock.unlock();
            }
        } finally {
            first.lock.unlock();
        }
    }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'jmm-q1',
        question: 'Why is `ReentrantReadWriteLock` WRONG for protecting an LRU Cache\'s `get(key)` method?',
        options: [
          'ReentrantReadWriteLock is slower than synchronized.',
          'An LRU `get()` mutates the doubly linked list (moving the node to MRU head), which is a WRITE operation and causes data corruption under a shared read lock.',
          'LRU caches cannot be thread-safe.',
          'ReentrantReadWriteLock does not support generics.',
        ],
        correctIndex: 1,
        explanation: 'Classic SDE-3 trap! Moving a node to the front of a linked list mutates pointers. Multiple threads holding a shared read lock simultaneously will corrupt the linked list pointers.',
      },
      {
        id: 'jmm-q2',
        question: 'What is the hidden production danger of `Executors.newFixedThreadPool(16)`?',
        options: [
          'It only uses 1 CPU core.',
          'It uses an unbounded LinkedBlockingQueue; if downstream slows down, queued tasks grow until the JVM crashes with OutOfMemoryError.',
          'It cannot run Callable tasks.',
          'It creates daemon threads that exit immediately.',
        ],
        correctIndex: 1,
        explanation: 'Always configure an explicit `ThreadPoolExecutor` with a bounded queue and a deliberate rejection policy (`CallerRunsPolicy` or fail-fast 429 load shedding).',
      },
      {
        id: 'jmm-q3',
        question: 'What is the ABA problem in lock-free CAS programming and how does Java solve it?',
        options: [
          'Deadlock between Thread A and B; solved by ReentrantLock.',
          'A value changes A -> B -> A between read and CAS, tricking CAS into succeeding; solved by pairing the reference with a monotonic version stamp (`AtomicStampedReference`).',
          'Cache line eviction; solved by volatile.',
          'Memory leak in WeakHashMap; solved by SoftReference.',
        ],
        correctIndex: 1,
        explanation: 'In lock-free stacks/queues, a popped-and-reused node at the same address can trick CAS. `AtomicStampedReference` checks both reference and integer version stamp atomically.',
      },
    ],
    pushbacks: [
      {
        id: 'jmm-p1',
        interviewerQuestion: 'You used `ConcurrentHashMap.compute()` for atomic updates. What happens if your lambda inside `compute()` makes an HTTP call or acquires another lock?',
        whatTripsSde2: 'Not knowing that `compute()` holds the bucket monitor lock while executing the lambda.',
        sde3ModelAnswer: '"Inside `ConcurrentHashMap.compute()`, Java holds the `synchronized` lock on that hash bucket bin (and can even deadlock if the lambda recursively touches another key in the same map during resize!). Never perform I/O, slow computation, or nested map mutations inside `compute()`. Keep the lambda strictly O(1) in-memory."',
      },
    ],
  },
  {
    id: 'lld-clean-arch-ddd',
    number: 9,
    trackId: 'lld-foundations',
    title: 'Clean Architecture, Tactical DDD & Concurrency Testing',
    subtitle: 'Structure 90-minute Java projects like a Staff engineer: Aggregate Roots, Ports & Adapters, and proving thread safety with tests.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 25,
    companies: ['Flipkart', 'Swiggy', 'Uber', 'Atlassian', 'Razorpay', 'Amazon'],
    tags: ['Clean Architecture', 'DDD', 'Aggregate Root', 'Ports & Adapters', 'CountDownLatch'],
    oneLineTakeaway: 'Keep domain logic 100% framework-free behind Ports & Adapters, and never claim code is thread-safe without a barrier-synchronized stress test.',
    learningObjectives: [
      'Separate Domain Entities, Value Objects, Aggregates, Repositories, and Application Services',
      'Apply Ports & Adapters (Hexagonal Architecture) so in-memory repos swap cleanly to Postgres/Redis',
      'Write deterministic concurrency stress tests using `CountDownLatch` and `ExecutorService`',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Tactical DDD Building Blocks That Impress Indian Machine Coding Evaluators',
        durationHint: '8 min read',
        instructorNarrative: [
          'When an evaluator opens your IDE at minute 90, they look for clean mental boundaries within 10 seconds:',
        ],
        bulletPoints: [
          'Value Object (`record`): Immutable, equality by value, zero identity (`Money`, `GeoPoint`, `SeatCoordinate`).',
          'Entity: Has a unique stable ID and mutable lifecycle (`Booking`, `Driver`, `Order`).',
          'Aggregate Root: The single entry point that enforces invariants across a cluster of objects (e.g., `Order` owns `OrderLineItem`s — callers call `order.addItem(...)`, never mutating the line-item list directly).',
          'Port (Interface) & Adapter (Implementation): `SeatRepository` is a domain Port; `InMemorySeatRepository` is an Adapter for the 90-min interview, easily swappable for `PostgresSeatRepository` in production.',
        ],
      },
      {
        stepNumber: 2,
        title: 'The 3 Mandatory Tests in Every 90-Min Machine Coding Round',
        durationHint: '7 min read',
        instructorNarrative: [
          'Evaluators rarely care about 30 repetitive unit tests. They look for 3 high-signal test categories:',
          '1. Happy Path End-to-End: Demonstrates the full user journey cleanly.',
          '2. Invariant & Boundary Rejection: Proves invalid inputs (negative money, expired hold, double booking, out-of-bounds) throw explicit domain exceptions instead of silently corrupting state.',
          '3. Barrier-Synchronized Concurrency Stress Test: 50 threads parked behind a `CountDownLatch` racing on the exact same resource, asserting the invariant holds 100% of the time.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'ddd-hex',
        title: 'Hexagonal (Ports & Adapters) Layering',
        caption: 'Dependencies always point inward toward the pure Java Domain core.',
        mermaid: `flowchart LR
  CLI[CLI / REST Driver] --> SVC[Application Service]
  SVC --> DOM[Pure Domain Core<br/>Entities + Value Objects + Invariants]
  SVC --> PORT[Repository / Gateway Ports<br/>Java Interfaces]
  MEM[InMemory Adapter] -.->|implements| PORT
  PG[Postgres Adapter] -.->|implements| PORT`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Code Organization',
        l4: 'All classes dumped in one file or tightly coupled to `System.out.println` inside domain logic.',
        l5: 'Clean model/strategy/repository/service layering; domain methods return typed results instead of printing.',
        l6: 'Strict Aggregate Root invariant enforcement, zero I/O in domain core, pluggable Clock interface for deterministic TTL testing.',
      },
    ],
    handsOnLab: {
      title: 'Inject a Testable Clock Interface for Deterministic TTL Tests',
      objective: 'Never use `Thread.sleep(10000)` in unit tests — inject `java.time.Clock` so TTL expiry tests run in 1 millisecond!',
      starterPrompt: 'Build a `MutableClock` test helper extending `java.time.Clock` with an `advanceSeconds(long)` method.',
      verificationChecklist: [
        'Production code defaults to `Clock.systemUTC()`',
        'Tests advance time instantly without `Thread.sleep()` flakiness',
      ],
      files: [
        {
          filename: 'FakeClock.java',
          language: 'java',
          description: 'Deterministic injectable Clock for testing TTL caches, seat holds, and rate limiters.',
          code: `import java.time.*;
import java.util.concurrent.atomic.AtomicReference;

public class FakeClock extends Clock {
    private final AtomicReference<Instant> current;

    public FakeClock(Instant start) {
        this.current = new AtomicReference<>(start);
    }

    public void advanceMillis(long ms) {
        current.updateAndGet(t -> t.plusMillis(ms));
    }

    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { return this; }
    @Override public Instant instant() { return current.get(); }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'ddd-q1',
        question: 'Why should domain services accept `java.time.Clock` via constructor injection instead of calling `System.currentTimeMillis()` directly?',
        options: [
          'System.currentTimeMillis() is deprecated in Java 17.',
          'Injecting Clock lets unit tests deterministically advance time for TTL expiry/rate-limiting without slow, flaky `Thread.sleep()` calls.',
          'Clock is faster than System.currentTimeMillis().',
          'Clock automatically syncs with NTP servers.',
        ],
        correctIndex: 1,
        explanation: 'Using `java.time.Clock` (with a fake clock in tests) makes time-sensitive logic (seat holds, token buckets, cache TTLs) 100% deterministic and instant to test — a huge SDE-3 signal!',
      },
      {
        id: 'ddd-q2',
        question: 'Why should domain service methods return domain objects/exceptions rather than calling `System.out.println` internally?',
        options: [
          'System.out.println is not thread-safe.',
          'Decoupling domain logic from presentation/CLI makes the service unit-testable and reusable across REST, gRPC, or CLI adapters.',
          'Java 17 forbids System.out inside service packages.',
          'It saves RAM.',
        ],
        correctIndex: 1,
        explanation: 'Keep printing strictly in your Driver/Controller layer; domain methods should return typed DTOs/entities so tests can assert exact outcomes.',
      },
    ],
    pushbacks: [
      {
        id: 'ddd-p1',
        interviewerQuestion: 'Your InMemoryRepository uses a ConcurrentHashMap. How much of your Service code would break if we swap to PostgreSQL tomorrow?',
        whatTripsSde2: 'Having exposed ConcurrentHashMap internals or relying on JVM object reference mutation inside the Service.',
        sde3ModelAnswer: '"Zero lines of Service code change if our Repository Port returns value snapshots and exposes atomic domain-level operations (like `tryAcquireHold(showId, seatId, hold)`). In-memory implements that with a per-seat lock; Postgres implements the exact same interface with a conditional UPDATE."',
      },
    ],
  },
];

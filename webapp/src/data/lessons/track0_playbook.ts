import type { Lesson } from '../../types/curriculum';

export const TRACK0_LESSONS: Lesson[] = [
  {
    id: 'playbook-sde3-rubric',
    number: 1,
    trackId: 'playbook',
    title: 'The 1 Cr+ Indian SDE-3 Rubric & Blank-Page Playbook',
    subtitle: 'How to drive 45-min HLD and 90-min Java Machine Coding rounds without freezing or getting down-leveled to SDE-2.',
    difficulty: 'Foundation',
    estimatedMinutes: 30,
    companies: ['Google', 'Uber', 'Amazon', 'Atlassian', 'Stripe', 'Flipkart', 'Razorpay', 'Swiggy'],
    tags: ['Playbook', 'Linguistic Decomposition', 'Justified Architecture', 'C-T-S-E', 'S-D-F-T'],
    oneLineTakeaway: 'SDE-2 candidates draw boxes from memory; 1 Cr+ SDE-3 candidates derive every box from a stated SLA, math bottleneck, or failure mode.',
    learningObjectives: [
      'Apply Linguistic Decomposition (Verbs -> APIs, Nouns -> Owned Entities, Adjectives -> Architectural Forces)',
      'Execute the 4-stage 45-minute HLD script and 5-block 90-minute Java Machine Coding script',
      'Distinguish local thread safety, distributed correctness, and operational reliability',
      'Avoid the 5 red flags that cause instant down-leveling from SDE-3 to SDE-2',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why Strong SDE-2s Get Down-Leveled in 1 Cr+ Loops',
        durationHint: '5 min read',
        instructorNarrative: [
          'In India, 1 Cr+ SDE-3 / L5 / E5 / P50 offers (Google L5, Amazon L6, Uber L5a, Atlassian P50, Stripe L3/L4, Razorpay/Swiggy/Flipkart SDE-3, Rubrik, Databricks) are rarely lost because a candidate forgot what Kafka or Redis does. They are lost because the candidate recites a memorized template.',
          'An SDE-2 hears "Design a Notification System" and immediately draws Load Balancer -> Microservice -> Redis -> Kafka -> Cassandra -> Elastic. When the Staff Bar Raiser asks "Which requirement forced Cassandra and Redis?", the candidate goes silent. That is called drawing unearned boxes.',
          'Your job in an SDE-3 interview is to lead the ambiguity, declare explicit invariants, do quick math that actually drives your architecture, and proactively defend trade-offs when the interviewer pushes back.',
        ],
        callout: {
          type: 'redflag',
          title: 'The 5 Instant Down-Level Red Flags',
          body: '1. Drawing Kafka/Redis/Sharding before stating QPS or latency targets.\n2. Claiming a Java lock fixes a multi-instance race, or a Redis TTL lock guarantees zero overselling.\n3. Saying "we will use microservices and NoSQL for scale" without defining data ownership or access patterns.\n4. Treating the interview as a monologue instead of checking alignment at minute 6 and minute 25.\n5. Ignoring failure modes: what happens on timeout after the downstream charged the card?',
        },
      },
      {
        stepNumber: 2,
        title: 'Linguistic Decomposition: Conquering the Blank Whiteboard',
        durationHint: '8 min read',
        instructorNarrative: [
          'When you face a 1-line ambiguous prompt like "Design a Ticket Booking System", use Linguistic Decomposition in the first 5 minutes so you never stare at a blank canvas:',
        ],
        bulletPoints: [
          'Verbs -> Use Cases & API Contracts: Extract 3 core actions (searchShows, holdSeats, confirmBooking). Attach correctness contracts (idempotency key on confirmBooking, expiry TTL on holdSeats).',
          'Nouns -> Domain Entities & Single Source of Truth: Extract core objects (Show, Seat, Hold, Booking, Payment). Assign exactly ONE service as write-owner for each entity to eliminate conflicting dual-writes.',
          'Adjectives -> Architectural Forces (NFRs): "No double booking" -> Strong consistency (ACID conditional update); "100k concurrent flash-sale users" -> Virtual waiting room + admission control; "<100ms seat map read" -> Cache with short TTL or event-driven invalidation.',
          'The Justified Architecture Law: Before placing any box on the whiteboard, name the exact Verb, Noun, or Adjective that forced it.',
        ],
        table: {
          headers: ['Prompt Clue', 'Category', 'Derived Design Decision'],
          rows: [
            ['"Reserve a seat for 10 mins"', 'Verb + Contract', 'POST /holds with idempotency_key + expires_at timestamp'],
            ['"Seat inventory vs Payment"', 'Nouns + Ownership', 'Inventory Service owns seat state; Payment Service owns ledger'],
            ['"Never double-sell a seat"', 'Adjective (Correctness)', 'Authoritative DB unique constraint / conditional UPDATE (not just Redis lock)'],
            ['"Coldplay 500k users at 12:00 PM"', 'Adjective (Burst Scale)', 'Edge virtual waiting room queue + token admission'],
          ],
        },
      },
      {
        stepNumber: 3,
        title: 'The Three Kinds of Correctness (Never Confuse Them)',
        durationHint: '6 min read',
        instructorNarrative: [
          'Bar Raisers love testing whether you understand the boundary between JVM concurrency and distributed systems. Memorize this three-layer separation:',
        ],
        bulletPoints: [
          '1. Local Thread Safety (LLD): Multiple threads inside ONE JVM cannot violate an in-memory invariant (solved with synchronized, ReentrantLock, StampedLock, CAS). Fails across 2 pods!',
          '2. Distributed Correctness (HLD): Multiple service instances/regions cannot violate a business invariant despite retries, GC pauses, and network partitions (solved with DB constraints, idempotency keys, fencing tokens, consensus/Raft, reconciliation).',
          '3. Operational Reliability (SRE): The system meets its p99 latency and availability SLOs and degrades gracefully under overload (solved with timeouts, retries with full jitter, circuit breakers, load shedding, cells).',
        ],
        callout: {
          type: 'invariant',
          title: 'Golden Rule for SDE-3 Interviews',
          body: 'A ConcurrentHashMap does NOT make a multi-step business workflow atomic. A Redis lock with a TTL does NOT prove zero overselling. An Outbox table does NOT by itself guarantee exactly-once business effects — consumers must still be idempotent.',
        },
      },
      {
        stepNumber: 4,
        title: 'Time-Boxing: 45-Min HLD vs 90-Min Java Machine Coding',
        durationHint: '8 min read',
        instructorNarrative: [
          'In 45-minute HLD rounds, your biggest enemy is spending 20 minutes on requirements and leaving 5 minutes for deep dives. In 90-minute Indian Machine Coding rounds (Flipkart, Swiggy, PhonePe, Razorpay, Uber), your biggest enemy is over-engineering 25 classes and failing to compile or run tests at minute 85.',
        ],
        codeSnippet: {
          language: 'text',
          title: 'Exact Time-Boxed Execution Scripts',
          code: `=== 45-MINUTE HLD WHITEBOARD SCRIPT ===
[00 - 06 min] Scope, Linguistic Decomposition (Verbs/Nouns/Adjectives), Out-of-Scope
[06 - 11 min] Back-of-the-Envelope Math (only numbers that change the architecture!)
[11 - 25 min] API Contracts, DB Schema + Shard Key, End-to-End Write & Read Flows
[25 - 42 min] SDE-3 Deep Dives (2-3 bottlenecks: storage internals, contention, failover)
[42 - 45 min] Observability, SLOs, Cost/Trade-off Recap

=== 90-MINUTE JAVA MACHINE CODING SCRIPT ===
[00 - 10 min] Clarify requirements, state Threading Model Contract, list core invariants
[10 - 25 min] Package layout (model / strategy / repository / service) + clean interfaces
[25 - 65 min] Implement core logic + invariant guards + compile early & often
[65 - 80 min] Write Driver/Tests: Happy path + Boundary rejections + CountDownLatch race test
[80 - 90 min] Refactor rough edges, prepare to explain SOLID & handle requirement twist`,
        },
      },
    ],
    diagrams: [
      {
        id: 'playbook-flow',
        title: 'SDE-3 Blank-Page Decision Flow',
        caption: 'How to systematically derive architecture from an ambiguous 1-line prompt.',
        mermaid: `flowchart LR
  P[Ambiguous Prompt] --> LD[Linguistic Decomposition]
  LD --> V[Verbs -> APIs & Contracts]
  LD --> N[Nouns -> Entities & DB Ownership]
  LD --> A[Adjectives -> SLAs & Forces]
  V & N & A --> M[Capacity Math]
  M --> HLD[Justified v1 Architecture]
  HLD --> DD[SDE-3 Deep Dives: Storage, Contention, Failures]
  DD --> PB[Defend Trade-offs & Mutations]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Ambiguity & Scope',
        l4: 'Waits for interviewer to list requirements; jumps straight into drawing boxes.',
        l5: 'Proactively scopes 3 core verbs, declares NFRs/SLAs, states explicit out-of-scope items in 5 mins.',
        l6: 'Identifies hidden cross-team conflicts, regulatory/cost constraints, and aligns business risk to SLA.',
      },
      {
        dimension: 'Component Justification',
        l4: 'Adds Redis, Kafka, and Microservices by default ("for scalability").',
        l5: 'Every component traces back to a stated QPS, latency SLA, durability requirement, or failure mode.',
        l6: 'Evaluates simpler monolithic/SQL alternatives first and quantifies operational & migration cost.',
      },
      {
        dimension: 'Failure & Concurrency',
        l4: 'Designs only the happy path; mentions "use a lock" or "add retries" vaguely.',
        l5: 'Handles timeouts, idempotency keys, retries with full jitter, authoritative invariants, and race tests.',
        l6: 'Reasons about split-brain, zombie workers with fencing tokens, blast-radius cells, and reconciliation.',
      },
    ],
    handsOnLab: {
      title: 'Blank-Page Linguistic Decomposition Drill',
      objective: 'Practice turning an ambiguous 1-line prompt into a justified architecture spec in under 6 minutes.',
      starterPrompt: 'Open the Interview Simulator tab, start a 6-minute timer, and decompose: "Design a Multi-Tenant Webhook Delivery Platform for Razorpay handling 50M events/day." Fill Verbs, Nouns, Adjectives, and Invariants before checking the reference below.',
      verificationChecklist: [
        'Listed 3-4 crisp Verbs with HTTP/gRPC signatures and idempotency contracts',
        'Assigned Single Source of Truth ownership to every Noun',
        'Mapped each Adjective (durability, isolation, latency) to a concrete mechanism',
        'Explicitly refused to promise "exactly-once delivery" to an untrusted remote HTTP endpoint',
      ],
      files: [
        {
          filename: 'DecompositionExample.txt',
          language: 'text',
          description: 'Reference SDE-3 Linguistic Decomposition for a Razorpay-style Webhook Platform.',
          code: `PROMPT: Design a Multi-Tenant Webhook Delivery Platform (50M events/day)

1. VERBS (APIs & Correctness Contracts)
   - registerEndpoint(tenantId, url, events[], secret) -> endpointId
   - publishEvent(tenantId, eventId, eventType, payload) -> 202 Accepted (idempotent by eventId)
   - deliverWebhook(endpoint, event) -> AT-LEAST-ONCE with HMAC-SHA256 signature + eventId header
   - replayDeadLetters(tenantId, fromTs, toTs) -> async backfill

2. NOUNS (Single Source of Truth)
   - EndpointConfig (Postgres — Config Service owns writes)
   - DeliveryAttempt / AuditLog (Partitioned Postgres or Cassandra — Delivery Service owns writes)
   - PendingEvent (Kafka — Ingestion Service produces; Workers consume)

3. ADJECTIVES (Architectural Forces)
   - "50M events/day" (~600 avg, ~3k peak QPS) -> Kafka topic partitioned by tenantId/endpointId
   - "Slow merchant must not starve others" -> Per-tenant circuit breaker + bulkhead worker pools / tiered queues
   - "Reliable despite merchant downtime" -> Exponential backoff + full jitter (up to 24h) + DLQ + manual replay
   - "Tamper-proof" -> X-Webhook-Signature: HMAC_SHA256(secret, timestamp + "." + body)

4. NON-NEGOTIABLE INVARIANTS
   - Never claim exactly-once across external HTTP: receiver deduplicates on X-Event-Id.
   - An unhealthy endpoint (100% 5xx) trips its circuit breaker so retry workers stay healthy.`,
        },
      ],
    },
    quiz: [
      {
        id: 'pb-q1',
        question: 'In an SDE-3 HLD interview, when is it appropriate to add Apache Kafka to your architecture diagram?',
        options: [
          'Always — every modern microservices architecture should include Kafka.',
          'Only when a specific requirement (durable async decoupling, burst smoothing, replay, or fan-out) justifies its operational complexity.',
          'Whenever you need low-latency synchronous request-response between two services.',
          'Whenever you want to guarantee exactly-once business side effects across external APIs.',
        ],
        correctIndex: 1,
        explanation: 'Under the Justified Architecture Law, never draw unearned boxes. Kafka adds operational complexity and async eventual consistency; justify it via burst absorption, durable decoupling, or replayable event streams.',
      },
      {
        id: 'pb-q2',
        question: 'A candidate uses ConcurrentHashMap in Java to check if a seat is free and then reserve it in two separate calls (get() followed by put()). What is wrong?',
        options: [
          'ConcurrentHashMap is not thread-safe in Java 17.',
          'Individual thread-safe collection methods do not make a multi-step check-then-act business invariant atomic.',
          'ConcurrentHashMap uses a single global lock that causes deadlocks.',
          'Nothing is wrong; ConcurrentHashMap prevents all race conditions.',
        ],
        correctIndex: 1,
        explanation: 'A concurrent collection is not a concurrent workflow. Two threads can both observe the seat as free before either writes. You must use atomic compound operations (compute/putIfAbsent) or a proper lock boundary.',
      },
      {
        id: 'pb-q3',
        question: 'In a 45-minute HLD interview, what is the ideal time allocation for Requirements & Capacity Math combined?',
        options: [
          '20-25 minutes so every edge case is written down first.',
          '2 minutes — jump straight to drawing Kubernetes clusters.',
          '10-12 minutes total (~5-6m scope/SLAs, ~5m math) leaving 15m for core design and 18m for deep dives.',
          'Skip capacity math completely; interviewers never care about numbers.',
        ],
        correctIndex: 2,
        explanation: 'Spending 10-12 minutes on scope and math gives you concrete constraints while reserving ~18 minutes for the SDE-3 deep dives where L5/L6 signals are actually evaluated.',
      },
      {
        id: 'pb-q4',
        question: 'Why does a Redis distributed lock with a 10-second TTL NOT by itself guarantee zero double-booking in Ticketmaster?',
        options: [
          'Redis cannot store TTLs shorter than 60 seconds.',
          'If Worker A pauses (GC/network) past 10s, the lock expires, Worker B acquires it, and Worker A wakes up and writes stale state unless the authoritative DB enforces a constraint or fencing token.',
          'Redis is slower than PostgreSQL for key lookups.',
          'Redis locks only work inside a single JVM.',
        ],
        correctIndex: 1,
        explanation: 'A distributed lock is a coordination optimization, not a proof of correctness. The authoritative storage engine must enforce uniqueness or check a monotonically increasing fencing token.',
      },
    ],
    pushbacks: [
      {
        id: 'pb-p1',
        interviewerQuestion: 'You put Redis, Kafka, and 4 microservices on the board. Why can\'t I just build this with one PostgreSQL database and a monolith?',
        whatTripsSde2: 'Panicking or giving buzzword answers like "monoliths don\'t scale" or "microservices are best practice."',
        sde3ModelAnswer: 'Acknowledge the strength of a monolith + Postgres first! "If our peak write QPS is under 3,000 TPS and we do not need independent scaling or burst isolation, a modular monolith + single Postgres primary is objectively simpler and cheaper. Here, our math showed 40k peak writes/sec and a 100x flash-sale spike — that specific bottleneck is what forced the async queue and sharded store. If we reduce scope to 1k QPS, I would happily drop both."',
        mutationTwist: 'Re-design your last HLD solution assuming 10x LOWER traffic (500 QPS) — which boxes would you delete?',
      },
      {
        id: 'pb-p2',
        interviewerQuestion: 'Your Java machine coding solution compiles, but what happens if I deploy 3 replicas of your service behind a Load Balancer?',
        whatTripsSde2: 'Saying "my ReentrantLock makes it thread-safe so it works across replicas."',
        sde3ModelAnswer: 'Explicitly separate local thread safety from distributed correctness: "ReentrantLock only protects invariants within a single JVM heap. Across 3 replicas, we move the authoritative state and invariant check into a shared store — e.g., Postgres conditional UPDATE with version column (OCC) or SELECT FOR UPDATE — and partition/route traffic or use idempotency keys for retries."',
      },
    ],
  },
  {
    id: 'playbook-interview-tooling',
    number: 2,
    trackId: 'playbook',
    title: 'Interview Tooling Mastery: Diagramming, IDE & Local Docker Labs',
    subtitle: 'Exact tools, shortcuts, diagramming rules, and hands-on local environments used by candidates who clear 1 Cr+ loops.',
    difficulty: 'Foundation',
    estimatedMinutes: 20,
    companies: ['Google', 'Amazon', 'Uber', 'Flipkart', 'Swiggy', 'Atlassian'],
    tags: ['Excalidraw', 'Eraser.io', 'Mermaid', 'IntelliJ', 'Docker', 'k6'],
    oneLineTakeaway: 'Fumbling with whiteboard arrows or IDE imports burns 15 minutes of cognitive budget; pre-build muscle memory in Excalidraw, IntelliJ, and Docker.',
    learningObjectives: [
      'Master the 2-line box rule and numbered flow arrows in Excalidraw / Eraser.io',
      'Configure IntelliJ / VS Code for zero-friction 90-minute Java 17 Machine Coding',
      'Use local Docker containers (Postgres, Redis, Kafka) to observe real HLD failure modes hands-on',
      'Structure Mermaid diagrams for RFCs and spaced-retrieval review notes',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Whiteboard Diagramming: Excalidraw & Eraser.io Discipline',
        durationHint: '6 min read',
        instructorNarrative: [
          'Most Indian and global remote HLD rounds use Excalidraw, Eraser.io, Lucidchart, or Google Drawings. Messy diagrams with crossing arrows and 8-line paragraphs inside boxes confuse both you and the interviewer.',
          'Follow the System Design School Visual Standard: every box has at most 2 lines (Line 1: Component Role, Line 2: Tech Choice like "PostgreSQL 16"). Never put bullet lists inside boxes — put schemas and APIs in a clean side column.',
        ],
        bulletPoints: [
          'Excalidraw speed keys: 2 (Rectangle), 4 (Cylinder/DB), 5 (Arrow), 8 (Text), Ctrl/Cmd+D (Duplicate), Space+Drag (Pan).',
          'Color code strictly by role: Blue = Stateless App/Gateway, Green = Cache/Queue, Amber = Authoritative DB/Storage, Gray = External Client/3rd Party.',
          'Number every data-flow arrow (`1. POST /pay`, `2. TX: Order + Outbox`, `3. CDC -> Kafka`) so you can narrate write path vs read path cleanly.',
        ],
      },
      {
        stepNumber: 2,
        title: '90-Minute Java Machine Coding IDE Setup',
        durationHint: '6 min read',
        instructorNarrative: [
          'In Flipkart, Swiggy, PhonePe, Razorpay, and Uber Machine Coding rounds, you share your screen in your own IDE (IntelliJ IDEA or VS Code). Never start an interview with a broken JDK or missing JUnit setup.',
          'Keep a clean zero-dependency Java 17 workflow ready: pure standard library (`java.util.concurrent.*`) with a `Demo/TestRunner` class using assertions and `CountDownLatch` compiles in 0.5 seconds anywhere without waiting for Maven downloads.',
        ],
        codeSnippet: {
          language: 'text',
          title: 'Standard 4-Package Java Machine Coding Skeleton',
          code: `src/lld/<problem>/
  ├── model/        # Immutable Value Objects (Java records), Entities, Enums
  ├── strategy/     # Pluggable interfaces (PricingStrategy, EvictionPolicy, SplitStrategy)
  ├── repository/   # In-memory storage interfaces + ConcurrentHashMap implementations
  ├── service/      # Core business orchestration + concurrency invariant guards
  └── DemoTest.java # Self-contained test runner: Happy Path + Edge Cases + Multi-Thread Stress Test`,
        },
      },
      {
        stepNumber: 3,
        title: 'Hands-On HLD Learning with Local Docker Labs',
        durationHint: '8 min read',
        instructorNarrative: [
          'Reading about MVCC write skew or Redis Lua atomicity is passive. Running two `psql` terminals side-by-side and actually triggering a lost update vs `SELECT FOR UPDATE` cements the intuition permanently.',
        ],
        codeSnippet: {
          language: 'bash',
          title: 'Hands-On Docker Lab: Observe Real DB Locking & Redis Atomicity',
          code: `# 1. Start PostgreSQL 16 locally
docker run -d --name sde3-pg -e POSTGRES_PASSWORD=pass -p 5432:5432 postgres:16-alpine

# 2. Open TWO terminals and test Lost Update vs SELECT FOR UPDATE:
docker exec -it sde3-pg psql -U postgres
# Terminal A: BEGIN; SELECT seats_left FROM shows WHERE id=1 FOR UPDATE;
# Terminal B: BEGIN; SELECT seats_left FROM shows WHERE id=1 FOR UPDATE; -- blocks cleanly!

# 3. Start Redis 7 locally and test atomic Token Bucket Lua script:
docker run -d --name sde3-redis -p 6379:6379 redis:7-alpine
docker exec -it sde3-redis redis-cli INFO stats`,
        },
        callout: {
          type: 'tip',
          title: 'Use k6 to See Tail Latency (p99) With Your Own Eyes',
          body: 'Running `k6 run --vus 200 --duration 30s script.js` against a local Spring/Java server shows why p50 stays at 5ms while p99 explodes to 1200ms when a DB connection pool saturates. Mentioning real pool-saturation mechanics in interviews screams production SDE-3 experience.',
        },
      },
    ],
    diagrams: [
      {
        id: 'tooling-diagram-std',
        title: 'Clean 2-Line Box Diagram Standard',
        caption: 'Example of how your Excalidraw/Eraser whiteboard should look: clean left-to-right flow, numbered steps, zero clutter.',
        mermaid: `flowchart LR
  C[Client App] -->|1. HTTPS + IdemKey| GW[API Gateway<br/>Envoy / L7]
  GW -->|2. Route| SVC[Order Service<br/>Stateless Java]
  SVC -->|3. ACID TX + Outbox| DB[(Order DB<br/>PostgreSQL 16)]
  DB -.->|4. WAL CDC| K[[Event Bus<br/>Apache Kafka]]
  K -->|5. Async Consume| W[Notification Worker<br/>Idempotent]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Diagram Clarity',
        l4: 'Spaghetti arrows, unlabeled lines, walls of text inside boxes.',
        l5: 'Left-to-right flow, 2-line boxes (Role + Tech), numbered Write/Read paths.',
        l6: 'Evolves diagram cleanly from v1 baseline -> sharded scale -> failure-domain cells without erasing everything.',
      },
      {
        dimension: 'Machine Coding Velocity',
        l4: 'Spends 45 mins setting up Spring Boot / Maven, runs out of time before testing.',
        l5: 'Pure Java 17 clean packages, compiles by minute 35, runs concurrency stress tests by minute 75.',
        l6: 'Leaves clean extension hooks so mid-interview requirement pivots take <10 mins with zero regressions.',
      },
    ],
    handsOnLab: {
      title: 'Verify Your Local Java 17 + Diagramming Workflow',
      objective: 'Confirm your local JDK 17 compiler works cleanly with zero-dependency test runners.',
      starterPrompt: 'Run the command below in your terminal to confirm Java 17 is ready and practice the standard assert-based stress-test harness.',
      runCommand: 'java -version && javac -version',
      verificationChecklist: [
        'Java 17+ compiler (`javac`) works from terminal',
        'Excalidraw shortcuts (`R`, `A`, `T`, `Ctrl+D`) practiced for 5 minutes',
        'Understood the 4-package Java LLD skeleton',
      ],
      files: [
        {
          filename: 'ConcurrencyHarnessTemplate.java',
          language: 'java',
          description: 'Reusable CountDownLatch concurrency stress-test template for 90-minute machine coding interviews.',
          code: `import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyHarnessTemplate {
    public static void runRace(int threads, Runnable task) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await(); // All threads fire at the exact same instant!
                    task.run();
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
    }

    public static void main(String[] args) throws InterruptedException {
        AtomicInteger counter = new AtomicInteger(0);
        runRace(50, counter::incrementAndGet);
        if (counter.get() != 50) throw new AssertionError("Race failed!");
        System.out.println("PASS: 50 concurrent threads synchronized cleanly.");
    }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'tool-q1',
        question: 'Why does the concurrency test harness use TWO CountDownLatches (`ready` and `start`) instead of just submitting tasks to an ExecutorService?',
        options: [
          'ExecutorService does not run tasks in parallel without CountDownLatch.',
          'Without a starting gate (`start.await()`), early threads often finish before later threads even start, failing to create true simultaneous contention.',
          'CountDownLatch prevents Java garbage collection during tests.',
          'It is required by JUnit 5.',
        ],
        correctIndex: 1,
        explanation: 'A ready + start barrier forces all 50 threads to park at the starting line and release simultaneously, maximizing the probability of exposing race conditions.',
      },
      {
        id: 'tool-q2',
        question: 'In a 90-minute Java machine coding interview, why is pure Java (JDK standard library) usually better than bootstrapping Spring Boot + JPA?',
        options: [
          'Spring Boot is forbidden in all companies.',
          'Zero boilerplate/dependency delays; you focus 100% of your 90 minutes on domain modeling, SOLID, concurrency invariants, and runnable tests.',
          'Pure Java is always faster to write HTTP controllers in.',
          'Spring Boot does not support ReentrantLock.',
        ],
        correctIndex: 1,
        explanation: 'Machine coding evaluators grade C-T-S-E (Clean design, Thread-safety, State invariants, Extensibility). Pure Java 17 lets you compile and run stress tests in milliseconds.',
      },
      {
        id: 'tool-q3',
        question: 'What is the "2-line box rule" for HLD whiteboard diagrams?',
        options: [
          'Your entire architecture can only have 2 rows of boxes.',
          'Each box contains only its Component Role and Tech Choice (2 lines max), keeping schemas and details in clean side notes.',
          'Every arrow must have 2 bends.',
          'You should only draw 2 boxes per 10 minutes.',
        ],
        correctIndex: 1,
        explanation: 'Keeping boxes terse ("Order DB / PostgreSQL 16") makes the diagram immediately scannable by the interviewer while you narrate deeper details.',
      },
    ],
    pushbacks: [
      {
        id: 'tool-p1',
        interviewerQuestion: 'You wrote a custom main() test runner instead of JUnit. How would you test this in production?',
        whatTripsSde2: 'Saying "I just always run main() and check System.out.println."',
        sde3ModelAnswer: '"For the 90-minute machine coding environment I used deterministic assertions and a CountDownLatch harness with zero external dependency setup. In production, I would structure these as JUnit 5 parameterized tests with Mockito for external ports/repositories, plus Testcontainers for real Postgres/Redis integration tests in CI."',
      },
    ],
  },
  {
    id: 'playbook-security-privacy',
    number: 3,
    trackId: 'playbook',
    title: 'Security, AuthN/AuthZ & Data Privacy in SDE-3 HLD',
    subtitle: 'OAuth2/OIDC, JWT vs Opaque tokens, mTLS, KMS Envelope Encryption, PII Tokenization & India RBI Data Localization.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 30,
    companies: ['Stripe', 'Razorpay', 'PhonePe', 'Google', 'Atlassian', 'Rippling', 'Coinbase'],
    tags: ['OAuth2', 'JWT', 'mTLS', 'KMS', 'Envelope Encryption', 'RBI Localization', 'PII'],
    oneLineTakeaway: 'Mentioning short-lived JWTs + refresh rotation, mTLS for service-to-service, KMS envelope encryption, and PII vaults turns a good HLD into a 1 Cr+ production-ready HLD.',
    learningObjectives: [
      'Choose between Stateless JWTs and Stateful Opaque Tokens (and solve JWT revocation)',
      'Design KMS Envelope Encryption (DEK + KEK) for zero-downtime key rotation',
      'Architect PII Tokenization / Vaults and India RBI Data Localization (payments data in India)',
      'Defend APIs against replay attacks, SSRF, BOLA/IDOR, and credential stuffing',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'AuthN at Scale: JWT vs Opaque Session Tokens',
        durationHint: '8 min read',
        instructorNarrative: [
          'In high-QPS systems, how should the API Gateway authenticate 100k req/sec without turning the Auth DB into a single point of failure?',
          'Stateless JWTs (signed with RS256/EdDSA) let the API Gateway verify signatures locally in ~50 microseconds using cached JWKS public keys — zero network hop! The catch? You cannot instantly revoke a stateless JWT before its `exp` claim.',
          'The SDE-3 production pattern: use short-lived JWT access tokens (5–15 min TTL) paired with rotating, revocable Refresh Tokens stored in Redis/DB — OR for high-security fintech (Razorpay/Stripe), keep a small Redis denylist (`jti`) of revoked tokens with TTL = remaining token lifetime.',
        ],
        table: {
          headers: ['Property', 'Stateless JWT (RS256)', 'Opaque Token (Redis Session)'],
          rows: [
            ['Gateway Validation', 'Local CPU signature verify (0 network hops)', '1 Redis/Auth lookup per request'],
            ['Instant Revocation', 'Hard (needs short TTL or Redis jti denylist)', 'Instant (DEL session_id in Redis)'],
            ['Payload Size', 'Larger (500B - 2KB in every header)', 'Tiny (32-byte random ID)'],
            ['Best Fit', 'High-QPS consumer/API gateways + short TTL', 'Banking/Admin portals needing instant kill-switch'],
          ],
        },
      },
      {
        stepNumber: 2,
        title: 'Service-to-Service Trust: mTLS & Zero-Trust Mesh',
        durationHint: '5 min read',
        instructorNarrative: [
          'Perimeter firewalls are not enough at SDE-3 scale. Inside your VPC, services authenticate each other with mutual TLS (mTLS) — both client and server present short-lived X.509 certificates (e.g., SPIFFE/SPIRE via Envoy/Istio sidecar) rotated automatically every few hours.',
          'For external webhooks (Razorpay -> Merchant), sign every payload with HMAC-SHA256 over `timestamp + "." + rawBody` and reject timestamps older than 5 minutes to defeat replay attacks.',
        ],
      },
      {
        stepNumber: 3,
        title: 'KMS Envelope Encryption & PII Tokenization Vault',
        durationHint: '9 min read',
        instructorNarrative: [
          'Never encrypt 100M database rows directly by calling AWS KMS per row — KMS has strict API rate limits (~5k-30k req/s) and adds 5-15ms network latency.',
          'Instead, use Envelope Encryption: generate a local Data Encryption Key (DEK, AES-256-GCM) to encrypt your data locally in microseconds. Encrypt the DEK itself with a Master Key (KEK) inside KMS, and store the encrypted DEK alongside the ciphertext (or cached in memory per tenant for 5 minutes). Key rotation only re-wraps DEKs, not petabytes of data!',
        ],
        callout: {
          type: 'company',
          title: 'India Fintech Signal (Razorpay / PhonePe / Cred / Stripe)',
          body: 'Under RBI Payment Data Localization guidelines, all Indian payment system data must be stored strictly inside India regions (e.g., ap-south-1 Mumbai + ap-south-2 Hyderabad for DR). Isolate PAN/Aadhaar/Card numbers into a separate PCI-DSS Tokenization Vault so core microservices only ever see opaque tokens (`tok_9x81a`), shrinking your audit blast radius by 95%.',
        },
      },
      {
        stepNumber: 4,
        title: 'Top API Security Defenses to Mention Proactively',
        durationHint: '5 min read',
        instructorNarrative: [
          'Drop these 4 defenses naturally when discussing APIs and Webhooks:',
        ],
        bulletPoints: [
          'BOLA / IDOR Prevention: Never trust `user_id` in the request body; derive actor identity from the verified token and enforce row-level ownership (`WHERE order_id = ? AND tenant_id = ?`).',
          'SSRF Defense on Webhooks/Crawlers: Resolve DNS and block private RFC1918/link-local IPs (`10.0.0.0/8`, `169.254.169.254` cloud metadata!) at the egress proxy, not just string regexes.',
          'Rate Limiting by Identity + IP: Protect login/OTP endpoints against credential stuffing and SMS pumping.',
          'Audit Logs: Append-only, tamper-evident log of every privilege escalation, key rotation, and financial mutation.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'sec-envelope',
        title: 'KMS Envelope Encryption Write & Read Flow',
        caption: 'High-throughput encryption without hitting KMS API rate limits.',
        mermaid: `sequenceDiagram
  participant App as Payment Service
  participant KMS as Cloud KMS (HSM)
  participant DB as Encrypted DB
  App->>KMS: GenerateDataKey(KEK_id)
  KMS-->>App: Plaintext DEK + Encrypted DEK
  Note over App: Encrypt PII locally with AES-256-GCM (microseconds)
  Note over App: Zeroize Plaintext DEK from RAM
  App->>DB: Store {ciphertext, encrypted_DEK, KEK_version}`,
      },
    ],
    depthLadder: [
      {
        dimension: 'AuthN / AuthZ',
        l4: 'Says "we use JWT and HTTPS" with no detail on revocation or authorization.',
        l5: 'Short-lived JWT + rotating refresh tokens, gateway JWKS verification, tenant-scoped AuthZ checks.',
        l6: 'Designs ReBAC/Zanzibar authorization, mTLS SPIFFE workload identity, and zero-trust blast-radius isolation.',
      },
      {
        dimension: 'Data Protection',
        l4: 'Says "encrypt the database at rest."',
        l5: 'Envelope encryption (DEK/KEK via KMS), separate PII/PCI tokenization vault, HMAC webhook replay defense.',
        l6: 'Regional data residency routing (RBI/GDPR), cryptographic tenant key isolation (BYOK), and zero-downtime key rotation.',
      },
    ],
    handsOnLab: {
      title: 'Implement HMAC-SHA256 Webhook Signer & Replay Guard in Java 17',
      objective: 'Write a constant-time HMAC signature verifier that blocks both tampering and replay attacks.',
      starterPrompt: 'Implement sign(secret, timestamp, body) and verify(...) using Mac.getInstance("HmacSHA256") and MessageDigest.isEqual (constant-time comparison to avoid timing attacks).',
      verificationChecklist: [
        'Uses constant-time comparison (`MessageDigest.isEqual`) instead of `String.equals`',
        'Rejects timestamps older than 5 minutes (replay attack protection)',
        'Signs `timestamp + "." + body` so attackers cannot swap timestamps',
      ],
      files: [
        {
          filename: 'WebhookSecurityVerifier.java',
          language: 'java',
          description: 'Production-grade HMAC-SHA256 webhook signer and constant-time replay-safe verifier.',
          code: `import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

public class WebhookSecurityVerifier {
    private static final long MAX_SKEW_SECONDS = 300; // 5-minute replay window

    public static String sign(String secret, long epochSec, String rawBody) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] digest = mac.doFinal((epochSec + "." + rawBody).getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }

    public static boolean verify(String secret, long epochSec, String rawBody, String headerSig) throws Exception {
        long now = Instant.now().getEpochSecond();
        if (Math.abs(now - epochSec) > MAX_SKEW_SECONDS) {
            return false; // Replay attack or stale clock
        }
        String expected = sign(secret, epochSec, rawBody);
        // Constant-time comparison prevents timing side-channel attacks!
        return MessageDigest.isEqual(
            expected.getBytes(StandardCharsets.UTF_8),
            headerSig.getBytes(StandardCharsets.UTF_8)
        );
    }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'sec-q1',
        question: 'Why must webhook signature verification use `MessageDigest.isEqual()` instead of `expected.equals(provided)`?',
        options: [
          'String.equals is case-insensitive.',
          'String.equals short-circuits on the first mismatched byte, leaking timing information that enables byte-by-byte timing attacks.',
          'MessageDigest.isEqual is 10x faster.',
          'String.equals does not support UTF-8.',
        ],
        correctIndex: 1,
        explanation: 'Constant-time comparison inspects every byte regardless of where a mismatch occurs, eliminating timing side-channel leaks.',
      },
      {
        id: 'sec-q2',
        question: 'Why do production systems use KMS Envelope Encryption instead of calling KMS Encrypt() for every database record?',
        options: [
          'KMS cannot encrypt JSON strings.',
          'KMS has API rate limits and network latency; local AES-GCM encryption with a KMS-wrapped DEK scales to millions of ops/sec and enables fast key rotation.',
          'Envelope encryption does not require a master key.',
          'AES-256 is weaker inside KMS.',
        ],
        correctIndex: 1,
        explanation: 'Envelope encryption keeps heavy symmetric crypto local in CPU hardware (AES-NI) while keeping the root KEK safely inside the KMS HSM.',
      },
      {
        id: 'sec-q3',
        question: 'How do you prevent SSRF when your Webhook Delivery Service sends HTTP POSTs to merchant-configured URLs?',
        options: [
          'Check if the URL string starts with "https://" and does not contain "localhost".',
          'Resolve DNS at the egress proxy right before connecting and block all private/loopback/link-local IP ranges (including 169.254.169.254) to prevent DNS rebinding.',
          'Disable TLS certificate validation.',
          'Allow any URL as long as the merchant is authenticated.',
        ],
        correctIndex: 1,
        explanation: 'String checks are trivially bypassed via DNS rebinding or alternate IP encodings. You must validate the resolved IP at the socket/egress proxy layer.',
      },
    ],
    pushbacks: [
      {
        id: 'sec-p1',
        interviewerQuestion: 'An executive\'s laptop was stolen. You use stateless JWTs with a 1-hour expiry. How do you kick them out immediately?',
        whatTripsSde2: 'Saying "we wait 1 hour for the JWT to expire" or "rotate the global signing key" (which logs out all 50M users!).',
        sde3ModelAnswer: '"First, keep access JWT TTL short (5-10 min) with revocable refresh tokens. Second, maintain a lightweight Redis denylist keyed by `jti` (token ID) or `user_id:min_iat` (invalidate all tokens issued before timestamp T) with TTL equal to max token lifetime. The gateway checks this tiny in-memory/Redis bloom+set only for revoked IDs, giving instant revocation without stateful sessions for all 50M users."',
      },
    ],
  },
  {
    id: 'playbook-migrations-rfcs',
    number: 4,
    trackId: 'playbook',
    title: 'Zero-Downtime Migrations, RFCs & Architecture Evolution',
    subtitle: 'How Staff/SDE-3 engineers migrate live databases, split monoliths, and cut over traffic with zero data loss or downtime.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 25,
    companies: ['Google', 'Stripe', 'Uber', 'Atlassian', 'Flipkart', 'Razorpay', 'Rippling'],
    tags: ['Migrations', 'Expand-Contract', 'Dual-Write', 'Shadow Reads', 'RFC', 'Canary'],
    oneLineTakeaway: 'Anyone can design a greenfield system; 1 Cr+ SDE-3s prove they can migrate a live 10k-TPS database with zero downtime and a safe rollback plan.',
    learningObjectives: [
      'Execute the 6-phase Zero-Downtime Data Migration playbook (Dual-Write -> Backfill -> Shadow Read -> Parity Audit -> Canary Cutover -> Cleanup)',
      'Apply Expand-and-Contract schema migrations without locking hot Postgres/MySQL tables',
      'Identify the exact point of no return where rollback becomes unsafe',
      'Structure an executive-ready Engineering RFC / ADR',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why "Stop the World and Migrate" Gets You Rejected at SDE-3',
        durationHint: '5 min read',
        instructorNarrative: [
          'A classic L5/L6 follow-up question in Amazon, Stripe, Uber, and Flipkart interviews is: "Great, you designed the sharded v2 system. Now we have 200M live users on a single Postgres v1 DB taking 5k writes/sec. How do you migrate with zero downtime?"',
          'Taking a maintenance window on a payment gateway or ride-hailing app is unacceptable. You must migrate online while both old and new systems stay consistent.',
        ],
      },
      {
        stepNumber: 2,
        title: 'The 6-Phase Online Migration Playbook',
        durationHint: '10 min read',
        instructorNarrative: [
          'Memorize this battle-tested sequence (used by Stripe, GitHub, and Shopify for massive live DB migrations):',
        ],
        bulletPoints: [
          'Phase 1 — Provision & Dual-Write (or CDC): Keep Old DB as Source of Truth (SoT). Write new mutations to Old DB and asynchronously stream to New DB via CDC (Debezium reading WAL) or idempotent dual-write.',
          'Phase 2 — Throttled Historical Backfill: Run a rate-limited, resumable cursor worker copying historical rows from Old DB -> New DB using `INSERT ... ON CONFLICT DO NOTHING` (never overwrite newer live writes!).',
          'Phase 3 — Dark Launch / Shadow Reads: On a % of live reads, read from Old DB (serve to user) AND asynchronously read from New DB in the background, logging any diff metrics.',
          'Phase 4 — Continuous Parity Reconciliation: Fix every bug uncovered by shadow-read diffs until parity is 99.9999% over 48+ hours.',
          'Phase 5 — Canary Read & Write Cutover: Flip reads to New DB (1% -> 10% -> 50% -> 100%). Then flip Write SoT to New DB with a brief write-fence/drain, and enable REVERSE CDC (New DB -> Old DB) so rollback stays safe!',
          'Phase 6 — Bake & Contract: After 1-2 weeks of clean SLOs, stop reverse sync and decommission Old DB.',
        ],
        callout: {
          type: 'invariant',
          title: 'The Reverse-Sync Trick for Safe Rollback',
          body: 'Once you flip writes to New DB, rolling back to Old DB would lose all writes made after cutover — UNLESS you run Reverse CDC (New DB -> Old DB) during the bake window! Saying this in an interview is an immediate L6+ signal.',
        },
      },
      {
        stepNumber: 3,
        title: 'Expand-and-Contract for Zero-Lock Schema Changes',
        durationHint: '5 min read',
        instructorNarrative: [
          'Never run `ALTER TABLE orders RENAME COLUMN amount TO amount_paise` directly on a live table — old app pods running during a rolling deploy will immediately crash with `column does not exist`, and table rewrites take an `ACCESS EXCLUSIVE` lock!',
          'Use Expand-and-Contract: (1) Expand: add nullable `amount_paise` column + create index `CONCURRENTLY`. (2) Dual-write both columns in app code + backfill nulls. (3) Switch reads to `amount_paise`. (4) Contract: drop old column in a later release after zero pods reference it.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'mig-phases',
        title: '6-Phase Zero-Downtime Live Database Migration',
        caption: 'Using CDC + Shadow Reads + Reverse-CDC keeps rollback 100% safe.',
        mermaid: `flowchart LR
  P1[1. Old DB SoT<br/>+ CDC to New DB] --> P2[2. Throttled<br/>Backfill]
  P2 --> P3[3. Shadow Reads<br/>& Diff Logging]
  P3 --> P4[4. 99.999% Parity<br/>Verified]
  P4 --> P5[5. Flip Reads &<br/>Write SoT + Reverse CDC]
  P5 --> P6[6. Bake 14d &<br/>Decommission Old]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Migration Plan',
        l4: 'Proposes a 2-hour weekend maintenance window with pg_dump/pg_restore.',
        l5: 'Uses dual-write/CDC, throttled backfill, shadow reads, and canary cutover.',
        l6: 'Designs reverse-CDC for safe post-cutover rollback, identifies backfill race conditions, and sets automated parity abort gates.',
      },
    ],
    handsOnLab: {
      title: 'Author a 1-Page Migration RFC',
      objective: 'Write a crisp Staff-level RFC for migrating a single-DB Booking service to a sharded store.',
      starterPrompt: 'Review the RFC template below and fill in the exact parity metric and rollback abort condition for a live Ticketing database.',
      verificationChecklist: [
        'Explicit Goals & Non-Goals defined',
        'At least 2 rejected alternatives with trade-offs',
        'Backfill race condition (`ON CONFLICT DO NOTHING` / version check) addressed',
        'Reverse-CDC rollback window defined',
      ],
      files: [
        {
          filename: 'MigrationRFC_Template.md',
          language: 'text',
          description: 'Staff-level RFC structure for zero-downtime architecture evolution.',
          code: `# RFC-042: Zero-Downtime Sharding of Bookings DB

1. Context & Measurable Goals
   - Current single Postgres primary hits 85% CPU at 6k peak TPS.
   - Goal: Migrate to 8 hash-sharded Postgres primaries (shard_key = show_id) with 0s downtime & 0 lost bookings.

2. Non-Goals
   - Cross-show analytical reporting (remains on async ClickHouse replica).

3. Rejected Alternatives
   - Vertical scaling only: hits single-node IOPS ceiling in 6 months.
   - Offline pg_dump cutover: violates 99.99% availability SLA.

4. 6-Phase Cutover Plan
   - Expand -> Debezium CDC -> Throttled Backfill (version-guarded upsert)
   - Shadow Reads (10% traffic, alert if mismatch > 0.0001%)
   - Canary Read Flip -> Write Fence (500ms) -> Write Flip + Reverse CDC

5. Rollback & Point of No Return
   - Rollback safe for 7 days via Reverse CDC.
   - Automated abort if p99 latency > 150ms or parity diff > 0.`,
        },
      ],
    },
    quiz: [
      {
        id: 'mig-q1',
        question: 'During an online backfill from Old DB to New DB while live traffic is dual-writing, how do you prevent a stale backfill row from overwriting a newer live update?',
        options: [
          'Run the backfill faster than live traffic.',
          'Use conditional upserts (`INSERT ... ON CONFLICT DO NOTHING` or `WHERE new.updated_version < incoming.version`).',
          'Lock the entire Old DB table during the backfill.',
          'Delete New DB rows before inserting.',
        ],
        correctIndex: 1,
        explanation: 'A live write may have already updated a row in New DB. Conditional version-guarded upserts ensure historical backfill never clobbers fresher state.',
      },
      {
        id: 'mig-q2',
        question: 'What makes rolling back to the Old DB SAFE even 2 hours after flipping live writes to the New DB?',
        options: [
          'Taking a snapshot before cutover.',
          'Running Reverse CDC (New DB -> Old DB) during the post-cutover bake window.',
          'Keeping the old DNS record in cache.',
          'Disabling foreign keys.',
        ],
        correctIndex: 1,
        explanation: 'A pre-cutover snapshot loses all 2 hours of new writes. Reverse CDC continuously mirrors post-cutover writes back to Old DB so you can fail back without data loss.',
      },
      {
        id: 'mig-q3',
        question: 'Why must you use `CREATE INDEX CONCURRENTLY` in PostgreSQL during a live migration?',
        options: [
          'It creates smaller indexes.',
          'Standard `CREATE INDEX` acquires a SHARE lock blocking all INSERT/UPDATE/DELETE writes until the index finishes building.',
          'It automatically shards the table.',
          'It bypasses the WAL.',
        ],
        correctIndex: 1,
        explanation: 'Standard index creation blocks writes on hot production tables for minutes or hours, causing a full outage.',
      },
    ],
    pushbacks: [
      {
        id: 'mig-p1',
        interviewerQuestion: 'Your shadow reads show 0.05% mismatches between Old DB and New DB. Do you cut over?',
        whatTripsSde2: 'Saying "0.05% is tiny, 99.95% is good enough, let\'s cut over."',
        sde3ModelAnswer: '"Never cut over with unexplained mismatches. First classify them: are they transient replication-lag diffs (expected because CDC is async by ~100ms) or true data corruption/logic bugs? Re-check mismatched keys after 5 seconds. If permanent diffs > 0, halt cutover, fix the root cause, and re-run reconciliation."',
      },
    ],
  },
  {
    id: 'playbook-sre-finops',
    number: 5,
    trackId: 'playbook',
    title: 'Production SRE, Blast Radius & FinOps Cost Math',
    subtitle: 'SLIs/SLOs, Cell Architecture, Shuffle Sharding, Retry Storms + Full Jitter, Hedged Requests, and Cloud Cost Trade-offs.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 30,
    companies: ['Google', 'Amazon', 'Uber', 'Databricks', 'Atlassian', 'Stripe'],
    tags: ['SRE', 'SLO', 'Cell Architecture', 'Shuffle Sharding', 'Jitter', 'Hedged Requests', 'FinOps'],
    oneLineTakeaway: 'Resilience is not "add more replicas" — it is containing blast radius with cells/bulkheads, preventing retry storms with full jitter, and pricing every extra nine of availability.',
    learningObjectives: [
      'Design SLIs, SLOs, and Error Budgets tied to user outcomes',
      'Eliminate retry storms using Exponential Backoff + Full Jitter + Retry Budgets',
      'Contain blast radius using Bulkheads, Cell-Based Architecture, and Shuffle Sharding',
      'Slash p99.9 tail latency with Google SRE Hedged Requests and reason about cloud FinOps',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why Retries Cause Outages (And How Full Jitter + Budgets Fix Them)',
        durationHint: '7 min read',
        instructorNarrative: [
          'Imagine a downstream DB slows down and 20% of requests time out. If 10,000 clients immediately retry 3 times, your struggling DB suddenly gets 40,000 QPS — pushing it from degraded to 100% dead! Even fixed exponential backoff (`1s, 2s, 4s`) synchronizes all clients into periodic thundering waves.',
          'The SDE-3 fix has 3 parts: (1) Exponential Backoff with Full Jitter: `sleep = random(0, min(cap, base * 2^attempt))`. (2) Retry Budgets (Google SRE): cap retries at <=10% of total outbound requests per client. (3) Retry ONLY at one layer (avoid 3x retries at Gateway * 3x at Service A * 3x at Service B = 27x amplification!).',
        ],
        callout: {
          type: 'math',
          title: 'The Retry Amplification Trap',
          body: '3 layers in a call chain each retrying 3 times = 4 * 4 * 4 = 64x traffic multiplier on the leaf database during a brownout! Propagate gRPC deadlines end-to-end and cancel downstream work when the caller deadline expires.',
        },
      },
      {
        stepNumber: 2,
        title: 'Blast Radius Containment: Bulkheads, Cells & Shuffle Sharding',
        durationHint: '8 min read',
        instructorNarrative: [
          'Even if a bug or poison-pill tenant crashes a service, how do you stop 100% of customers from going down?',
        ],
        bulletPoints: [
          'Bulkhead Pattern: Isolate thread pools and DB connection pools per downstream dependency or tenant tier so a slow SMS gateway cannot exhaust threads needed for Payments.',
          'Cell-Based Architecture (AWS / Slack): Partition users into independent self-contained cells (e.g., 20 cells of 5% traffic each) with a thin stateless Cell Router at the edge. A bad deploy or DB meltdown in Cell 3 affects at most 5% of users.',
          'Shuffle Sharding (AWS Route53 / SQS): Instead of assigning Tenant A and Tenant B to the same dedicated shard, give each tenant a random subset of 2 workers out of 8. With 8 workers (C(8,2) = 28 combinations), a poison-pill tenant has only a 1/28 (3.5%) chance of taking out both of another tenant\'s workers!',
        ],
      },
      {
        stepNumber: 3,
        title: 'Taming Tail Latency (p99.9) & Cloud FinOps Math',
        durationHint: '8 min read',
        instructorNarrative: [
          'In scatter-gather systems (fanning out to 50 shards), if each shard has a 1% chance of being slow, the probability that at least one shard is slow is `1 - 0.99^50 = 39.5%`! That is "The Tail at Scale" (Jeff Dean, Google).',
          'Defense: Hedged Requests — if the primary replica hasn\'t responded within the p95 latency (say 15ms), fire a duplicate idempotent read to a secondary replica and take whichever finishes first. This adds only ~5% extra load while slashing p99.9 latency by 50–80%.',
          'FinOps Signal: Every extra "9" of availability (99.9% -> 99.99% -> 99.999%) roughly 2x–5x\'s infrastructure cost. Cross-AZ data transfer on AWS costs ~$0.01/GB each way ($0.02/GB round-trip) — at 10 GB/s cross-AZ chatter, that is ~$500k/month! Mentioning AZ-local routing and storage tiering (NVMe -> S3 Standard -> Glacier) is a huge Staff differentiator.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'sre-cells',
        title: 'Cell-Based Architecture & Blast Radius Containment',
        caption: 'Independent cells cap any failure or bad canary deploy to a small % of traffic.',
        mermaid: `flowchart TD
  U[Global Users] --> R[Thin Stateless Cell Router<br/>Hash tenant_id -> Cell]
  R --> C1[Cell 1: 5% Users<br/>App + Cache + DB]
  R --> C2[Cell 2: 5% Users<br/>App + Cache + DB]
  R --> C3[Cell N: 5% Users<br/>App + Cache + DB]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Overload & Retries',
        l4: 'Adds 3 immediate retries and a generic load balancer.',
        l5: 'Exponential backoff + full jitter, circuit breaker, load shedding on p99 spike, deadline propagation.',
        l6: 'Retry budgets (<=10%), single-layer retry policy, priority-based load shedding, hedged reads for tail latency.',
      },
      {
        dimension: 'Cost & Blast Radius',
        l4: 'Proposes multi-region active-active everywhere ("zero SPOFs").',
        l5: 'Matches redundancy to business SLO & RPO/RTO; isolates dependencies via bulkheads.',
        l6: 'Cell architecture + shuffle sharding, AZ-local routing to cut egress bills, quantifies $/9 of availability.',
      },
    ],
    handsOnLab: {
      title: 'Implement Exponential Backoff with Full Jitter + Retry Budget',
      objective: 'Write a production-safe retry policy in Java 17 that prevents thundering herds and retry storms.',
      starterPrompt: 'Implement nextDelayMillis(attempt) using ThreadLocalRandom for full jitter, capped at maxDelayMs.',
      verificationChecklist: [
        'Uses `random(0, min(cap, base * 2^attempt))` full jitter formula',
        'Guards against integer overflow on large attempt counts',
        'Enforces a token-bucket retry budget so retries never exceed 10% of total traffic',
      ],
      files: [
        {
          filename: 'FullJitterRetryPolicy.java',
          language: 'java',
          description: 'AWS-recommended Full Jitter backoff + Google SRE Retry Budget.',
          code: `import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

public class FullJitterRetryPolicy {
    private final long baseMs;
    private final long capMs;
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong totalRetries = new AtomicLong(0);

    public FullJitterRetryPolicy(long baseMs, long capMs) {
        this.baseMs = baseMs;
        this.capMs = capMs;
    }

    public void recordRequest() {
        totalRequests.incrementAndGet();
    }

    public boolean allowRetry() {
        long reqs = Math.max(1, totalRequests.get());
        long retries = totalRetries.get();
        // Enforce 10% retry budget
        if ((double) retries / reqs >= 0.10) {
            return false;
        }
        totalRetries.incrementAndGet();
        return true;
    }

    public long nextDelayMillis(int attempt) {
        int clamped = Math.min(attempt, 20);
        long exp = Math.min(capMs, baseMs * (1L << clamped));
        return ThreadLocalRandom.current().nextLong(0, exp + 1);
    }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'sre-q1',
        question: 'In a scatter-gather query hitting 100 shards where each shard has a 1% chance of slow tail latency, what is the approximate probability the overall request is slow?',
        options: ['1%', '10%', '~63% (1 - 0.99^100)', '0.01%'],
        correctIndex: 2,
        explanation: 'At scale, tail latencies compound exponentially across fan-out calls: 1 - 0.99^100 ≈ 63.4%. That is why hedged requests and bounded fan-out are critical.',
      },
      {
        id: 'sre-q2',
        question: 'Why does Full Jitter outperform plain Exponential Backoff during a brief outage?',
        options: [
          'It retries fewer times.',
          'It spreads retry attempts uniformly across time instead of synchronizing thousands of clients into periodic thundering spikes.',
          'It guarantees the server will recover in 1 second.',
          'It uses less memory on the client.',
        ],
        correctIndex: 1,
        explanation: 'Without jitter, all clients that failed at t=0 retry together at t=1s, t=3s, t=7s — creating synchronized waves that keep knocking the server back down.',
      },
      {
        id: 'sre-q3',
        question: 'What problem does Shuffle Sharding solve better than standard Tenant Sharding?',
        options: [
          'SQL join performance.',
          'Noisy-neighbor / poison-pill blast radius: assigning each tenant a unique random subset of workers drastically lowers the chance two tenants share all workers.',
          'Cross-region replication lag.',
          'TLS certificate rotation.',
        ],
        correctIndex: 1,
        explanation: 'With 8 workers and 2 workers per tenant, there are C(8,2)=28 virtual shards. A bad tenant crashing its 2 workers has minimal overlap with other tenants.',
      },
    ],
    pushbacks: [
      {
        id: 'sre-p1',
        interviewerQuestion: 'Can you use Hedged Requests for POST /payments/charge to improve p99 latency?',
        whatTripsSde2: 'Saying "yes, as long as we retry fast."',
        sde3ModelAnswer: '"NO — hedged requests are safe for idempotent read-only operations (or strictly idempotent writes with zero side-effect cost). Firing duplicate payment charges to a bank gateway creates unnecessary load, race conditions, and potential double-charge risk on non-idempotent banks. Use hedged requests on read replicas, search shards, or storage chunk reads."',
      },
    ],
  },
];

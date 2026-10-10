# HLD + LLD Interview Curriculum: L4 to L6+

**A practical, college-style, zero-additional-spend curriculum for a Java engineer**  
**Primary target:** L5-equivalent senior interviews  
**Extension:** L6+ architectural depth  
**Duration:** 22 weeks, arranged as four modular sprints  
**Cost:** INR 0 additional spend, assuming continued access to your existing Concept & Coding by Shrayansh YouTube membership

> L4/L5/L6 labels vary by company. Treat these as approximate skill bands, not exact cross-company equivalents. Completing this curriculum does not guarantee a level; the exit tests measure the skills it is designed to develop.

---

## 0. How to use this curriculum

This document is a study sequence, not a catalogue to binge. Follow one primary explanation, attempt the problem independently, compare against a solution, and then retrieve the design later without notes.

### Resource roles

- **Primary LLD videos:** your existing Concept & Coding by Shrayansh membership. Search that channel for the named concepts/problems in each week. If a particular lesson is unavailable to your membership, use the free alternatives below.
- **LLD syllabus and accessible worked examples:** [AlgoMaster LLD roadmap](https://algomaster.io/learn/lld/course-roadmap).
- **LLD interview process and concurrency concepts:** [Hello Interview LLD](https://www.hellointerview.com/learn/low-level-design/in-a-hurry/introduction) and [Concurrency](https://www.hellointerview.com/learn/low-level-design/concurrency/intro).
- **LLD pattern reference:** [Refactoring.Guru](https://refactoring.guru/design-patterns), [Java Design Patterns](https://github.com/iluwatar/java-design-patterns).
- **LLD Java solutions to compare:** [Awesome Low Level Design](https://github.com/ashishps1/awesome-low-level-design).
- **Primary HLD problem bank:** [System Design School problems](https://systemdesignschool.io/problems) and [primer](https://systemdesignschool.io/primer). Use publicly accessible written solutions; do not assume every course or interactive feature is free.
- **HLD interview method and second solution:** [Hello Interview System Design](https://www.hellointerview.com/learn/system-design/in-a-hurry/introduction).
- **Free interactive HLD lessons:** [Free System Design](https://freesystemdesign.com/).
- **Quick reference:** [System Design Primer](https://github.com/donnemartin/system-design-primer) and [ByteByteGo System Design 101](https://github.com/ByteByteGoHq/system-design-101).
- **Deep technical explanations:** public videos from [Jordan Has No Life](https://www.youtube.com/channel/UCbvDQKzAJ5GwCjTrv4FWkxg/videos) and [Hussein Nasser](https://www.youtube.com/@hnasr).
- **Production reliability:** [Google SRE book](https://sre.google/sre-book/table-of-contents/) and [SRE Workbook](https://sre.google/workbook/table-of-contents/).
- **Optional paid depth, not required for this plan:** DDIA, Alex Xu's books, Java Concurrency in Practice, and paid versions of interview courses. Do not buy them just to follow this roadmap.

**Access note:** sites can change their pricing and which pages are free. Use free/public material and your existing membership; skip locked lessons rather than treating them as prerequisites.

### The six-step study loop

1. **Learn:** Study only this week's assigned concepts.
2. **Attempt:** Close the sources and begin from a blank page under a time limit.
3. **Compare:** Open the designated solution(s). Compare assumptions, responsibilities/components, invariants, trade-offs and failure handling.
4. **Build:** For LLD, implement and run Java tests. For HLD, redraw the data flow and state the API/data contracts.
5. **Mutate:** Change a key requirement, such as 10x traffic, a new payment provider, a regional outage, or concurrent requests.
6. **Retrieve:** 3–7 days later, reproduce the hardest part without notes.

**Time targets:** LLD object design: 45 minutes. LLD machine coding: 90–120 minutes for a representative practice problem. HLD: 45–60 minutes. These are practice targets, not universal company interview durations.

### Don't confuse the three kinds of correctness

- **Local thread safety:** multiple threads in one process can't violate an in-memory invariant.
- **Distributed correctness:** multiple processes/services/regions can't violate a business or data invariant despite retries, partitions and failures.
- **Operational reliability:** the service meets its availability/latency goals and recovers from failures.

A Java lock does not solve a multi-region race; a distributed lock doesn't automatically guarantee database correctness; and an outbox doesn't guarantee that all business workflows complete exactly once.

---

## 0.1 The Blank Page Playbook: How to Structure the Interview

If you have never given a system design interview before, an empty canvas or whiteboard can feel intimidating. Real interviewers do not expect an unstructured brainstorm—they look for a repeatable, disciplined structure. 

The coach will actively teach you these structures before demanding independent execution.

### The LLD / Machine Coding Canvas (45–90 Minutes)

When given a problem like *Parking Lot*, *Tic Tac Toe*, or *Elevator*, structure your thoughts into these 5 progressive blocks:

```text
┌────────────────────────────────────────────────────────────────────────┐
│ Block 1: Scope, Boundaries & Concurrency Contract (First 5 mins)       │
│ - Ask 2-3 clarifying questions to narrow scope (e.g. 1 city vs multi). │
│ - Declare the Threading Model Contract: Single-threaded/thread-confined│
│   OR shared mutable state accessed by concurrent threads?              │
├────────────────────────────────────────────────────────────────────────┤
│ Block 2: Identify the Domain Nouns & Enums (Next 5 mins)               │
│ - Extract the core entities: Board, Player, Move, ParkingSpot, Vehicle.│
│ - Identify states/enums: GameStatus, SpotType, VehicleType.            │
├────────────────────────────────────────────────────────────────────────┤
│ Block 3: Interfaces, Abstractions & Patterns (Next 10 mins)            │
│ - Where does variation happen? Apply Strategy (e.g. AllocationPolicy,  │
│   WinningRule) or State pattern (e.g. VendingMachineState).            │
│ - Program to interfaces, not concrete implementations.                 │
├────────────────────────────────────────────────────────────────────────┤
│ Block 4: Core Domain Logic & Invariant Defense (20–40 mins)            │
│ - Implement methods cleanly with single responsibility.                │
│ - Defend invariants: reject invalid moves, prevent double allocations. │
│ - Defensive copying: never expose raw mutable collections.             │
├────────────────────────────────────────────────────────────────────────┤
│ Block 5: Runnable Driver / JUnit Tests (Final 10–15 mins)              │
│ - Write a clean Main method or JUnit tests demonstrating:              │
│   1. Happy path execution.                                             │
│   2. Invalid input / boundary rejection.                               │
│   3. Concurrent race condition test (if multi-threaded).               │
└────────────────────────────────────────────────────────────────────────┘
```

### The HLD Whiteboard Canvas (45 Minutes)

When given an ambiguous prompt like *Design URL Shortener* or *Design WhatsApp*, drive the conversation across these 5 stages:

```text
┌────────────────────────────────────────────────────────────────────────┐
│ Stage 1: Requirements, Verbs & Nouns (First 5 mins)                    │
│ - Functional (Verbs): 2-3 core operations (e.g., Shorten URL, Redirect).│
│ - Non-Functional (Adjectives): Latency SLA, Availability, Scale.       │
├────────────────────────────────────────────────────────────────────────┤
│ Stage 2: Back-of-the-Envelope Capacity Math (Next 5 mins)              │
│ - Calculate Write QPS, Read QPS (Read:Write ratio).                    │
│ - Calculate 5-year storage growth (QPS * size * seconds * years).       │
│ - Calculate RAM cache sizing using the 80/20 rule (20% of daily reads).│
├────────────────────────────────────────────────────────────────────────┤
│ Stage 3: API Contracts & Database Schemas (Next 8 mins)                │
│ - REST/gRPC API signatures with request/response payloads.             │
│ - Schema definitions: Primary Keys, Partition/Shard keys, Indexes.     │
├────────────────────────────────────────────────────────────────────────┤
│ Stage 4: High-Level Architecture & Data Flows (Next 15 mins)           │
│ - Draw the end-to-end boxes: Client -> CDN/LB -> API Gateway ->        │
│   App Service -> Cache -> Database -> Message Queue -> Workers.        │
│ - Trace the Write Path with numbered steps (1, 2, 3...).               │
│ - Trace the Read Path with numbered steps.                             │
├────────────────────────────────────────────────────────────────────────┤
│ Stage 5: Deep Dives, Bottlenecks & Platform Invariants (Final 12 mins) │
│ - Storage engine justification: Why B+ Tree vs LSM?                    │
│ - Hot key handling, single points of failure, partition tolerance.    │
│ - What happens when a node crashes or the network partitions?          │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 1. Self-review rubrics

Use these as checklists, not as externally validated industry standards.

### LLD: C-T-S-E

- **C — Clean design:** responsibilities, cohesion/coupling, appropriate abstractions, understandable APIs.
- **T — Thread safety where required:** shared-state invariants, atomicity, visibility and lock boundaries are clear. Do not add concurrency machinery to every design without a requirement.
- **S — State and errors:** valid state transitions, domain invariants, invalid input, defensive copying where appropriate, failure outcomes.
- **E — Extensibility and testability:** requirements can evolve without needless rewrites; tests cover happy paths, boundaries and important races.

### HLD: S-D-F-T

- **S — Scale:** reasonable peak/average estimates for QPS, storage, bandwidth and hot data when they affect the design.
- **D — Data:** access patterns, data ownership, indexes, partition/shard keys, consistency requirements and source of truth.
- **F — Failures:** timeouts, retries, idempotency, duplicate messages, degraded modes, recovery and relevant fault domains.
- **T — Trade-offs:** explain why each component exists; state the cost/latency/complexity/correctness trade-off.

### The “justified architecture” heuristic

Use nouns to discover entities and data; verbs to discover operations and API contracts; quality requirements to discover architectural pressures. Then select the simplest design that meets those requirements.

This is a **heuristic, not a rule that adjectives automatically force a technology**:

- High read volume and tight latency may justify a cache, but only after considering DB capacity, freshness, working-set size and cost.
- A requirement for durable asynchronous events may justify a broker, but not necessarily Kafka; throughput, ordering, retention and operations determine the choice.
- Financial correctness may require database transactions, idempotency, a ledger and reconciliation. An outbox is specifically useful when a committed database update must reliably produce an event; it does not itself guarantee exactly-once business effects.
- Redundancy should follow an availability/recovery target and business cost. Do not add multi-region architecture merely to claim that no component is a single point of failure.

Before drawing a component, write the requirement, bottleneck, or failure mode it addresses. If you cannot, leave it out until you can justify it.

---

# Sprint 1 — LLD machine coding and concurrency (Weeks 1–7)

**Time budget:** about 5–6 hours/week. Keep a short HLD retrieval session once HLD begins; do not start all tracks at full intensity simultaneously.

## Week 1 — Object modelling, invariants and immutability

**Study**
- AlgoMaster LLD roadmap: introduction, OOP fundamentals, class relationships, design principles and UML.
- Concept & Coding: the matching OOP/class-modelling lessons in your membership.
- Hello Interview: [LLD introduction](https://www.hellointerview.com/learn/low-level-design/in-a-hurry/introduction).

**Assignment — Tic Tac Toe**
- Model board, players, turns, moves and terminal states.
- Reject out-of-bounds and already-occupied moves.
- Keep the board size configurable.
- Make the public API hard to misuse; avoid exposing mutable internals.

**Compare**
- Check the Tic Tac Toe entry in [AlgoMaster's LLD roadmap](https://algomaster.io/learn/lld/course-roadmap) and look for a comparable implementation in [Awesome LLD](https://github.com/ashishps1/awesome-low-level-design).

**Concurrency extension (optional, not the base requirement)**
State whether multiple callers may mutate the same game simultaneously. If yes, protect the move/turn invariant as one operation and add a concurrent test. If no, document that the object is single-thread confined.

**Exit condition**
You can explain every class and relationship, identify the central invariant, and add a new rule without scattering it across unrelated classes.

## Week 2 — SOLID, patterns and Java concurrency foundations

**Study**
- AlgoMaster: design principles, SOLID, UML and design-pattern sections.
- [Refactoring.Guru](https://refactoring.guru/design-patterns): Strategy, Factory Method, Observer, State, Adapter, Decorator, Command and Builder.
- Oracle: [Java concurrency documentation](https://docs.oracle.com/en/java/javase/21/core/concurrency.html). Focus initially on shared mutable state, visibility, atomicity, locks and concurrent collections.
- Concept & Coding: matching SOLID and pattern lessons.

**Assignment — notification framework**
- Support Email, SMS and Push through clear interfaces.
- Add a routing strategy based on user preference/severity.
- Add a retry policy without coupling retry logic to every channel implementation.
- Decide which objects are immutable and which state is shared.

**Compare**
- Review the patterns at Refactoring.Guru and compare with one public Java example in [Java Design Patterns](https://github.com/iluwatar/java-design-patterns).

**Concurrency drill**
Explain the difference between visibility and atomicity. Demonstrate why `count++` isn't an atomic compound operation. Learn what `ConcurrentHashMap` guarantees—and why it does not automatically make a multi-step business invariant atomic.

**Exit condition**
You can explain what problem each chosen pattern solves and can name a simpler design that would work if extensibility requirements were smaller.

## Week 3 — Parking lot and vending machine; shared-state race conditions

**Study**
- State and Strategy patterns at Refactoring.Guru.
- Java `synchronized`, `Lock`/`ReentrantLock`, atomic variables and concurrent collections; learn the correctness model before optimizing lock contention.
- Concept & Coding: Parking Lot and Vending Machine walkthroughs.

**Assignment A — multi-floor parking lot**
- Model vehicles, spot types, floors, entry/exit, ticketing and spot allocation.
- State the invariant: a spot can have at most one active allocation.
- Make allocation atomic relative to the shared spot state.

**Compare**
- [AlgoMaster LLD roadmap](https://algomaster.io/learn/lld/course-roadmap)
- [Awesome Low Level Design](https://github.com/ashishps1/awesome-low-level-design)

**Assignment B — vending machine**
- Model idle, payment received, selection, dispensing, sold-out and refund/cancel behavior.
- Handle invalid transitions and out-of-stock selection.

**Concurrency test**
Use a barrier/latch to make multiple threads compete for the last spot. Assert that no spot is allocated twice and that the returned results match the invariant. Start with the simplest correct synchronization; only attempt striping or finer-grained locks if you can explain the contention problem.

**Exit condition**
The allocation race is tested, not merely reasoned about. A concurrent collection by itself is not accepted as proof that the multi-step allocation is atomic.

## Week 4 — Elevator and ATM state machines

**Study**
- Concept & Coding: Elevator and ATM walkthroughs.
- Review State/Strategy patterns.
- Learn simple scheduling policies such as LOOK/SCAN as possible elevator strategies; focus on separating policy from state management.

**Assignment A — elevator controller**
- Model internal cabin requests vs external floor requests.
- Define movement and door states.
- Make dispatch policy pluggable.

**Compare**
- Use the elevator problem in [AlgoMaster's LLD roadmap](https://algomaster.io/learn/lld/course-roadmap) and any available Java solution in [Awesome LLD](https://github.com/ashishps1/awesome-low-level-design).

**Assignment B — ATM**
- Model authentication, withdrawal rules, cash inventory and transaction states.
- Distinguish account-side transactional state from physical cash dispensing.
- Do not claim that physical dispensing can be rolled back like a database transaction. Model uncertain/partial dispense outcomes, reversal and reconciliation explicitly.

**Concurrency extension**
Protect a shared account balance or cash inventory invariant if concurrent operations are in scope.

**Exit condition**
You can describe state transitions and failure outcomes, including a failure between recording a withdrawal and dispensing cash.

## Week 5 — Movie booking and Splitwise: local versus distributed contention

**Study**
- [Hello Interview LLD concurrency](https://www.hellointerview.com/learn/low-level-design/concurrency/intro).
- Concept & Coding: Movie Booking/BookMyShow and Splitwise.
- Learn optimistic vs pessimistic locking, seat holds, expiry semantics and idempotent commands at a conceptual level.

**Assignment A — movie booking**
- Model theatre, screen, show, seat, hold and booking.
- Create a short-lived hold with an expiry time.
- Define the authoritative invariant: no more than one valid reservation owns a seat at a time.

**Compare**
- Search the Movie Booking problem in [AlgoMaster](https://algomaster.io/learn/lld/course-roadmap) and inspect the related code/design in [Awesome LLD](https://github.com/ashishps1/awesome-low-level-design).

**Bar-raiser drill**
In one JVM, synchronize 50 threads attempting to reserve one seat. Expect at most one active hold; all others must receive a well-defined rejection. Then discuss why that test is not sufficient for multiple service instances: the invariant must be enforced by a shared authoritative store or single-owner architecture.

**Assignment B — Splitwise**
- Support equal, exact and percentage splits.
- Keep expense validation and balance calculation testable.
- Debt simplification is an extension, not a prerequisite to a sound core design.

**Exit condition**
You can explain what is guaranteed by a local lock, what changes across multiple JVMs, and why seat expiry must be safe even if a cleanup task runs late.

## Week 6 — In-memory infrastructure: LRU cache, rate limiter and Pub/Sub

**Study**
- AlgoMaster: cache, rate limiter, messaging and infrastructure design sections.
- Refactoring.Guru where a pattern is relevant.
- Oracle Java concurrency docs for concurrent collections and locks.

**Assignment A — LRU cache**
- Implement `get`/`put` with O(1) expected operations using a map and doubly linked list.
- Define behavior for capacity zero, updates and eviction.
- Then make it thread-safe.

**Important:** An access-order LRU `get()` mutates recency order, so treating all `get()` calls as read-only under a shared read lock is incorrect. Start with one clear lock; improve only with a justified design.

**Assignment B — token bucket rate limiter**
- Define rate, capacity, refill and clock behavior.
- Make concurrent permits safe and test the limit under contention.

**Assignment C — in-memory Pub/Sub**
- Model topics, subscriptions, consumers and delivery semantics.
- State whether delivery is synchronous, buffered or asynchronous.

**Compare**
- Look up the matching problems in [AlgoMaster](https://algomaster.io/learn/lld/course-roadmap).
- Use [Awesome LLD](https://github.com/ashishps1/awesome-low-level-design) as a second implementation reference where available.

**Exit condition**
You can explain each invariant, the lock boundary, complexity and the trade-off between simplicity and concurrency. Do not optimize with lock striping unless you can articulate the bottleneck and preserve the invariant.

## Week 7 — LLD mock exam and retrieval

**Exam A — 45-minute object-oriented design**
Pick an unseen problem: meeting-room scheduler, scoreboard, library management or digital wallet. Produce requirements, classes, relationships, method contracts and the main flow.

**Exam B — 90–120-minute machine coding**
Implement one end-to-end problem from a blank project. Compile and run it. Include representative happy-path, invalid-input, boundary and concurrency tests where concurrency is part of the contract.

**Compare**
Use the closest available [AlgoMaster LLD solution](https://algomaster.io/learn/lld/course-roadmap) and [Awesome LLD implementation](https://github.com/ashishps1/awesome-low-level-design).

**Score with C-T-S-E**
Clean design, concurrency correctness where required, state/error robustness, extensibility/testability. If a category is weak, repeat that topic before advancing. A fixed count of ten tests is not itself a quality guarantee; meaningful coverage is.

---

# Sprint 2 — HLD foundations and core building blocks (Weeks 8–12)

**Time budget:** about 6–8 hours/week. Add a 30-minute LLD retrieval task weekly so Sprint 1 doesn't disappear from memory.

## Week 8 — Interview framework, estimation and URL shortener

**Study**
- [System Design School primer](https://systemdesignschool.io/primer): interview process, template and expectations.
- [Hello Interview System Design](https://www.hellointerview.com/learn/system-design/in-a-hurry/introduction): preparation, requirements and delivery framework.
- [Free System Design](https://freesystemdesign.com/): relevant estimation/fundamentals lessons.

**Assignment — URL shortener**
- Clarify functional/nonfunctional scope.
- Estimate average and peak write/read QPS, data growth and bandwidth using explicit assumptions.
- Define APIs, identifier strategy, data model and read/write flow.
- Discuss redirect semantics, hot links, abuse controls and caching only when the requirements justify them.

**Compare**
- [System Design School problems](https://systemdesignschool.io/problems)
- [Hello Interview: Bitly](https://www.hellointerview.com/learn/system-design/problem-breakdowns/bitly)

**Estimation note**
For 100 million new URLs in a 30-day month, average writes are about 39/s. With a 100:1 read/write ratio, average reads are about 3,900/s. This is an average-load starting point, not a final capacity figure; state peak multipliers and growth assumptions rather than inventing an exact answer.

**Exit condition**
You can complete a coherent 45–60 minute flow and justify each major component against a requirement, estimate, access pattern or failure mode.

## Week 9 — Networking, API contracts, webhooks and idempotency

**Study**
- Hello Interview core concepts: networking, API design, capacity estimates and common patterns.
- [System Design Primer](https://github.com/donnemartin/system-design-primer): HTTP, DNS, load balancing, caching and queues as needed.
- Selected [Hussein Nasser videos](https://www.youtube.com/@hnasr) for TCP/HTTP, proxies, connection pooling or retries when concepts are unclear.

**Assignment — webhook delivery service**
- Define subscription and delivery APIs, authentication/signature, delivery records and retry semantics.
- Decide timeouts, exponential backoff with jitter, retry budget, dead-letter/replay policy and observability.
- Specify whether the system provides best-effort or at-least-once delivery. Do not claim exactly-once delivery across an untrusted remote endpoint.
- Explain how receivers can deduplicate deliveries using event IDs/idempotency keys.

**Compare**
Use the relevant webhook/delivery design in [System Design School](https://systemdesignschool.io/problems) if available; otherwise use [Hello Interview's problem breakdowns](https://www.hellointerview.com/learn/system-design/in-a-hurry/introduction) and its retry/idempotency concepts.

**Exit condition**
You can describe what happens when the remote endpoint is unavailable for hours, a response is lost after the receiver processes the event, or a retry arrives twice.

## Week 10 — Data modelling, storage and Typeahead

**Study**
- [Free System Design](https://freesystemdesign.com/): data and database lessons.
- Hello Interview core concepts: database choices, indexes, replication, partitioning and consistent hashing.
- System Design Primer's database and storage sections.
- Optional deeper video: Hussein Nasser on B+ trees, LSM trees, query plans and storage engines.

**Assignment A — Typeahead/Autocomplete**
- Define query and ranking requirements, update frequency and latency target.
- Compare trie/prefix index, search-engine index and database-based alternatives.
- Separate the serving path from offline aggregation if requirements justify it.

**Compare**
- [System Design School problem catalogue](https://systemdesignschool.io/problems)
- [Hello Interview System Design](https://www.hellointerview.com/learn/system-design/in-a-hurry/introduction), especially its data/storage and search-related lessons.

**Assignment B — scale the URL shortener**
Choose a higher peak QPS and derive shard/caching requirements from explicit assumptions. Do not declare that 16 nodes are sufficient without a per-node throughput assumption and a headroom plan.

**Exit condition**
You can justify the data model from query patterns and describe why a shard key might create hot spots.

## Week 11 — Caching and distributed rate limiter

**Study**
- Hello Interview: caching, sharding, consistent hashing and rate limiting.
- [System Design School rate limiter solution](https://systemdesignschool.io/problems/rate-limiter/solution).
- [System Design Primer](https://github.com/donnemartin/system-design-primer) for caching patterns and supporting components.

**Assignment — distributed rate limiter**
- Compare token bucket, leaky bucket, fixed window and sliding window approaches.
- Define whether the limit is local, per-user, per-tenant, global or regional.
- Compare central atomic counters/scripts with local or hybrid counters.
- Explain hot-key behavior and what happens if the limiter store is unavailable.

**Compare**
- [System Design School rate limiter](https://systemdesignschool.io/problems/rate-limiter/solution)
- [Hello Interview rate limiter](https://www.hellointerview.com/learn/system-design/problem-breakdowns/distributed-rate-limiter)

**L5 mutation**
For a store failure, defend fail-open versus fail-closed using the business and security consequences. Neither policy is universally correct.

**Exit condition**
You can describe the consistency/accuracy and latency trade-off, estimate the bottleneck and explain the failure policy.

## Week 12 — Asynchronous design, queues, Kafka and notifications

**Study**
- [Hello Interview Kafka deep dive](https://www.hellointerview.com/learn/system-design/deep-dives/kafka).
- System Design School/Hello Interview lessons on asynchronous communication, retry, backpressure and long-running tasks.
- ByteByteGo System Design 101 only for quick visual refreshers.

**Assignment — notification platform**
- Accept events and dispatch Email/SMS/Push with priorities, retries and delivery tracking.
- Define ordering scope, retention, consumer concurrency, poison-message handling and dead-letter/replay behavior.
- Explain at-most-once versus at-least-once delivery and consumer idempotency.
- Explain how partition count and partition key affect Kafka parallelism and per-key ordering.

**Compare**
- Use the Notification System or Pub/Sub/Message Queue problem in [System Design School](https://systemdesignschool.io/problems).
- Compare with matching notification/messaging lessons in [Hello Interview](https://www.hellointerview.com/learn/system-design/in-a-hurry/introduction).

**Exit condition**
You can justify queue vs direct synchronous calls, define delivery guarantees and describe consumer recovery. Do not say Kafka is required merely because the system is asynchronous.

---

# Sprint 3 — L5 senior case studies: scale, contention and correctness (Weeks 13–17)

**Time budget:** about 6–8 hours/week. Each week includes a short LLD concurrency retrieval exercise.

## Week 13 — News feed and read-heavy fan-out

**Study**
- Fan-out-on-write vs fan-out-on-read, caching, hot keys and ranking from Hello Interview/System Design School.
- System Design Primer on feed generation and caching.

**Assignment — social news feed**
- Design ingestion, feed generation, ranking and pagination.
- Explain the celebrity/hot-account problem and a possible hybrid fan-out strategy.
- Estimate only the capacity dimensions that drive design: active users, posts, follower distribution, read/write ratio and feed retention.
- Justify cache size and eviction using assumptions rather than treating an 80/20 split as universal.

**Compare**
- News Feed/Twitter problem in [System Design School](https://systemdesignschool.io/problems).
- [Hello Interview Facebook News Feed](https://www.hellointerview.com/learn/system-design/problem-breakdowns/fb-news-feed).

**Exit condition**
You can explain the read/write trade-off, handle high-follower accounts and articulate why the chosen caching strategy is appropriate.

## Week 14 — Chat, messaging and real-time updates

**Study**
- Persistent connections, WebSockets, presence, message persistence, ordering and delivery receipts.
- Selected Hussein Nasser material for connection handling and proxies if needed.

**Assignment — chat service**
- Support 1:1/group conversation, offline messages, history, reconnect and delivery/read state.
- Separate ephemeral connection/presence state from durable message state.
- Define message IDs/order guarantees and how duplicate or late messages are handled.
- Mutate: 2 million users reconnect after a regional network disruption. Discuss admission control, load shedding and backpressure.

**Compare**
- Chat App problem in [System Design School](https://systemdesignschool.io/problems).
- [Hello Interview WhatsApp](https://www.hellointerview.com/learn/system-design/problem-breakdowns/whatsapp).

**Exit condition**
You can explain the data model and flow for online, offline and reconnect scenarios without asserting a global total order unless the requirements truly require it.

## Week 15 — Ticketmaster, seat inventory and high contention

**Study**
- Database isolation/locking concepts and reservation design.
- Hello Interview's contention and multi-step workflow patterns.

**Assignment — flash sale/ticketing**
- Model seat selection, temporary hold, payment and confirmation.
- Compare authoritative database conditional updates/constraints with a Redis-based coordination/admission layer.
- Specify the invariant: a seat cannot have two confirmed owners; hold expiry must not incorrectly release a paid/confirmed seat.
- Discuss stale holds, payment timeouts, retry, reconciliation and traffic shaping.

**Compare**
- Ticketmaster problem in [System Design School](https://systemdesignschool.io/problems).
- [Hello Interview Ticketmaster](https://www.hellointerview.com/learn/system-design/problem-breakdowns/ticketmaster).

**Important correction**
A Redis lock with a TTL by itself is not proof of correct inventory allocation. State which durable/authoritative operation prevents overselling. A lock may coordinate work, but correctness must survive lock expiry, process pauses and retries.

**Exit condition**
You can trace a payment timeout and prove why an expired hold cannot create an incorrect second booking.

## Week 16 — Payment processing and the transactional outbox

**Study**
- [System Design School payment system](https://systemdesignschool.io/problems/payment-system/solution).
- [Hello Interview payment system](https://www.hellointerview.com/learn/system-design/problem-breakdowns/payment-system).
- AWS explanation of the [transactional outbox pattern](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/transactional-outbox.html).

**Assignment — payment platform**
- Define a payment state machine, API idempotency, provider interaction, ledger entries, settlement and reconciliation.
- State ledger invariants (e.g., each completed journal balances according to the model) and explain why retries must not create an additional charge.
- Explain the dual-write failure when database state is committed but event publication fails.
- Add an outbox if the DB update and event publication must be made reliable together; explain duplicate event handling and idempotent consumers.

**L5 deep dive**
The provider may have charged the customer while your request timed out. Show how an idempotency key, provider status lookup/webhook, explicit pending state and reconciliation avoid blind re-charging.

**Exit condition**
You can distinguish database atomicity, provider idempotency, event publication reliability and end-to-end business reconciliation. Do not claim the outbox alone guarantees zero financial discrepancies or exactly-once effects.

## Week 17 — Metrics monitoring, ad clicks and aggregation

**Study**
- Stream processing, windowing, late events and retention from free public material and the System Design School/Hello Interview catalogs.
- Learn Bloom filters, HyperLogLog and Count-Min Sketch only to the extent that they fit the problem; state their approximation/error trade-offs.

**Assignment A — metrics monitoring**
- Ingest metrics, query recent time ranges, roll up/downsample data and define retention tiers.
- Estimate ingest volume and storage from explicit assumptions.

**Assignment B — ad-click aggregator**
- Aggregate analytics in near real time while keeping billing correctness distinct from approximate dashboards.
- Handle duplicate and late events and reprocessing.

**Compare**
- Metrics Monitoring and Ad Click Aggregator problems in [System Design School](https://systemdesignschool.io/problems) or [Hello Interview's problem breakdowns](https://www.hellointerview.com/learn/system-design/in-a-hurry/introduction).

**Exit condition**
You can state which outputs must be exact, which may be approximate, and how late/duplicate data changes the design.

---

# Sprint 4 — L6+ extensions: invariants, resilience and evolution (Weeks 18–22)

**Important:** This sprint builds exposure to staff-level topics; it does not certify staff-level readiness. Choose depth based on the companies and roles you target.

## Week 18 — Distributed job scheduler and long-running workflows

**Study**
- Job scheduling and long-running workflow patterns from System Design School/Hello Interview.
- Targeted public videos/articles on leases, leader election and fencing tokens. Study Raft/Paxos only enough to understand when coordination/consensus is needed; implementing a consensus algorithm is not the objective here.

**Assignment — distributed job scheduler**
- Support recurring jobs, dependencies, workers, heartbeats, retries and failover.
- State execution semantics. At-least-once execution plus idempotent task effects is a common approach; do not promise general exactly-once side effects.
- Analyse the zombie-worker case: a paused worker resumes after its lease expires.
- Explain how monotonically increasing fencing tokens checked by the protected storage system prevent stale workers from writing after a newer owner takes over.

**Compare**
- Job Scheduler problem in [System Design School](https://systemdesignschool.io/problems).
- [Hello Interview Job Scheduler](https://www.hellointerview.com/learn/system-design/problem-breakdowns/job-scheduler).

**Exit condition**
You can trace lease acquisition, expiry, new-owner assignment, stale-worker rejection and idempotent side effects.

## Week 19 — Distributed failures, consistency and isolation anomalies

**Study selectively**
- DDIA excerpts/chapters if already available to you; otherwise use free public talks/articles and targeted Jordan Has No Life videos.
- Topics: replication lag, partitions, clock skew, linearizability, isolation anomalies, serializability and consensus.
- Use [Jordan Has No Life](https://www.youtube.com/channel/UCbvDQKzAJ5GwCjTrv4FWkxg/videos) for a targeted deeper explanation, not a playlist binge.

**Assignment — invariant analysis**
Choose the payment system and job scheduler. For each:
1. Write two invariants that must always hold.
2. Describe the expected behavior under a regional partition, delayed replication, primary failover mid-transaction and a request timeout.
3. Identify what is guaranteed, what is temporarily unavailable and what needs reconciliation.
4. State assumptions; do not claim stronger consistency than the design provides.

**Exit condition**
You can derive concrete consequences for each failure rather than only naming CAP, PACELC or consensus.

## Week 20 — SRE, availability targets and blast radius

**Study**
- [Google SRE Book](https://sre.google/sre-book/table-of-contents/): SLOs, monitoring, reliability testing, overload, cascading failures and reliable launches.
- [Google SRE Workbook](https://sre.google/workbook/table-of-contents/): practical SLO/monitoring/load-management exercises.
- Cell architecture and shuffle sharding are optional advanced topics for suitable designs.

**Assignment — operational resilience blueprint**
Choose the payment system or ticketing platform. Document:
- SLIs/SLOs and alert conditions tied to user/business outcomes.
- Load-shedding and graceful degradation for a traffic spike.
- Retry budgets, timeouts, backpressure and recovery steps.
- Deployment/canary/rollback strategy.
- Fault-domain and tenant isolation. Consider cells/shuffle sharding only if blast-radius goals justify their complexity.
- Disaster recovery assumptions, data-loss tolerance and recovery time objectives.

**Exit condition**
You can defend the availability and recovery target with business/cost trade-offs. “Zero SPOFs” is not an adequate requirement by itself.

## Week 21 — Production architecture and a staff-style RFC

**Study**
- Read two or three real engineering architecture articles from sources such as Stripe, Uber, Netflix, Slack, Discord, Shopify or Figma. Focus on constraints and trade-offs, not copying diagrams.
- Learn ADR/RFC structure and safe migration patterns: backfill, shadow reads/traffic, reconciliation, canary, cutover and rollback.

**Assignment — RFC**
Choose one:
- Migrate a single-database ticketing service to a service/event-oriented architecture without interrupting live bookings.
- Add regional data-residency constraints to a payment platform while preserving settlement and reconciliation.
- Replace a synchronous dependency with asynchronous processing while maintaining user-visible correctness.

Use this structure:
1. Context, goals and measurable success criteria.
2. Non-goals and constraints.
3. Current state and failure/scale problem.
4. Proposed architecture and data ownership.
5. Two alternatives and reasons for rejecting them.
6. Migration phases, backfill, validation and cutover.
7. Rollback strategy and what makes rollback unsafe.
8. SLOs, observability, risks and unresolved questions.

**Exit condition**
You can defend the proposal, state the biggest risk, and explain how the team knows the migration is safe at each stage.

## Week 22 — Capstone mock interviews and gap analysis

Do these four rounds with no reference material open:

1. **HLD — distributed rate limiter:** estimates, algorithms, hot keys, coordination, failure policy.
2. **HLD — Ticketmaster or payments:** concurrency, reservations, idempotency, state transitions and recovery.
3. **HLD — job scheduler or collaborative sync:** ownership, leases, fencing/conflict handling and consistency.
4. **LLD machine coding — parking lot or movie booking:** clean Java, domain invariants, relevant thread-safety tests, runnable code.

After each, compare with the designated resources and record your three largest misses. Repeat any topic where you could not establish requirements, defend the key trade-off, or explain the failure behavior. The numeric score is a personal tracking device, not a prediction of an employer's hiring decision.

---

## 2. Level-depth ladder: what changes from L4 to L6+

| Dimension | L4-equivalent | L5-equivalent | L6+ extension |
|---|---|---|---|
| Requirements | Clarifies the basic functional scope | Proactively defines NFRs and important constraints | Resolves ambiguity, conflicts and long-term constraints across teams/systems |
| LLD | Clear classes, APIs and state transitions | Extensible, testable implementation; concurrency handled when required | Boundaries and contracts that survive ownership/requirement changes |
| Capacity | Basic QPS/storage math | Estimates peak load, growth, bottlenecks and capacity headroom | Connects capacity to partitioning, cost, failure domains and growth scenarios |
| Data | Sensible schema/storage | Access patterns, indexes, ownership, partition key and consistency | Migration, reconciliation, cross-system invariants and correctness under failures |
| Reliability | Happy path plus common errors | Retries, timeouts, idempotency, overload and recovery | SLO-based risk, blast-radius containment, regional failure and safe architecture evolution |
| Trade-offs | Names common components | Explains why each component is justified | Evaluates alternatives, migration risk, organizational constraints and second-order effects |

---

## 3. Weekly progress template

Copy this for every week.

```markdown
## Week __ — [Sprint / Topic]

### 1. Study
- [ ] Assigned primary lessons completed
- [ ] Concepts explained in my own words
- [ ] Locked/paid material skipped or replaced with a free source

### 2. Blank-page attempt
- Problem:
- Time taken:
- Requirements and assumptions:
- Main invariants / NFRs:

### 3. Compare with solution
- What I got right:
- Three most important misses:
  1.
  2.
  3.
- Any unjustified abstractions/components:
- Failure or concurrency case I missed:

### 4. Build / validate
- [ ] Java code compiles and meaningful tests pass (LLD)
- [ ] Concurrent test added if concurrent shared state is in scope
- [ ] HLD estimates, data flow and contracts redrawn from memory
- [ ] Each important HLD box justified by a requirement/bottleneck/failure mode

### 5. Mutation and retrieval
- Requirement changed:
- [ ] Re-solved the hardest part 3–7 days later without notes
- Exit condition met? If no, what will I repeat?
```

---

## 4. Non-negotiable study principles

1. **Attempt before solution.** Understanding a video while watching is not evidence that you can reproduce its reasoning.
2. **Thread safety is a requirement to analyze, not a decoration to add.** For every design, state whether shared mutable state can be accessed concurrently. If it can, identify and test the invariant. Use the simplest correct strategy first.
3. **A concurrent collection is not automatically a concurrent workflow.** Individual thread-safe operations do not necessarily make a sequence atomic.
4. **A distributed lock is not the source of truth for business correctness.** State which authoritative storage operation/invariant prevents overselling or duplicate financial effects.
5. **An outbox solves a specific failure window.** It makes a database update and the recording of an outgoing event atomic; publication/consumption can still create duplicates, so consumers need idempotency and systems need observability/recovery.
6. **Do not draw unearned boxes.** A cache, queue, microservice, regional replica or sharding layer must solve a stated problem and must justify its added complexity.
7. **Reliability is an objective with cost.** Define the desired behavior, availability target, data-loss tolerance and recovery target before designing redundancy.
8. **Compile and run LLD code.** Tests need meaningful coverage; test count alone is not proof of correctness.
9. **Log and revisit mistakes.** Retrieval after several days is part of the curriculum, not optional revision if time remains.
10. **Keep paid resources optional.** This first pass is designed to work with your existing Concept & Coding membership and free/public material. Buy nothing unless a specific gap remains after you have completed the relevant exercises.

## One-line execution stack

- **LLD:** Concept & Coding lesson → blank-page Java design → runnable implementation → relevant concurrency test → compare with AlgoMaster/Awesome LLD → mutate one requirement → retrieve later.
- **HLD:** estimate and clarify requirements → blank-page architecture → System Design School solution → Hello Interview comparison → targeted free deep dive → failure/migration mutation → retrieve later.

# System Design Mastery & Curriculum Tracker
### 22-Week College-Style SDE-3 / Staff Curriculum Tracker
**Master Syllabus:** [`CURRICULUM_HLD_LLD.md`](file:///c:/Study/DSA/CURRICULUM_HLD_LLD.md)

---

## 1. Current Active State

| Field | Current Status |
| :--- | :--- |
| **Active Sprint** | **Sprint 1: LLD Machine Coding & Concurrency (Weeks 1–7)** |
| **Active Week** | **Week 1: Object Modelling, Invariants and Immutability** |
| **Primary Topic** | **Tic Tac Toe & Battleship** |
| **Current Stage** | `LEARN` (Ready to study assigned resources) |
| **Last Session Date** | Initialized |
| **Pending Retrieval Drills** | None (Fresh start) |

---

## 2. Spaced Retrieval Queue (3–7 Days Memory Retention)

When a topic is completed, log the hardest edge cases or missed invariants here with a retrieval due date.
Before introducing new lessons, the coach checks this queue. If a topic is due, you must complete a 10-minute retrieval challenge without notes first.

| Topic | Completed Date | Retrieval Due Date | Target Edge Case / Invariant to Retrieve | Status |
| :--- | :--- | :--- | :--- | :--- |
| *(None yet)* | — | — | — | Pending |

---

## 3. Sprint-by-Sprint Progress Ledger

### Sprint 1: LLD Machine Coding & Concurrency (Weeks 1–7)
*Focus: Clean architecture, explicit threading model contracts, invariants, and runnable Java test suites.*

| Week | Problem / Topic | Type | Stage | Score Badge | Notes / Solved Path |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **W1** | **Tic Tac Toe & Battleship** | OO Design | `LEARN` | — | Board invariants, turns, single-thread vs concurrent contract |
| **W2** | **Multi-Channel Notification Framework** | Patterns & Threading | `NOT_STARTED` | — | Strategy, Observer, JMM, `volatile`, visibility vs atomicity |
| **W3** | **Parking Lot & Vending Machine** | Machine Coding | `NOT_STARTED` | — | Multi-gate allocation race, State machine, `ReentrantLock` |
| **W4** | **Elevator System & ATM** | State & Scheduling | `NOT_STARTED` | — | Pluggable LOOK/SCAN policy, ATM cash dispensing vs account rollback |
| **W5** | **Movie Booking & Splitwise** | Contention / Locks | `NOT_STARTED` | — | Local JVM lock vs distributed store, seat hold TTL, Splitwise debts |
| **W6** | **LRU Cache, Rate Limiter & Pub/Sub** | In-Memory Infra | `NOT_STARTED` | — | Mutating `get()` in LRU, Token bucket atomics, thread-safe bus |
| **W7** | **LLD Mock Exam & Lab** | Capstone Exam | `NOT_STARTED` | — | 45m OO Design + 90-120m Machine Coding with C-T-S-E evaluation |

---

### Sprint 2: HLD Core Foundations & Storage Internals (Weeks 8–12)
*Focus: 45-min whiteboard delivery, back-of-the-envelope math, justified architecture heuristic, storage engines.*

| Week | Problem / Topic | Type | Stage | Score Badge | Notes / Solved Path |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **W8** | **URL Shortener (TinyURL)** | Foundational HLD | `NOT_STARTED` | — | Precision QPS/storage math, Base62, 301 vs 302, cache sizing |
| **W9** | **Webhook Delivery Service** | Networking & APIs | `NOT_STARTED` | — | Exponential backoff + jitter, DLQ, HMAC, idempotency contracts |
| **W10** | **Typeahead Autocomplete & High-Read Shortener** | Storage & Sharding | `NOT_STARTED` | — | B+ Tree vs LSM, Trie prefix search, consistent hashing |
| **W11** | **Distributed Rate Limiter & Cache Strategy** | Caching & Invalidation | `NOT_STARTED` | — | Redis Lua atomic scripts, fail-open vs fail-closed, singleflight |
| **W12** | **Notification Platform & Kafka Deep Dive** | Asynchronous / Queues | `NOT_STARTED` | — | Kafka partitions, at-least-once + idempotency, poison pills |

---

### Sprint 3: Senior (L5) High-Contention & Distributed Case Studies (Weeks 13–17)
*Focus: High-concurrency distributed workflows, distributed locks vs DB invariants, outbox CDC, streaming.*

| Week | Problem / Topic | Type | Stage | Score Badge | Notes / Solved Path |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **W13** | **Social News Feed (Twitter/Facebook)** | Fan-Out & Graph | `NOT_STARTED` | — | Push vs pull fan-out, celebrity hybrid model, Redis timeline cache |
| **W14** | **Chat Service (WhatsApp/Discord)** | Stateful Edge / Realtime | `NOT_STARTED` | — | WebSocket gateway, ephemeral presence vs Cassandra message store |
| **W15** | **Ticketmaster / Flash Sale** | Extreme Contention | `NOT_STARTED` | — | Seat hold TTL, DB conditional update vs Redis lock, zero oversell |
| **W16** | **Payment Processing Platform** | Financial Correctness | `NOT_STARTED` | — | Transactional Outbox + CDC, ledger double-entry, reconciliation |
| **W17** | **Metrics Monitoring & Ad-Click Aggregator** | Stream Aggregation | `NOT_STARTED` | — | Flink windowing, HyperLogLog, billing exactness vs analytics approx |

---

### Sprint 4: Staff (L6+) Platform Invariants, Resilience & Systems Evolution (Weeks 18–22)
*Focus: Fencing tokens, PACELC failure modes, cell architectures, shuffle sharding, zero-downtime RFCs.*

| Week | Problem / Topic | Type | Stage | Score Badge | Notes / Solved Path |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **W18** | **Distributed Job Scheduler** | Leases & Invariants | `NOT_STARTED` | — | Zombie workers, GC pauses, DB fencing tokens, leader election |
| **W19** | **Distributed Failures & Consistency Deep Dive** | Failure Modeling | `NOT_STARTED` | — | TrueTime uncertainty, write skew, serializable snapshot isolation |
| **W20** | **SRE, Availability Targets & Blast Radius** | Planet-Scale Operability | `NOT_STARTED` | — | SLOs & error budgets, cell-based blast radius, shuffle sharding |
| **W21** | **Production Architecture RFC** | Systems Evolution | `NOT_STARTED` | — | Zero-downtime migration, dual-write cutover, rollback safeguards |
| **W22** | **Capstone Mock Interviews** | L5/L6 Certification | `NOT_STARTED` | — | 3 HLD mocks + 1 LLD concurrent Java machine coding round |

---

## 4. Mastery Badges Legend
- 🟢 **Staff / SDE-3 Production Ready** — Zero handholding, rock-solid concurrency / distributed invariants, clean trade-off defense.
- 🟡 **Senior / SDE-2/3 Ready** — Sound architecture and core flow; minor prompt needed on edge-case recovery or lock granularity.
- 🟠 **Mid / SDE-2 Level** — Works on happy path; leaks mutable state or misses failure modes under high contention.
- 🔴 **Needs Rework** — Critical gaps in data invariants, race conditions, or unearned architectural components.

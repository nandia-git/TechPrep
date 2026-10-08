# SDE-3 High-Level Design (HLD) & Distributed Systems Master Roadmap
### From Ground Zero (0) to Planet-Scale Google L5 / Meta E5 / Principal Bar

---

## 1. Roadmap Philosophy: True "0 to 1" Progression

A candidate cannot design a globally distributed database or a ride-hailing geospatial engine without thoroughly understanding:
1. How a single byte travels over a network socket and how the OS kernel processes network I/O (`epoll` vs blocking).
2. How databases actually write bytes to disk (B+ Tree random I/O vs LSM Tree append-only logs).
3. Why clocks cannot be trusted in distributed systems and what consensus mathematically requires.

This curriculum follows a strict **7-Step Hierarchy**:

```text
[Step 0: Networking, OS I/O & Protocols (The Wire)]
                       ↓
[Step 1: Application Servers & Asynchronous Messaging]
                       ↓
[Step 2: Databases, Storage Engines & Data Modeling (The Disk)]
                       ↓
[Step 3: Caching Strategies & Memory Systems]
                       ↓
[Step 4: Distributed Systems Theory, Consensus & Transactions]
                       ↓
[Step 5: Resiliency, SRE & Operations at Planet Scale]
                       ↓
[Step 6: SDE-3 Interview Framework & Back-of-the-Envelope Math]
                       ↓
[Step 7: 18 Progressive System Design Problems (Tiers 1 to 4)]
```

---

## 2. Verified Authoritative Sources (100% Working Links)

All links below are verified official sources, academic courses, and primary whitepapers:

| Resource | Instructor / Source | Focus | Verified Link |
| :--- | :--- | :--- | :--- |
| **Cambridge Distributed Systems** | Dr. Martin Kleppmann *(Author of DDIA)* | 8-lecture undergraduate course on RPCs, consensus, replication, and physical vs logical time | [YouTube Playlist](https://www.youtube.com/playlist?list=PLeKd45zvjcDFUEv_ohr_HdUFe97RItdiB) \| [Course Notes PDF](https://www.cl.cam.ac.uk/teaching/2122/ConcDisSys/dist-sys-notes.pdf) |
| **MIT 6.824: Distributed Systems** | Prof. Robert Morris | Real papers: Google GFS, Spanner, Raft, ZooKeeper, FaRM | [YouTube Channel](https://www.youtube.com/@6.824/videos) \| [Course Syllabus & Labs](https://pdos.csail.mit.edu/6.824/) |
| **System Design Primer** | Donne Martin | The open-source standard for system design fundamentals | [GitHub Repository](https://github.com/donnemartin/system-design-primer) |
| **Database & System Internals** | Arpit Bhayani *(Ex-Google/Unacademy)* | Deep dives into Redis, LSM Trees, Kafka, Consistent Hashing | [System Design Playlist](https://www.youtube.com/playlist?list=PLsdq-3Z1EPT27BuTnJ_trF7BsaTpYLqst) \| [Database Engineering Playlist](https://www.youtube.com/playlist?list=PLsdq-3Z1EPT2C-Da7Jscr7NptGcIZgQ2l) |
| **Backend & Networking Engineering** | Hussein Nasser | Deep TCP/UDP, HTTP/2/3, TLS, Postgres indexing, connection pooling | [YouTube Channel](https://www.youtube.com/@hnasr) |
| **Designing Data-Intensive Applications (DDIA)** | Martin Kleppmann | The definitive industry textbook for distributed systems | Mandatory reading for SDE-3 (Chapters 1–11) |
| **System Design School Primer** | SystemDesignSchool.io | Practical interview framework: Linguistic decomposition (Verbs/Nouns/Adjectives) & Justified Architecture | [Primer Guide](https://systemdesignschool.io/primer) |

### The Essential Whitepapers (Primary Sources)
* **Google GFS (2003):** [The Google File System](https://research.google/pubs/pub51/)
* **Google Bigtable (2006):** [Bigtable: A Distributed Storage System](https://research.google/pubs/pub27898/)
* **Google Spanner (2012):** [Spanner: Google’s Globally-Distributed Database](https://research.google/pubs/pub39966/)
* **Google Chubby (2006):** [The Chubby Lock Service](https://research.google/pubs/pub27897/)
* **Amazon Dynamo (2007):** [Dynamo: Amazon's Highly Available Key-value Store](https://www.allthingsdistributed.com/files/amazon-dynamo-sosp2007.pdf)
* **Apache Kafka (2011):** [Kafka: A Distributed Messaging System for Log Processing](https://www.microsoft.com/en-us/research/wp-content/uploads/2017/09/Kafka.pdf)

---

## 3. The Comprehensive "0 to 1" SDE-3 Curriculum

---

### Step 0: Networking, OS I/O & Communication Protocols (The Wire)
*Goal: Understand how data moves from client silicon through the operating system kernel and across physical cables.*

- [ ] **0.1 OSI Model vs TCP/IP Stack & Sockets**
  - **Concepts:** Physical, Data Link, Network (IP routing, CIDR), Transport (TCP/UDP), Application. Sockets, file descriptors, packet headers, MTU (Maximum Transmission Unit), MSS.
  - **Resources:** [System Design Primer: OSI & Networking](https://github.com/donnemartin/system-design-primer#communication)
- [ ] **0.2 TCP Internals vs UDP**
  - **Concepts:** TCP 3-way handshake (SYN, SYN-ACK, ACK), 4-way teardown (FIN, TIME_WAIT socket exhaustion), Sequence & ACK numbers, Flow Control (Sliding Window), Congestion Control (Slow Start, AIMD, BBR). When to use UDP (DNS, Voice, Video Streaming, Gaming).
  - **Resources:** [Hussein Nasser: TCP Handshake Deep Dive](https://www.youtube.com/@hnasr)
- [ ] **0.3 The Evolution of Web Protocols: HTTP/1.1 -> HTTP/2 -> HTTP/3**
  - **Concepts:** HTTP/1.0 (new TCP conn per request) vs HTTP/1.1 (Keep-Alive, Head-of-Line blocking) vs HTTP/2 (Binary framing layer, Multiplexed streams over single TCP conn, HPACK header compression, server push) vs HTTP/3 (QUIC over UDP, zero head-of-line blocking across packet drop, 0-RTT connection resumption).
  - **Resources:** [Hussein Nasser: HTTP/2 vs HTTP/3](https://www.youtube.com/@hnasr)
- [ ] **0.4 Real-Time Bidirectional Communication Patterns**
  - **Concepts:** Short Polling (high server load) vs Long Polling (hanging GET, connection timeouts) vs Server-Sent Events (SSE: unidirectional persistent text stream) vs WebSockets (full-duplex persistent bidirectional TCP) vs WebRTC (peer-to-peer UDP media).
  - **Resources:** [System Design Primer: Communication Patterns](https://github.com/donnemartin/system-design-primer#communication)
- [ ] **0.5 DNS & Edge Routing Infrastructure**
  - **Concepts:** Recursive vs Authoritative DNS resolvers, DNS Record types (A, AAAA, CNAME, ALIAS, MX, NS, PTR, TTL values). GeoDNS, Anycast routing (BGP routing to nearest data center), CDN edge caching, Origin Shield, TLS/SSL termination at edge, SNI (Server Name Indication).
  - **Resources:** [System Design Primer: DNS](https://github.com/donnemartin/system-design-primer#domain-name-system)
- [ ] **0.6 Load Balancing: Layer 4 vs Layer 7 & Algorithms**
  - **Concepts:** L4 (Transport layer: IP + Port, high throughput, no SSL termination) vs L7 (Application layer: inspects HTTP headers, cookies, URL paths; SSL termination, gRPC routing).
  - **Algorithms:** Round Robin, Weighted Round Robin, Least Connections, IP Hash.
  - **Consistent Hashing Deep Dive:** Consistent hashing ring, virtual nodes (vnodes) to prevent hot spots, bounded-load consistent hashing (Google paper).
  - **Resources:** [Arpit Bhayani: Consistent Hashing Explained](https://www.youtube.com/playlist?list=PLsdq-3Z1EPT27BuTnJ_trF7BsaTpYLqst)

---

### Step 1: Application Servers & Asynchronous Messaging
*Goal: Understand how application servers process concurrent requests and decouple microservices.*

- [ ] **1.1 Server Concurrency Models (OS Kernel to Application)**
  - **Concepts:** Thread-per-request (Apache HTTPD, blocking I/O, OS context switching overhead) vs Event-Driven Non-blocking I/O (`epoll` on Linux, `kqueue` on BSD, single-threaded event loops like Node.js / Nginx, Netty event loops). Reactive programming.
  - **Resources:** [Hussein Nasser: epoll and non-blocking I/O](https://www.youtube.com/@hnasr)
- [ ] **1.2 API Architecture Paradigms: REST vs gRPC vs GraphQL**
  - **Concepts:** RESTful constraints, HTTP verbs & idempotency semantics, Richardson Maturity Model. gRPC with Protocol Buffers (compact binary serialization, strict schema contracts, bi-directional streaming). GraphQL (client-driven queries, solving over-fetching and under-fetching, N+1 query problem).
  - **Resources:** [System Design Primer: REST vs RPC](https://github.com/donnemartin/system-design-primer#asynchronous-processing)
- [ ] **1.3 Asynchronous Communication & Message Brokers**
  - **Concepts:** Synchronous RPC coupling vs Asynchronous Event-Driven decoupling. Point-to-Point queues vs Publish-Subscribe topics. Competing consumers pattern. Message ordering guarantees.
  - **RabbitMQ (AMQP):** Exchanges (Direct, Fanout, Topic, Headers), Bindings, Dead-Letter Queues (DLQ), Consumer Acknowledgments (ACK/NACK).
  - **Apache Kafka Architecture (The Log Paradigm):** Append-only commit log, Partitioning, Consumer Groups, Offset tracking, Log compaction, In-Sync Replicas (ISR), Zero-Copy OS transfer (`sendfile`), High Watermark.
  - **Resources:** [Arpit Bhayani: How Kafka Works Internally](https://www.youtube.com/playlist?list=PLsdq-3Z1EPT27BuTnJ_trF7BsaTpYLqst) + [Kafka Whitepaper](https://www.microsoft.com/en-us/research/wp-content/uploads/2017/09/Kafka.pdf)

---

### Step 2: Databases, Storage Engines & Data Modeling (The Disk)
*Goal: Understand how storage engines write bytes to magnetic platters, SSDs, and NVMe drives.*

- [ ] **2.1 Relational Database Foundations & ACID**
  - **Concepts:** Relational model, Normalization (1NF, 2NF, 3NF, BCNF) vs Denormalization.
  - **ACID Deep Dive:**
    - *Atomicity:* Write-Ahead Log (WAL) undo/redo logging.
    - *Consistency:* Invariants, foreign keys, schema rules.
    - *Isolation:* Preventing concurrent anomalies.
    - *Durability:* `fsync()` to persistent disk, battery-backed write cache.
  - **Isolation Levels & Anomalies:** Read Uncommitted, Read Committed, Repeatable Read, Serializable, Snapshot Isolation.
  - **Anomalies:** Dirty reads, Non-repeatable reads, Phantom reads, Write skew, Lost updates.
  - **Locking:** Shared (S) vs Exclusive (X) locks, Two-Phase Locking (2PL), Pessimistic locking (`SELECT FOR UPDATE`), Optimistic Concurrency Control (OCC with version column).
  - **Resources:** [DDIA Chapter 7: Transactions] + [Hussein Nasser: Database Isolation Levels](https://www.youtube.com/@hnasr)
- [ ] **2.2 Indexing Internals: B+ Trees vs Hash vs Bitmap**
  - **Concepts:** Clustered Index (data stored inside index leaves) vs Non-Clustered Secondary Index (leaves store pointers/primary keys).
  - **B+ Tree Mechanics:** Root, internal nodes, leaf nodes with bidirectional linked lists for range scans; page splits, fill factor, node fan-out, IOPS calculation.
  - **Composite Indexes:** Leftmost prefix rule, index selectivity, covering index (Index-Only Scan).
  - **Specialized Indexes:** Hash index (O(1) exact lookups, no range scans), Bitmap index (low-cardinality columns), GiST/SP-GiST/BRIN (Postgres geospatial and range data), Inverted index (Full-text search, Elasticsearch).
  - **Resources:** [Arpit Bhayani: Database Engineering](https://www.youtube.com/playlist?list=PLsdq-3Z1EPT2C-Da7Jscr7NptGcIZgQ2l)
- [ ] **2.3 Storage Engines Under the Hood: B+ Trees vs LSM Trees & SSTables**
  - **Concepts:** The fundamental trade-off: Random I/O vs Sequential I/O.
  - **LSM-Tree Internals (RocksDB, Cassandra, ScyllaDB):** In-memory Memtable (SkipList / Red-Black Tree), Write-Ahead Log (WAL) for durability, Immutable SSTables (Sorted String Tables) flushed to disk.
  - **Compaction Mechanics:** Size-Tiered Compaction vs Leveled Compaction; handling tombstone deletes.
  - **Read Optimizations:** Bloom Filters (preventing disk reads for non-existent keys), Sparse Index in RAM.
  - **Write Amplification vs Read Amplification vs Space Amplification (The RUM Conjecture).**
  - **Resources:** [DDIA Chapter 3: Storage and Retrieval] + [Arpit Bhayani: How LSM Trees Work](https://www.youtube.com/playlist?list=PLsdq-3Z1EPT2C-Da7Jscr7NptGcIZgQ2l)
- [ ] **2.4 The NoSQL Landscape & Selection Matrix**
  - **Key-Value Stores (Redis, Memcached):** Single-threaded event loop, in-memory data structures (Strings, Hashes, Lists, Sets, Sorted Sets, HyperLogLog, Bitmaps), persistence (RDB snapshots vs AOF append-only file), Redis Sentinel (HA) vs Redis Cluster (hash slots).
  - **Document Stores (MongoDB):** BSON format, dynamic schemas, embedded documents vs references, replica sets (Oplog).
  - **Wide-Column Stores (Apache Cassandra):** Partition Key (determines node placement via Murmur3 hash) vs Clustering Key (determines on-disk sort order within SSTable), peer-to-peer ring without master.
  - **Time-Series Stores (Prometheus, InfluxDB):** Gorilla compression (XOR timestamp delta, delta-of-deltas for float values), retention policies.
  - **Graph Stores (Neo4j):** Index-free adjacency, Cypher query language.
  - **Resources:** [System Design Primer: NoSQL](https://github.com/donnemartin/system-design-primer#nosql)
- [ ] **2.5 Database Scaling: Replication, Partitioning & Sharding**
  - **Replication Topologies:** Single-leader (Master-Replica), Multi-leader (Active-Active), Leaderless (Dynamo-style). Replication lag, read-your-own-writes consistency, monotonic reads.
  - **Sharding Strategies:** Horizontal vs Vertical sharding. Shard Keys: Range-based (hot-spot hazard on sequential IDs) vs Hash-based (uniform distribution, no range queries) vs Directory-based (lookup service).
  - **Sharding Challenges:** Cross-shard queries/joins, distributed deadlocks, resharding and data migration at zero downtime.
  - **Resources:** [DDIA Chapter 5 & 6: Replication and Partitioning]

---

### Step 3: Caching Strategies & Memory Systems
*Goal: Eliminate latency and protect backend databases from read exhaustion.*

- [ ] **3.1 Caching Hierarchy & Topologies**
  - **Levels:** Client/Browser Cache, CDN (Edge), Reverse Proxy (Nginx), Application In-Memory Cache (Guava/Caffeine), Distributed Cache (Redis/Memcached).
  - **Trade-offs:** In-memory local cache (zero network hop, memory duplication, cache inconsistency across instances) vs Distributed shared cache (network hop, centralized consistency, connection limits).
- [ ] **3.2 Caching Invalidation & Writing Patterns**
  - **Cache-Aside (Lazy Loading):** App reads cache; on miss, reads DB, writes to cache. Cache invalidation on write.
  - **Read-Through:** App treats cache as the main data store; cache fetches from DB on miss.
  - **Write-Through:** App writes to cache; cache synchronously writes to DB before returning success.
  - **Write-Behind (Write-Back):** App writes to cache; cache asynchronously batch-writes to DB (high write throughput, risk of data loss on crash).
  - **Write-Around:** App writes directly to DB, bypassing cache.
  - **Resources:** [System Design Primer: Caching](https://github.com/donnemartin/system-design-primer#caching)
- [ ] **3.3 The 4 Deadly Cache Disasters & Production Defenses**
  - **1. Cache Stampede / Thundering Herd:** Thousands of concurrent misses when a hot key expires. *Defense:* Mutex locking, Probabilistic Early Expiration (XFetch algorithm).
  - **2. Cache Penetration:** Queries for non-existent keys bypass cache and hammer DB. *Defense:* Bloom filters at cache layer, caching null values with short TTL.
  - **3. Cache Breakdown:** A single ultra-hot key expires. *Defense:* Permanent key with asynchronous background refresh worker.
  - **4. Cache Avalanche:** Massive number of keys expire at the exact same second. *Defense:* Add uniform random jitter to TTL values.
- [ ] **3.4 Cache Eviction Algorithms**
  - **Algorithms:** LRU (Least Recently Used), LFU (Least Frequently Used), FIFO, Two-Queue (2Q), W-TinyLFU (Window TinyLFU used in Caffeine).

---

### Step 4: Distributed Systems Theory, Consensus & Transactions
*Goal: The SDE-3 master competency. Reason about correctness in the presence of network partitions, clock drift, and machine failures.*

- [ ] **4.1 The Physics of Distributed Systems & Time**
  - **Concepts:** The 8 Fallacies of Distributed Computing. Network partitions, packet loss, asymmetric network links.
  - **Physical Clocks:** Time-of-Day clocks (wall clock, NTP synchronization, leap seconds, clock drift) vs Monotonic Clocks (measuring elapsed time). Why wall clocks cannot be used for distributed ordering!
  - **Google TrueTime API (Spanner):** Atomic clocks + GPS receivers per datacenter, bounded time uncertainty `[earliest, latest]`, Commit-Wait rule (wait `2 * uncertainty` before committing to guarantee linearizability).
  - **Logical Clocks:** Lamport Timestamps (partial ordering, causality), Vector Clocks (detecting concurrent conflicting writes).
  - **Resources:** [Cambridge Distributed Systems Lecture 3 & 4: Time and Clocks](https://www.youtube.com/playlist?list=PLeKd45zvjcDFUEv_ohr_HdUFe97RItdiB) + [DDIA Chapter 8: The Trouble with Distributed Systems]
- [ ] **4.2 The CAP Theorem & PACELC Theorem Deep Dive**
  - **CAP Theorem (Brewer / Gilbert & Lynch):**
    - *Consistency (Linearizability):* Every read receives the most recent write or an error.
    - *Availability:* Every non-failing node returns a non-error response (without guarantee of latest data).
    - *Partition Tolerance:* The system continues to operate despite arbitrary dropped/delayed network messages.
    - *Why "Pick 2 of 3" is a myth:* Partitions are unavoidable in physical networks; you choose CP or AP when P occurs!
  - **PACELC Theorem (Abadi):**
    - If **P**artition: trade-off between **A**vailability and **C**onsistency.
    - **E**lse (normal operation): trade-off between **L**atency and **C**onsistency.
  - **Consistency Hierarchy:** Strict Linearizability -> Sequential Consistency -> Causal Consistency -> Read-Your-Own-Writes -> Monotonic Reads -> Eventual Consistency.
  - **Resources:** [Cambridge Distributed Systems Lecture 7](https://www.youtube.com/playlist?list=PLeKd45zvjcDFUEv_ohr_HdUFe97RItdiB) + [DDIA Chapter 9]
- [ ] **4.3 Quorums & Dynamo-Style Leaderless Replication**
  - **Quorum Mathematics:** `N` replicas, `W` write quorum, `R` read quorum. Strict Quorum condition: `R + W > N`.
  - **Sloppy Quorums & Hinted Handoff:** Writing to temporary nodes during network partitions to maintain availability (AP mode).
  - **Anti-Entropy with Merkle Trees:** Cryptographic hash trees for efficient comparison of out-of-sync replicas without transferring data.
  - **Conflict-Free Replicated Data Types (CRDTs):** Operation-based vs State-based CRDTs, G-Counter, PN-Counter, LWW-Element-Set, OR-Set.
  - **Resources:** [Amazon Dynamo Paper](https://www.allthingsdistributed.com/files/amazon-dynamo-sosp2007.pdf) + [Cambridge Lecture 5: Replication](https://www.youtube.com/playlist?list=PLeKd45zvjcDFUEv_ohr_HdUFe97RItdiB)
- [ ] **4.4 Distributed Consensus Protocols: Raft & Paxos**
  - **The Consensus Problem:** Agreement on a single value or log across unreliable nodes (FLP Impossibility theorem).
  - **Raft Consensus Protocol:**
    - Node states: Leader, Follower, Candidate.
    - Randomized election timers, RequestVote RPC.
    - AppendEntries RPC, log matching invariant, leader completeness invariant.
    - Joint consensus cluster membership changes.
  - **Paxos / Multi-Paxos:** Proposers, Acceptors, Learners. Phase 1 (Prepare/Promise), Phase 2 (Accept/Accepted).
  - **Distributed Coordination Engines:** etcd (Raft-based) vs ZooKeeper (ZAB protocol) vs Google Chubby (Paxos). Leader election, distributed locks, session leases, watchers.
  - **Resources:** [MIT 6.824 Lecture 5 & 6: Raft](https://www.youtube.com/@6.824/videos) + [Visual Raft Guide](https://thesecretlivesofdata.com/raft/)
- [ ] **4.5 Distributed Transactions in Microservices**
  - **Two-Phase Commit (2PC):** Prepare phase, Commit phase, Coordinator single-point-of-failure and blocking hazard.
  - **Three-Phase Commit (3PC):** CanCommit, PreCommit, DoCommit (non-blocking under crash failures, fails under network partitions).
  - **The Saga Pattern:**
    - *Choreography-based Saga:* Services publish domain events to Kafka; downstream services react and publish follow-up events.
    - *Orchestration-based Saga:* A centralized state coordinator (Temporal.io, AWS Step Functions) invokes services and orchestrates compensating rollback actions.
  - **Transactional Outbox Pattern + Change Data Capture (CDC):** Write domain state + outbox event in a single local DB transaction; Debezium reads DB WAL and streams events reliably to Kafka.
  - **Idempotency Keys:** Storing processed request tokens with unique constraints to guarantee exactly-once processing semantics.
  - **Resources:** [Microservices.io: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html) + [Hussein Nasser: Two-Phase Commit](https://www.youtube.com/@hnasr)

---

### Step 5: Resiliency, SRE & Operations at Planet Scale
*Goal: Ensure systems do not melt down when downstream dependencies fail or traffic spikes 100x.*

- [ ] **5.1 Failure Domains & Blast Radius Containment**
  - **Concepts:** Availability Zones (AZ), Regions, Autonomous Cell-based Architecture (Slack/AWS architecture dividing user traffic into independent cells to contain failures). Bulkhead Pattern (isolating thread pools and connection pools per dependency).
- [ ] **5.2 Taming Cascading Failures & Overload**
  - **Retry Storms & Exponential Backoff:** Why immediate retries take down struggling services.
  - **Full Jitter Formula:** `sleep = random_between(0, min(cap, base * 2 ^ attempt))`.
  - **Circuit Breaker Pattern:** Closed, Open, Half-Open states (Resilience4j / Envoy).
  - **Rate Limiting & Shedding Load:** Token Bucket, Leaky Bucket, Sliding Window Counter. Load shedding: dropping low-priority background traffic when p99 latency spikes.
  - **Deadlines & Cancellation Propagation:** gRPC deadline context; canceling downstream work when upstream client times out.
  - **Hedged Requests (Google SRE Pattern):** Sending a duplicate request to a backup server if the primary has not answered within the 95th percentile latency, slashing the 99.9th percentile tail latency.
  - **Resources:** [Google SRE Book: Addressing Cascading Failures](https://sre.google/sre-book/addressing-cascading-failures/) + [AWS Architecture: Exponential Backoff and Jitter](https://aws.amazon.com/blogs/architecture/exponential-backoff-and-jitter/)
- [ ] **5.3 Observability: The 3 Pillars at Scale**
  - **Metrics:** Counters, Gauges, Histograms. Time-series aggregation.
  - **Distributed Tracing:** OpenTelemetry, W3C TraceContext standard (TraceId, SpanId, Baggage) propagating across microservices.
  - **Structured Logging:** Centralized logging pipelines (Vector, Fluentbit, Kafka, Elasticsearch/ClickHouse).

---

### Step 6: SDE-3 Interview Framework & Back-of-the-Envelope Math
*Goal: Execute the 45-minute senior system design interview with absolute mastery.*

- [ ] **6.1 The Linguistic Decomposition Framework (System Design School Protocol)**
  - **Step 0: Verbs → Use Cases & Correctness Contracts:**
    - Extract operations: create, read, update, delete, search, notify, stream.
    - Define correctness invariants: deduplication, ordering guarantees, idempotency, data retention.
  - **Step 1: Nouns → Entities & Single-Source-of-Truth Ownership:**
    - Extract domain entities: users, orders, posts, ledger entries.
    - Establish strict service ownership boundaries: only one service owns write authority to an entity to eliminate conflicting writes.
  - **Step 2: Adjectives → Constraints & Architectural Forces:**
    - *Low-latency* → Redis precomputed caching, CDNs.
    - *Highly Available* → Asynchronous Kafka buffer, active-active replication, health checks.
    - *Reliable / Durable* → Write-Ahead Logs (WAL), retries with exponential backoff & full jitter, dead-letter queues.
    - *Scalable* → Horizontal stateless services, consistent hashing with virtual nodes.
  - **The Justified Architecture Law:**
    - Never draw unearned components. Every box on the canvas must be forced by an explicit adjective or SLA.

- [ ] **6.2 The 4-Stage Senior/Staff Interview Execution Protocol (45–60 Mins)**
  ```text
  1. Scope, Ambiguity & Linguistic Decomposition (5–7 mins):
     - Functional use cases (Verbs) and ownership boundaries (Nouns).
     - Non-functional forces (Adjectives): Latency SLAs (p99), Availability vs Consistency (CAP/PACELC).
     - Explicitly define out-of-scope boundaries.

  2. Capacity Estimation & Scale Math (5 mins):
     - Calculate QPS, Peak QPS, Bandwidth (ingress/egress), Storage (5 years), RAM (80/20 rule), IOPS.

  3. High-Level Architecture & API Contracts (12–15 mins):
     - REST/gRPC API signatures with request/response payloads.
     - Core Database Schema (Entities, Primary keys, Foreign keys, Shard keys).
     - End-to-end data flow diagram (Client -> Edge -> App -> Cache -> DB -> Queue).

  4. SDE-3 / Staff Deep Dive & Adversarial Stress Testing (18–20 mins):
     - Platform invariants: Distributed leases vs fencing tokens, cell-based shuffle sharding.
     - Storage engine justification: B+ Tree vs LSM, tombstone read timeouts, compaction stalls.
     - Failure resilience: Network partitions, clock skew / TrueTime, cascading retry storms, hedged requests.
  ```
- [ ] **6.3 Back-of-the-Envelope Math Cheatsheet**
  - **Time Conversions:**
    - 1 Day = 86,400 seconds (approx 10^5 seconds).
    - 1 Million requests/day = ~12 requests/second.
    - 100 Million requests/day = ~1,200 requests/second.
    - Peak Traffic = `Average QPS * (3 to 5)`.
  - **Data Sizing:**
    - Char = 1 byte, Int = 4 bytes, Long/UUID = 8–16 bytes, Timestamp = 8 bytes.
    - 1 KB = 10^3 bytes, 1 MB = 10^6 bytes, 1 GB = 10^9 bytes, 1 TB = 10^12 bytes, 1 PB = 10^15 bytes.
  - **Hardware Latency Numbers Every SDE-3 Must Know:**
    - L1 cache reference: ~0.5 ns
    - Main memory (RAM) reference: ~100 ns
    - Read 1 MB sequentially from memory: ~3,000 ns (3 µs)
    - SSD random read: ~16,000 ns (16 µs)
    - Read 1 MB sequentially from SSD: ~49,000 ns (49 µs)
    - Round trip within same datacenter: ~500,000 ns (0.5 ms)
    - Cross-continental round trip (NY to London): ~150,000,000 ns (150 ms)
  - **Resources:** [System Design Primer: Latency Numbers](https://github.com/donnemartin/system-design-primer#latency-numbers-every-programmer-should-know)

---

### Step 7: 18 Progressive System Design Interview Problems (From 0 to Planet Scale)

Each problem builds upon the previous tier:

---

#### Tier 1: Single-Component & Baseline Systems (Foundations)
*Master the 4-step interview rhythm, capacity estimation, and basic caching/sharding.*

- [ ] **Problem 01: Scalable URL Shortener (TinyURL / Bitly)**
  - **Core Focus:** Base62 encoding vs Key Generation Service (KGS), Counter service with Zookeeper, Cache stampede mitigation, Range partitioning vs MD5 hashing.
  - **Resources:** [System Design Primer: Design Pastebin](https://github.com/donnemartin/system-design-primer#design-pastebin)
- [ ] **Problem 02: Distributed Text Storage (Pastebin)**
  - **Core Focus:** Relational metadata DB vs Object Storage (S3/GCS) for paste contents, asynchronous cleanup of expired pastes, read-heavy caching.
- [ ] **Problem 03: Distributed Rate Limiter Service**
  - **Core Focus:** Token Bucket vs Leaky Bucket vs Sliding Window Counter, Centralized Redis with Lua scripts vs Local memory with async sync, Tier-based rate limits.
  - **Resources:** [Stripe: Scaling Your API with Rate Limiters](https://stripe.com/blog/rate-limiters)

---

#### Tier 2: Core Distributed Infrastructure (Intermediate)
*Design the distributed middleware that powers modern tech stacks.*

- [ ] **Problem 04: Distributed Key-Value Store (Amazon Dynamo Clone)**
  - **Core Focus:** Consistent hashing with virtual nodes, Vector clocks for conflict detection, Quorum reads/writes (`R + W > N`), Sloppy quorums + Hinted handoff, Merkle tree anti-entropy.
  - **Resources:** [Amazon Dynamo Paper](https://www.allthingsdistributed.com/files/amazon-dynamo-sosp2007.pdf)
- [ ] **Problem 05: Distributed In-Memory Cache (Redis / Memcached Architecture)**
  - **Core Focus:** Threading model (Single-threaded event loop vs Multi-threaded I/O), Cluster sharding (Redis 16,384 hash slots), Eviction algorithms (LRU/LFU), Master-replica failover.
  - **Resources:** [Arpit Bhayani: Redis Internals](https://www.youtube.com/playlist?list=PLsdq-3Z1EPT0eElcdOON9fdaeaQjlyXDt)
- [ ] **Problem 06: Distributed Message Queue (Apache Kafka Architecture)**
  - **Core Focus:** Partitioning and log ordering, OS page cache + sequential disk writes, Zero-copy `sendfile`, In-Sync Replicas (ISR), Consumer rebalance protocol.
  - **Resources:** [Apache Kafka Paper](https://www.microsoft.com/en-us/research/wp-content/uploads/2017/09/Kafka.pdf)
- [ ] **Problem 07: Distributed Unique ID Generator (Twitter Snowflake / UUIDv7)**
  - **Core Focus:** 64-bit ID layout (Timestamp bits + Datacenter ID + Worker ID + Sequence bits), Clock skew backward drift handling, High-concurrency generation.

---

#### Tier 3: Real-World Consumer & Enterprise Platforms (Advanced)
*Multi-service architectures handling millions of concurrent users.*

- [ ] **Problem 08: Social Media Feed Platform (Twitter / Instagram)**
  - **Core Focus:** Fan-out on write (push model for normal users) vs Fan-out on read (pull model for celebrities like Elon Musk with 100M followers), Hybrid feed generation, Timeline caching, Social graph storage.
- [ ] **Problem 09: Ride-Hailing Geospatial Platform (Uber / Lyft)**
  - **Core Focus:** Ingesting 10M driver GPS updates/sec, Spatial indexing: Geohash vs Google S2 vs Uber H3 hexagonal hierarchical index, Proximity lookup, Matching engine, Dynamic surge pricing.
  - **Resources:** [Uber Engineering: H3 Spatial Index](https://www.uber.com/en-IN/blog/h3/)
- [ ] **Problem 10: Real-Time Chat & Messaging Platform (Discord / WhatsApp)**
  - **Core Focus:** 50M persistent WebSocket connections, Ephemeral gateway routing backplane, User presence server with heartbeat fanout, Message storage partitioned by `(channel_id, bucket)` in Cassandra.
  - **Resources:** [Discord: How Discord Stores Billions of Messages](https://discord.com/blog/how-discord-stores-billions-of-messages)
- [ ] **Problem 11: Global Video Streaming & Transcoding Platform (YouTube / Netflix)**
  - **Core Focus:** Resumable chunked upload, Distributed transcoding DAG (H.264, VP9, AV1 at multiple bitrates), Adaptive Bitrate Streaming (HLS/DASH), CDN caching and origin shield.
- [ ] **Problem 12: High-Concurrency Flash Sale & Reservation System (Ticketmaster)**
  - **Core Focus:** Preventing overselling under 100k requests/sec for 100 inventory items, Distributed locking vs Redis Lua atomic reservation, Virtual waiting rooms (Queue decoupling), Multi-step checkout with temporary holds.

---

#### Tier 4: Planet-Scale & Tier-1 Infrastructure (Google / Meta SDE-3 Bar)
*The hardest systems testing consensus, strict consistency, and petabyte-scale storage.*

- [ ] **Problem 13: Globally Distributed ACID Database (Google Spanner)**
  - **Core Focus:** TrueTime API uncertainty intervals, Multi-Paxos groups per shard split across continents, Two-Phase Locking for read-write transactions, Lock-free snapshot isolation for read-only queries.
  - **Resources:** [Google Spanner Paper](https://research.google/pubs/pub39966/)
- [ ] **Problem 14: Payment Gateway & Digital Ledger Platform (Stripe / Square)**
  - **Core Focus:** Double-entry bookkeeping ledger (immutable transactions, credits must balance debits), Distributed idempotency keys, Exactly-once processing via Transactional Outbox + Kafka, Nightly reconciliation jobs.
  - **Resources:** [Stripe: Designing Robust and Idempotent APIs](https://stripe.com/blog/idempotency)
- [ ] **Problem 15: Distributed Web Crawler & Indexer (Google Search)**
  - **Core Focus:** Scalable URL Frontier (Priority queues, politeness delay per domain), Duplicate page detection via Bloom filters and SimHash, Distributed coordination via etcd, Terabyte-scale inverted index generation.
- [ ] **Problem 16: Real-Time Metrics & Alerting Pipeline (Prometheus / Datadog)**
  - **Core Focus:** Ingesting 50M data points/sec, Gorilla compression (XOR timestamp delta, delta-of-deltas float compression), Downsampling & rollup jobs, Real-time streaming rule evaluator.
  - **Resources:** [Facebook Gorilla Time-Series DB Paper](https://www.vldb.org/pvldb/vol8/p1816-teller.pdf)
- [ ] **Problem 17: Collaborative Real-Time Document Editing (Google Docs / Figma)**
  - **Core Focus:** Operational Transformation (OT) with central coordinator vs Conflict-Free Replicated Data Types (CRDTs) for peer-to-peer editing, Character-level conflict resolution, Cursor presence tracking.
- [ ] **Problem 18: Scalable Blob Storage & Visual Search (Google Photos / Colossus)**
  - **Core Focus:** Colossus chunk servers, Erasure Coding (Reed-Solomon 8+4) saving 50% storage over 3x replication, Metadata indexing with Bigtable, Vector similarity search for face/object search (HNSW / Faiss).
  - **Resources:** [Google Colossus File System Overview](https://cloud.google.com/blog/products/storage-data-transfer/a-peek-behind-the-colossus-curtain)

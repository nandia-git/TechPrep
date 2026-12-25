import type { LessonEnrichment } from './enrich_lld';

export const HLD_ENRICHMENTS: Record<string, LessonEnrichment> = {
  // TRACK 3: HLD FOUNDATIONS (Lessons 22-26)
  'hld-networking-io': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Tail Latency Defense: Connection Pooling, Hedged Requests & Load Shedding',
        instructorNarrative: [
          'At 100k QPS, opening a new TCP+TLS connection per request burns 3 RTTs and exhausts ephemeral ports (`TIME_WAIT`). Always keep persistent HTTP/2 or gRPC connection pools with health-checked keep-alives.',
          'When p99 latency spikes due to a noisy neighbor or GC pause on 1 of 100 replicas, Google\'s **Hedged Requests** (from *The Tail at Scale*) send a duplicate idempotent read after p95 latency (e.g., 15ms) and take whichever finishes first — slashing p99.9 latency by 5x for only ~5% extra load!',
        ],
        bulletPoints: [
          'Use HTTP/3 (QUIC over UDP) on flaky Indian 4G/5G mobile networks to eliminate TCP Head-of-Line blocking.',
          'Apply Hedged Requests ONLY to idempotent reads, and disable hedging under overload via a token-bucket retry budget.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Consistent Hashing', l4: 'Uses `hash(key) % N` (rehashes 90% of keys on node add)', l5: 'Consistent Hash Ring with 100–200 Virtual Nodes per server', l6: 'Bounded-Load Consistent Hashing (Google) or Jump Hash to prevent hot-key cascades' },
      { dimension: 'Transport & I/O', l4: 'Thread-per-request blocking I/O over HTTP/1.1', l5: 'Event-driven `epoll` (Netty/Nginx) + HTTP/2 multiplexing + SSE vs WebSockets', l6: 'HTTP/3 QUIC 0-RTT + L4 Maglev/ECMP + L7 Envoy + Hedged Requests for p99.9' },
    ],
    extraQuiz: [
      {
        id: 'q-22-extra-1',
        question: 'Why does HTTP/2 still suffer from Head-of-Line (HoL) blocking on packet-lossy Indian 4G networks while HTTP/3 (QUIC) does not?',
        options: [
          'HTTP/2 multiplexes all streams over ONE TCP connection, so a single lost TCP packet stalls every stream waiting for kernel retransmission; QUIC runs independent streams over UDP',
          'HTTP/2 does not support TLS encryption',
          'HTTP/3 sends every packet 3 times',
          'TCP cannot carry JSON payloads',
        ],
        correctIndex: 0,
        explanation: 'TCP guarantees strict byte-stream order at the kernel layer; QUIC moves stream framing into user-space over UDP so packet loss in stream A never stalls stream B.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-22-2',
        interviewerQuestion: 'Should you use WebSockets, Server-Sent Events (SSE), or Long Polling for a live Swiggy order-tracking map and an LLM token stream?',
        whatTripsSde2: 'Defaulting to WebSockets for everything.',
        sde3ModelAnswer: 'Both live order-tracking and LLM token streaming are **unidirectional server-to-client** pushes! **SSE over HTTP/2** is strictly simpler than WebSockets: it works through corporate proxies/L7 load balancers natively, auto-reconnects with `Last-Event-ID`, and avoids stateful WebSocket upgrade overhead. Reserve WebSockets for true bidirectional low-latency messaging (WhatsApp chat, collaborative docs, gaming).',
        mutationTwist: 'How many concurrent idle WebSocket connections can a single 16-core Linux server hold, and what kernel limits must you tune (`ulimit -n`, `somaxconn`)?',
      },
    ],
  },
  'hld-storage-engines': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Write Skew, MVCC Vacuuming & Choosing the Right Shard Key',
        instructorNarrative: [
          'Even at `REPEATABLE READ` (Snapshot Isolation), two concurrent transactions can read the same snapshot and update *disjoint* rows, violating a cross-row invariant (**Write Skew** — e.g., two on-call doctors both checking `count(on_call) >= 2` and both going off-call!). Fix Write Skew with `SELECT ... FOR UPDATE` or `SERIALIZABLE` (SSI).',
          'In PostgreSQL MVCC, dead tuple versions accumulate until `AUTOVACUUM` reclaims them; under 10k updates/sec on a hot row, table bloat destroys B+Tree index scans unless you tune `fillfactor` (HOT updates) and vacuum aggressiveness.',
        ],
        bulletPoints: [
          'B+Trees optimize predictable point/range reads and ACID updates; LSM-Trees optimize write-heavy sequential appends at the cost of read & compaction amplification.',
          'Always justify your shard key against BOTH query access patterns AND hot-partition skew.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Isolation & Anomalies', l4: 'Assumes Postgres default `READ COMMITTED` prevents race conditions', l5: 'Explains MVCC, `SELECT FOR UPDATE`, and Optimistic Locking (`version`)', l6: 'Demonstrates Write Skew under Snapshot Isolation and fixes via `FOR UPDATE` / `SERIALIZABLE` SSI' },
      { dimension: 'LSM Internals', l4: 'Says "Cassandra is faster for writes because it is NoSQL"', l5: 'Explains WAL -> Memtable -> Immutable SSTables -> Compaction + Bloom Filters', l6: 'Compares Size-Tiered vs Leveled Compaction, tombstone accumulation, and space vs write amplification' },
    ],
    extraQuiz: [
      {
        id: 'q-23-extra-1',
        question: 'In an LSM-Tree database (Cassandra/RocksDB), why can deleting 90% of rows in a partition actually make `SELECT` queries SLOWER until compaction runs?',
        options: [
          'Deletes write **Tombstone** markers into new SSTables; range scans must read and skip millions of tombstones across SSTable levels until compaction purges them after `gc_grace_seconds`',
          'Because LSM-Trees do not support `DELETE`',
          'Because Bloom Filters stop working after any delete',
          'Because deletes trigger a full cluster reboot',
        ],
        correctIndex: 0,
        explanation: 'Tombstones are a classic Cassandra/ScyllaDB production failure mode; time-series workloads should use TTL + Time-Window Compaction Strategy (TWCS) or drop whole time-bucket tables.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-23-2',
        interviewerQuestion: 'You chose UUIDv4 as the Primary Key in a 500M-row MySQL InnoDB table. Why did insert throughput suddenly collapse by 10x after the table exceeded RAM?',
        whatTripsSde2: 'Blaming network latency or suggesting adding more read replicas.',
        sde3ModelAnswer: 'InnoDB uses a **Clustered B+Tree Index** ordered by Primary Key. Random UUIDv4 keys insert into random leaf pages across the entire 200GB index, causing constant **B+Tree page splits**, 50% page fill fragmentation, and random disk cache misses! Switch to **UUIDv7 / ULID / Snowflake** (time-ordered monotonic IDs) so inserts append sequentially to the rightmost leaf page.',
        mutationTwist: 'When DOES a monotonic primary key become an anti-pattern (hint: distributed range-sharded stores like HBase/Spanner)?',
      },
    ],
  },
  'hld-caching-disasters': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Cache-DB Consistency & Multi-Tier Caching (L1 Local + L2 Redis)',
        instructorNarrative: [
          'For ultra-hot celebrity keys (Virat Kohli profile, IPL live score) at 500k QPS, even a single Redis shard melts (max ~100k ops/sec per core). Put an **L1 In-Process Local Cache** (Caffeine, 1–5 second TTL) in front of **L2 Redis Cluster** — absorbing 99% of hot-key traffic at 100ns RAM latency with zero network hops!',
          'On writes, prefer **Update DB -> Delete Cache** (not Update Cache, which suffers out-of-order overwrite races!) and for mission-critical freshness, invalidate cache asynchronously via **CDC (Debezium -> Kafka -> Cache Invalidator)** so dual-write failures never leave permanently stale entries.',
        ],
        bulletPoints: [
          'Defeat the 4 disasters: Penetration (Bloom Filter + negative caching), Stampede (Single-flight mutex / probabilistic early refresh), Avalanche (jittered TTLs), Hot Key (L1 Caffeine + key salting).',
          'Never treat Redis as a durable source of truth without an authoritative backing store.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Hot-Key Mitigation', l4: 'Says "add more Redis Cluster shards" (useless — 1 key hashes to 1 shard!)', l5: 'Adds L1 in-process Caffeine cache (short TTL) or replicated read replicas', l6: 'Combines L1 local cache + dynamic hot-key detection + key salting (`key#0..9`) for write-hot counters' },
      { dimension: 'Cache Invalidation', l4: 'Updates Redis then updates DB (race condition & dual-write drift)', l5: 'Updates DB first then deletes Redis key + bounded TTL safety net', l6: 'CDC (Debezium) stream-driven cache invalidation with version/timestamp guards' },
    ],
    extraQuiz: [
      {
        id: 'q-24-extra-1',
        question: 'Why does adding 20 more shards to Redis Cluster NOT fix a single hot key receiving 300,000 GETs/sec?',
        options: [
          'Because one key hashes to exactly ONE hash slot on ONE primary shard; fix with L1 in-process local caching (Caffeine) or read replicas / key replication',
          'Because Redis Cluster only supports 16 shards',
          'Because `GET` commands bypass Redis Cluster',
          'Because Redis is single-threaded only on writes',
        ],
        correctIndex: 0,
        explanation: 'Horizontal sharding spreads *many* keys across nodes, not *one* hot key. L1 local caching or key-suffix replication is required for hot-key absorption.',
      },
      {
        id: 'q-24-extra-2',
        question: 'How does **TTL Jitter** (`baseTtl + random(0, 20%)`) prevent a **Cache Avalanche**?',
        options: [
          'It spreads out key expirations over time so 10 million cached items warmed at the same time do not expire in the exact same second and crush the database',
          'It compresses Redis keys by 20%',
          'It disables eviction completely',
          'It replicates keys across 3 regions',
        ],
        correctIndex: 0,
        explanation: 'Synchronized TTL expiry causes massive sudden database load spikes; adding random jitter smooths cache-miss refreshes evenly.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-24-2',
        interviewerQuestion: 'During a cache stampede, you added a distributed Redis mutex lock so only 1 app server queries Postgres. What happens if that 1 server crashes while holding the lock?',
        whatTripsSde2: 'Forgetting a short lease TTL on the lock, leaving all 500 app servers blocked forever.',
        sde3ModelAnswer: 'Set a short TTL (e.g., 2s) on the single-flight lock, serve **stale-while-revalidate** data to waiting callers if available, and use **Probabilistic Early Expiration (XFetch)** so a background worker refreshes hot keys *before* TTL expires — eliminating stampedes altogether without blocking user threads.',
        mutationTwist: 'When is Write-Behind (Write-Back) caching acceptable, and when is it a catastrophic bug?',
      },
    ],
  },
  'hld-kafka-async': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Poison Pills, Dead-Letter Queues & Backpressure at Scale',
        instructorNarrative: [
          'One malformed JSON event ("poison pill") in a Kafka partition can crash your consumer in an infinite retry loop — stalling **every subsequent message** in that partition because Kafka commits offsets sequentially!',
          'Production SDE-3 pattern: classify errors into **transient** (5xx/timeout -> bounded retry topic with exponential delay) vs **permanent** (schema/validation bug -> route immediately to a **Dead-Letter Queue (DLQ)** with original headers + stack trace + alert, then commit the offset so healthy traffic keeps flowing).',
        ],
        bulletPoints: [
          'Transactional Outbox solves the DB-to-Kafka dual-write gap; downstream consumers STILL require **idempotent deduplication** for true end-to-end safety!',
          'Never let 1 poison-pill message block an entire partition — route permanent failures to a DLQ.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Dual-Write Safety', l4: 'Writes to Postgres then calls `kafka.send()` directly in the request handler', l5: 'Transactional Outbox table committed in the same DB ACID transaction + Debezium CDC', l6: 'Outbox + Idempotent Consumer (`processed_event_ids` unique table) + DLQ & lag SLO alerting' },
      { dimension: 'Ordering & Parallelism', l4: 'Creates 1 partition for global order (cannot scale!)', l5: 'Partitions by entity key (`orderId`/`userId`) for per-entity ordering + consumer group scaling', l6: 'Handles hot-partition skew, CooperativeStickyAssignor zero-stop rebalances, and `min.insync.replicas=2` + `acks=all`' },
    ],
    extraQuiz: [
      {
        id: 'q-25-extra-1',
        question: 'Does the Transactional Outbox + Debezium CDC pattern guarantee end-to-end exactly-once side effects (like sending an email or charging a bank)?',
        options: [
          'No — it guarantees **at-least-once** atomic publication from DB to Kafka; consumers can still receive duplicates on rebalance/crash and MUST be idempotent',
          'Yes — it magically makes external HTTP APIs exactly-once',
          'No — it only provides at-most-once delivery',
          'Yes — because Kafka deletes duplicate emails automatically',
        ],
        correctIndex: 0,
        explanation: 'Transactional Outbox closes the DB-to-broker dual-write gap, yielding reliable at-least-once delivery. End-to-end correctness always requires idempotent consumers.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-25-2',
        interviewerQuestion: 'Your Kafka topic has 12 partitions, and traffic just tripled. You scale your Kubernetes consumer Deployment from 12 pods to 36 pods, yet consumer lag does not improve at all. Why?',
        whatTripsSde2: 'Blaming Kafka broker CPU or increasing `max.poll.records`.',
        sde3ModelAnswer: 'In Kafka, **max parallelism within one Consumer Group equals the number of partitions (12)** — the extra 24 pods sit completely idle! To scale beyond 12 consumers, either increase the partition count (noting key-hash remapping!) or decouple slow I/O inside each pod using a **key-ordered in-memory worker pool** (like Confluent Parallel Consumer) while tracking per-offset completion.',
        mutationTwist: 'What happens to in-flight message ordering if you increase a topic from 12 to 24 partitions while live traffic is flowing?',
      },
    ],
  },
  'hld-distributed-theory': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Clock Skew, Hybrid Logical Clocks (HLC) & Multi-Region Active-Active Conflicts',
        instructorNarrative: [
          'Wall clocks across servers drift by 10–100ms under NTP, meaning Last-Write-Wins (LWW) using `System.currentTimeMillis()` silently drops newer writes! Google Spanner solves this with **TrueTime** (GPS + atomic clocks + commit-wait over the uncertainty window `epsilon`), while CockroachDB/Yugabyte use **Hybrid Logical Clocks (HLC)** combining physical time with Lamport logical counters.',
          'In Multi-Region Active-Active systems, explicitly separate data by conflict strategy: financial balances require **Single-Region Leader / Consensus (CP)**, shopping carts can merge via **CRDTs (OR-Set)**, and user preferences can tolerate **LWW with HLC**.',
        ],
        bulletPoints: [
          'Distributed locks (Redis/Redlock) are an *efficiency* optimization, NEVER a correctness proof — authoritative storage MUST verify monotonic **Fencing Tokens**!',
          'Explain PACELC (`if Partition -> A vs C; Else -> Latency vs Consistency`), not just CAP.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Distributed Locking', l4: 'Uses Redis `SET NX EX 30` and assumes mutual exclusion', l5: 'Explains GC-pause zombie worker hazard and requires monotonic **Fencing Tokens** verified by storage', l6: 'Uses Raft/ZooKeeper/etcd leases with monotonically increasing `zxid`/term checked on every DB write (`WHERE token < :new_token`)' },
      { dimension: 'Quorum & Consensus', l4: 'Quotes "CAP theorem says pick 2 of 3"', l5: 'Applies PACELC + `W + R > N` quorum math + sloppy quorum / hinted handoff caveats', l6: 'Contrasts Raft leader-based linearizability vs Dynamo leaderless eventual consistency vs TrueTime/HLC' },
    ],
    extraQuiz: [
      {
        id: 'q-26-extra-1',
        question: 'Worker A acquires a 30s Redis lock (token 42), freezes in a 45s JVM GC pause, and wakes up to write to S3/Postgres after Worker B already acquired token 43. How do you guarantee Worker A cannot corrupt Worker B\'s state?',
        options: [
          'The storage server itself rejects any write whose `fencing_token` (42) is `< last_accepted_token` (43)',
          'Increase the Redis lock TTL to 60 seconds',
          'Use Redlock across 5 Redis nodes without fencing tokens',
          'Disable JVM garbage collection',
        ],
        correctIndex: 0,
        explanation: 'A lock service alone cannot stop a paused client from issuing a stale write. Only the authoritative storage layer enforcing monotonic fencing tokens guarantees safety.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-26-2',
        interviewerQuestion: 'If `W=2, R=2, N=3` satisfies `W + R > N`, does Dynamo/Cassandra guarantee strict linearizability (strong consistency)?',
        whatTripsSde2: 'Saying "Yes, `W + R > N` guarantees strong consistency!"',
        sde3ModelAnswer: 'NO! Kleppmann highlights 3 edge cases where `W + R > N` still returns stale data: (1) **Sloppy Quorums / Hinted Handoff** write to fallback nodes outside the home replica set, (2) **Concurrent writes** resolved by skewed wall-clock LWW drop a write, and (3) A **partial write failure** (1 of 2 replicas succeeded before returning error to client) leaves a newer value visible to some readers before rollback. True linearizability requires Raft/Paxos consensus.',
        mutationTwist: 'How do Read Repair and Merkle-Tree Anti-Entropy bring diverging replicas back in sync?',
      },
    ],
  },

  // TRACK 4A: CORE HLD DEEP DIVES (Lessons 27-32)
  'hld-url-shortener-snowflake': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Snowflake Clock-Skew Defense, Custom Aliases & Analytics Pipeline',
        instructorNarrative: [
          'In Snowflake IDs (`1 sign + 41ms timestamp + 10 datacenter/worker + 12 sequence = 4,096 IDs/ms/node`), what happens if NTP steps the server clock **backwards** by 50ms? Generating IDs with an earlier timestamp causes **duplicate ID collisions**! SDE-3 defense: if `drift <= 5ms`, spin-wait until clock catches up; if `drift > 5ms`, refuse requests and alert SRE (or switch to a pre-allocated **DB Hi/Lo Sequence Range** service like Flickr/Instagram).',
          'Decouple click analytics completely from the 302 redirect hot path: emit `(shortCode, ipHash, ua, ts)` asynchronously to Kafka -> Flink/ClickHouse so analytics spikes never add 1ms to redirects.',
        ],
        bulletPoints: [
          'Use `302 Found` (temporary redirect) if you need click analytics; `301 Moved Permanently` only if you want browsers to cache and bypass your servers.',
          'Never use raw auto-increment IDs directly in Base62 (exposes business volume & enables scraping) — XOR/Feistel-permute or use Snowflake/KGS.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'ID Generation', l4: 'MD5(url) truncated to 7 chars (collision retries on DB)', l5: '64-bit Snowflake ID -> Base62 or Pre-generated Key Generation Service (KGS) ranges', l6: 'Snowflake with NTP backward-clock guard + Feistel permutation to hide sequential business volume' },
      { dimension: 'Read Scaling & Caching', l4: 'Direct Postgres query on every redirect', l5: 'Redis Cluster (80/20 hot URLs) + Bloom Filter for nonexistent keys + CDN edge for 301s', l6: 'Multi-region read replicas + L1 local cache for viral links + async Kafka->ClickHouse analytics' },
    ],
    extraLabFiles: [
      {
        filename: 'schema_and_snowflake.sql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- Authoritative URL Mapping Table (Sharded by short_code hash / Cassandra partition key)
CREATE TABLE short_urls (
  short_code     VARCHAR(10) PRIMARY KEY, -- Base62(SnowflakeID) or custom alias
  long_url       TEXT NOT NULL,
  owner_user_id  BIGINT NOT NULL,
  expires_at     TIMESTAMPTZ,
  is_custom      BOOLEAN DEFAULT FALSE,
  created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Snowflake 64-bit Bit Layout:
-- [ 0 (1b) | timestamp_ms - epoch (41b -> 69 yrs) | dc_id (5b) | worker_id (5b) | seq (12b -> 4096/ms) ]
-- Guard: if (nowMs < lastMs) { if (lastMs - nowMs <= 5) waitUntil(lastMs); else throw ClockMovedBackwards(); }`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-27-2',
        question: 'Why do production URL shorteners choose HTTP `302 Found` instead of `301 Moved Permanently` when click-through analytics are required?',
        options: [
          'Browsers cache `301` permanently and skip hitting the shortener on repeat clicks, breaking analytics; `302` routes clicks through the service',
          'Because `301` does not work over HTTPS',
          'Because `302` compresses the long URL',
          'Because `301` is slower for browsers',
        ],
        correctIndex: 0,
        explanation: '301 minimizes server load via browser caching; 302 preserves visibility for analytics, A/B routing, and link expiration.',
      },
      {
        id: 'q-27-3',
        question: 'What happens in a 64-bit Snowflake ID generator if NTP adjusts a worker\'s system clock backwards by 200ms?',
        options: [
          'It risks generating duplicate IDs from the past millisecond; the worker must refuse/fence ID generation or wait out tiny (<5ms) drifts',
          'Nothing — Snowflake uses random UUIDs',
          'Sequence bits automatically become negative',
          'All other workers stop automatically',
        ],
        correctIndex: 0,
        explanation: 'Snowflake\'s uniqueness invariant depends strictly on non-decreasing timestamps per `(dc_id, worker_id)`.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-27-2',
        interviewerQuestion: 'An attacker writes a script requesting 500,000 random non-existent short codes per second (`/aB9x2K1`), bypassing Redis and hammering Postgres. How do you stop it?',
        whatTripsSde2: 'Only saying "add a WAF" or "scale Postgres".',
        sde3ModelAnswer: 'Layer 3 defenses: (1) **Edge Rate Limiter** per IP/ASN at Cloudflare/API Gateway, (2) **Negative Caching** in Redis (`short_code -> "404"` with 60s TTL), and (3) A **Counting Bloom Filter / Cuckoo Filter** in memory at the service tier (~120MB for 100M keys at 1% FP) that rejects 99% of bogus codes in <100ns without touching Redis or Postgres.',
        mutationTwist: 'How do you support instant deletion/takedown of a phishing short link across global CDN/caches?',
      },
    ],
  },
  'hld-distributed-rate-limiter': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Fail-Open vs Fail-Closed, Multi-Region Sync & Local Quota Batching',
        instructorNarrative: [
          'What happens if Redis Cluster has a 5-second failover? For a **Payment Gateway / Login Brute-Force** endpoint, fail **CLOSED** (or fall back to a stricter in-memory local rate limiter) so attackers cannot bypass protection. For a **Consumer Feed / E-commerce Browse** API, fail **OPEN** (with local per-pod safety caps) so a Redis blip never causes a 100% outage!',
          'At Cloudflare/Stripe global scale (millions of QPS across 20 regions), hitting a single central Redis adds 150ms cross-region RTT. Instead, each API gateway pod maintains a **local in-memory bucket** and asynchronously syncs delta counters to regional Redis every 100–500ms (trading <2% burst overshoot for 0.1ms p99 latency!).',
        ],
        bulletPoints: [
          'Always execute Redis rate-limit check-and-decrement inside a single **atomic Lua script** (never separate `GET` + `SET` round-trips!).',
          'Explicitly classify endpoints into Fail-Open (with local fallback cap) vs Fail-Closed (security/billing).',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Atomicity', l4: 'Separate Redis `GET` then `INCR` from app server (race condition!)', l5: 'Single atomic Redis Lua script (`EVALSHA`) executing Token Bucket / Sliding Window Counter', l6: 'Lua script + local pod token-batch pre-fetching (10 tokens/sync) to cut Redis QPS 10x' },
      { dimension: 'Resilience & Multi-Region', l4: 'Single Redis instance; if it dies, entire site returns 500', l5: 'Redis Cluster sharded by `tenantId` + explicit Fail-Open vs Fail-Closed policy per route', l6: 'Multi-region gossip/async delta sync + adaptive load shedding when downstream p99 degrades' },
    ],
    extraQuiz: [
      {
        id: 'q-28-2',
        question: 'Why must a Redis-backed Token Bucket rate limiter run as a Lua script (`EVALSHA`) instead of `GET` -> compute in Java -> `SET`?',
        options: [
          'Redis executes Lua scripts atomically on its single-threaded event loop, eliminating check-then-act races AND cutting 2 network RTTs to 1',
          'Because Java cannot parse Redis strings',
          'Because Lua scripts persist to PostgreSQL automatically',
          'Because Redis `SET` is not supported in Cluster mode',
        ],
        correctIndex: 0,
        explanation: 'Without Lua atomicity, 50 concurrent API gateway pods reading `tokens=1` would all allow the request, breaching the limit by 50x.',
      },
      {
        id: 'q-28-3',
        question: 'What is the main weakness of a naive Fixed-Window Counter (e.g., 100 req/min) compared to Sliding Window Counter?',
        options: [
          'Boundary burst spike: a client can send 100 requests at 00:59 and 100 at 01:01, achieving 200 reqs (2x limit) in 2 seconds',
          'Fixed-Window uses O(N) memory per request',
          'Fixed-Window cannot run in Redis',
          'Sliding Window Counter is O(N) memory',
        ],
        correctIndex: 0,
        explanation: 'Sliding Window Counter interpolates `prev_window * overlap_pct + cur_window` in O(1) memory, smoothing the 2x boundary spike cleanly.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-28-2',
        interviewerQuestion: 'One enterprise tenant on Stripe sends 500,000 req/sec, hot-spotting the single Redis Cluster shard owning `rl:tenant_mega`. How do you scale?',
        whatTripsSde2: 'Saying "add more Redis shards" (same single key still hits 1 shard!).',
        sde3ModelAnswer: 'Two complementary techniques: (1) **Local Quota Batching** — each gateway pod leases 100 tokens at a time from Redis via Lua, cutting Redis QPS by 100x (500k -> 5k ops/sec), and (2) **Key Splitting** (`rl:tenant_mega:0..9` each holding 1/10th quota) routed by request-hash across 10 Redis shards.',
        mutationTwist: 'How do you return accurate `X-RateLimit-Remaining` and `Retry-After` HTTP headers when using local quota batching?',
      },
    ],
  },
  'hld-dynamo-kv': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Conflict Resolution (Vector Clocks vs LWW), Read Repair & Merkle Trees',
        instructorNarrative: [
          'In leaderless Dynamo/Cassandra, two concurrent writes during a network partition create divergent replicas. Cassandra defaults to **Last-Write-Wins (LWW)** via timestamps (simple, but silently drops concurrent updates under clock skew!). Amazon Dynamo\'s original paper used **Vector Clocks / Dotted Version Vectors** to preserve *both* sibling versions and let the client merge (e.g., union two shopping carts!).',
          'To heal silent divergence without transferring terabytes across racks, background **Anti-Entropy** compares **Merkle Trees** (hash trees of key ranges) between replicas — pinpointing exact differing keys in O(log N) network messages!',
        ],
        bulletPoints: [
          'Gossip protocol propagates membership & failure detection (Phi Accrual Failure Detector) with zero central coordinator SPOF.',
          'Merkle Trees make cross-replica anti-entropy sync logarithmic in data size.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Replication & Consistency', l4: 'Primary-replica async replication only', l5: 'Tunable Quorum (`N=3, W=2, R=2`) + Sloppy Quorum & Hinted Handoff for high availability', l6: 'Explains why `W+R>N` is NOT linearizable under sloppy quorum; contrasts Vector Clocks vs LWW' },
      { dimension: 'Failure & Healing', l4: 'Manual admin rebuild when a node goes down', l5: 'Gossip + Read Repair on stale reads + Hinted Handoff replay on node recovery', l6: 'Phi Accrual Failure Detector + Merkle Tree anti-entropy + virtual-node streaming rebalance' },
    ],
    extraLabFiles: [
      {
        filename: 'dynamo_quorum_config.cql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- Cassandra / Dynamo-style Keyspace with 3x Multi-AZ Replication
CREATE KEYSPACE commerce WITH replication = {
  'class': 'NetworkTopologyStrategy',
  'ap_south_1': 3  -- 1 replica in each of 3 AZs
};

CREATE TABLE commerce.cart_items (
  user_id    UUID,
  item_id    TEXT,
  qty        INT,
  updated_at TIMESTAMP,
  PRIMARY KEY ((user_id), item_id) -- user_id = Partition Key (consistent hash ring), item_id = Clustering Key
) WITH compaction = { 'class': 'LeveledCompactionStrategy' };

-- Tunable Consistency per Query:
-- Strong-ish Checkout Write: CONSISTENCY LOCAL_QUORUM (W=2, R=2 -> W + R > N)
-- High-Availability Browse:  CONSISTENCY ONE (lowest latency, healed asynchronously by Read Repair)`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-29-2',
        question: 'How do **Merkle Trees** accelerate background Anti-Entropy synchronization between two 10 TB Dynamo replicas?',
        options: [
          'Replicas compare root hashes first; if identical, 0 data is sent. If different, they recurse only down mismatched branches, finding differing keys in O(log N) exchanges',
          'They compress 10 TB into 1 KB',
          'They replace the Consistent Hash Ring',
          'They eliminate the need for a Write-Ahead Log',
        ],
        correctIndex: 0,
        explanation: 'Merkle Trees minimize cross-AZ network bandwidth during background replica reconciliation.',
      },
      {
        id: 'q-29-3',
        question: 'What is the trade-off of enabling **Sloppy Quorum + Hinted Handoff** during a temporary node outage?',
        options: [
          'Maximizes write availability (writes succeed on a temporary fallback node), at the cost of temporarily violating strict `W + R > N` read-after-write consistency until hints replay',
          'Guarantees strict linearizability',
          'Deletes all keys on the failed node',
          'Doubles disk storage permanently',
        ],
        correctIndex: 0,
        explanation: 'Sloppy Quorum is a classic AP choice (Amazon shopping cart: never reject an "Add to Cart" write!).',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-29-2',
        interviewerQuestion: 'What happens if a dead Cassandra node comes back online 14 days later after `gc_grace_seconds` (10 days) has already purged tombstones on live replicas?',
        whatTripsSde2: 'Saying "it just syncs normally via Read Repair."',
        sde3ModelAnswer: '**Zombie Data Resurrection!** Because live nodes already compacted away the delete tombstones, the returning node still has the old pre-delete rows and Merkle anti-entropy replicates them BACK onto live nodes as "new" data! Never rejoin a node dead longer than `gc_grace_seconds` — wipe its disk and bootstrap it as a clean replacement node.',
        mutationTwist: 'Why does DynamoDB (AWS managed) use Raft/Paxos per partition instead of the original 2007 Dynamo leaderless paper?',
      },
    ],
  },
  'hld-payment-upi-ledger': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Reconciliation, Settlement & Preventing Double-Spend Under NPCI Timeouts',
        instructorNarrative: [
          'In Indian UPI (PhonePe / Razorpay / GPay), the #1 production nightmare is **Timeout Ambiguity**: we send a debit request to NPCI/Bank, and the TCP socket times out after 30s. Did the user\'s bank debit Rs 5,000 or not?',
          'Never mark a timed-out payment as `FAILED` immediately! Keep it in `PENDING_RECON` state (holding the ledger reservation), trigger **T+30s / T+2m NPCI Transaction Status Check (`ReqChkTxn`)**, and run an automated **T+1 Bank Settlement File (CSV/ISO-8583) Reconciliation Job** that compares every ledger entry against the bank\'s settlement statement and auto-raises discrepancy tickets.',
        ],
        bulletPoints: [
          'Double-entry ledger is **append-only & immutable** (`SUM(debits) == SUM(credits)` per `tx_id`); refunds are NEW reversing journal entries, never `UPDATE`/`DELETE`!',
          'Use **Ledger Account Sharding** (sub-accounts `MERCHANT_123_SHARD_0..15`) to prevent hot-row lock contention on a mega-merchant like Zomato or Jio during IPL!',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-hld-1',
        title: 'UPI Payment Write & Timeout Reconciliation Sequence',
        caption: 'Idempotency gate -> Immutable Ledger Reservation -> External NPCI call -> Async Status Reconciliation on timeout.',
        mermaid: `sequenceDiagram
  participant Client
  participant PayAPI as Payment API
  participant Ledger as Double-Entry DB
  participant NPCI as NPCI / Bank Switch
  participant Recon as Async Recon Worker

  Client->>PayAPI: POST /pay (Idempotency-Key: K1, Rs 500)
  PayAPI->>Ledger: BEGIN TX: INSERT idem(K1) + PENDING debit/credit + Outbox
  Ledger-->>PayAPI: COMMIT OK
  PayAPI->>NPCI: ReqPay(txId, Rs 500)
  alt Immediate Success
    NPCI-->>PayAPI: RespPay(SUCCESS)
    PayAPI->>Ledger: POSTING: PENDING -> SETTLED
    PayAPI-->>Client: 200 OK (CAPTURED)
  else 30s Timeout (Ambiguous!)
    NPCI--xPayAPI: SocketTimeoutException
    PayAPI-->>Client: 202 ACCEPTED (PENDING)
    Recon->>NPCI: ReqChkTxn(txId)
    NPCI-->>Recon: SUCCESS or FAILED
    Recon->>Ledger: Finalize SETTLED or Reversing Entry
  end`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Ledger Modeling', l4: 'Mutable `balance` column updated with `UPDATE users SET bal = bal - 500`', l5: 'Append-only Double-Entry Journal (`journal_entries` + `postings` where `SUM == 0`)', l6: 'Double-Entry Ledger + Mega-Merchant Sub-Account Sharding (`0..15`) to eliminate hot-row locks' },
      { dimension: 'External Failure & Recon', l4: 'Marks timeout as `FAILED` and tells user to retry (double-debit!)', l5: 'Marks timeout as `PENDING_RECON`, polls `ReqChkTxn`, and runs T+1 settlement reconciliation', l6: 'Automated 3-way reconciliation (Internal Ledger vs PSP vs Bank Settlement) + RBI data localization' },
    ],
    extraQuiz: [
      {
        id: 'q-30-2',
        question: 'During an IPL match, 50,000 users pay Zomato per minute, all crediting Zomato\'s single merchant ledger row in PostgreSQL. Transactions time out on row-lock contention. How do you fix this?',
        options: [
          'Shard mega-merchant ledger accounts into `K=16` sub-accounts (`zomato_0..15`), randomly credit one sub-account per payment, and sum all 16 during settlement/payout',
          'Remove ACID transactions from the ledger',
          'Cache Zomato\'s balance in Redis only',
          'Switch `amount` from `BIGINT` to `FLOAT`',
        ],
        correctIndex: 0,
        explanation: 'Sub-account sharding (used by Stripe/Uber/Razorpay) turns 1 hot lock into 16 parallel locks while preserving exact double-entry conservation of money.',
      },
      {
        id: 'q-30-3',
        question: 'Why must a Double-Entry Financial Ledger NEVER execute `UPDATE` or `DELETE` on posted `ledger_entries`?',
        options: [
          'Regulatory auditability and tamper-proof reconciliation require an immutable append-only trail; refunds/corrections MUST be new reversing journal entries',
          'Because PostgreSQL does not support `UPDATE` on `BIGINT`',
          'Because `DELETE` does not work with `UUID` keys',
          'To make `SELECT *` faster',
        ],
        correctIndex: 0,
        explanation: 'Immutability ensures you can reconstruct any account balance at any historical timestamp and pass RBI/SOX financial audits.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-30-2',
        interviewerQuestion: 'How do you prevent a user with Rs 500 balance from double-spending by firing two simultaneous Rs 400 UPI requests from two phones?',
        whatTripsSde2: 'Checking `if (balance >= 400)` in Java before updating the DB.',
        sde3ModelAnswer: 'Enforce the invariant **inside the authoritative DB transaction**: lock the sender\'s account row via `SELECT balance FROM accounts WHERE id = $1 FOR UPDATE` (or atomic conditional `UPDATE accounts SET balance = balance - 400 WHERE id = $1 AND balance >= 400`), returning 0 rows affected if insufficient funds, and commit the debit + double-entry postings atomically.',
        mutationTwist: 'How do you prevent deadlocks when Alice transfers to Bob at the exact same millisecond Bob transfers to Alice?',
      },
    ],
  },
  'hld-ticketmaster': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Virtual Waiting Room, Seat-Map Read Scaling & Coldplay Flash-Sale Survival',
        instructorNarrative: [
          'When Coldplay Mumbai tickets open, 5 million fans hit `GET /shows/coldplay/seats` simultaneously! Even Redis melts if 5M browsers poll full seat maps every second.',
          'Three-layer defense: (1) **Edge Virtual Waiting Room** (Cloudflare Workers / Token Queue) admits only `10,000` users/min into the booking funnel with a signed JWT admission token; (2) **CDN-cached Seat Map Snapshots** (2-second TTL, 100% cache hit at edge) for browsing; and (3) **Authoritative Seat Hold** in Postgres (`UPDATE show_seats SET status=\'HELD\', expires_at=... WHERE seat_id IN (...) AND (status=\'AVAILABLE\' OR expires_at < NOW())` ordered by `seat_id` to prevent deadlocks!).',
        ],
        bulletPoints: [
          'Virtual Waiting Room protects the booking database by capping active checkout concurrency at the edge.',
          'Browsing tolerates 2-second eventual consistency (CDN/Redis); seat reservation requires strict ACID linearization.',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-hld-2',
        title: 'Flash-Sale Virtual Queue & Atomic Seat-Hold Sequence',
        caption: 'Edge Waiting Room throttles 5M fans -> CDN serves seat map -> Authoritative conditional hold + 10-min TTL.',
        mermaid: `sequenceDiagram
  participant Fan
  participant Edge as Edge Waiting Room
  participant CDN as Seat Map CDN (2s TTL)
  participant Booking as Booking Service
  participant DB as Sharded Postgres (by show_id)

  Fan->>Edge: Enter Coldplay Queue
  Edge-->>Fan: Signed Admission JWT (rate-limited)
  Fan->>CDN: GET /shows/coldplay/seats
  CDN-->>Fan: Cached Seat Availability Snapshot
  Fan->>Booking: POST /holds [A2, A3] + Admission JWT
  Booking->>DB: BEGIN: SELECT ... ORDER BY seat_id FOR UPDATE
  DB-->>Booking: Verify AVAILABLE or expired -> SET HELD (TTL 10m)
  Booking-->>Fan: 201 Hold Created -> Redirect to Payment`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Flash-Sale Protection', l4: 'Lets all 5M users hit the booking DB directly', l5: 'Edge Virtual Waiting Room (FIFO token queue) + CDN-cached seat map (2s TTL)', l6: 'Bot defense (Turnstile/device attestation) + signed admission JWTs + per-show DB sharding' },
      { dimension: 'Seat Hold Atomicity', l4: 'Uses Redis `SET` only without DB authoritative check', l5: 'Postgres `SELECT ... ORDER BY seat_id FOR UPDATE` + lazy expiry `expires_at < NOW()`', l6: 'Redis Lua fast-reject filter + Postgres authoritative hold + late-webhook auto-refund Saga' },
    ],
    extraLabFiles: [
      {
        filename: 'seat_hold_transaction.sql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- Shard Key: show_id (all seats of one stadium show live on the same shard -> single-shard ACID!)
CREATE TABLE show_seats (
  show_id      BIGINT NOT NULL,
  seat_id      VARCHAR(16) NOT NULL,
  status       VARCHAR(16) NOT NULL CHECK (status IN ('AVAILABLE', 'HELD', 'BOOKED')),
  hold_id      UUID,
  held_by_user BIGINT,
  hold_expires TIMESTAMPTZ,
  PRIMARY KEY (show_id, seat_id)
);

-- Deadlock-Free Atomic Multi-Seat Hold (ALWAYS ORDER BY seat_id!):
BEGIN;
SELECT seat_id, status, hold_expires
FROM show_seats
WHERE show_id = $1 AND seat_id = ANY($2::text[])
ORDER BY seat_id ASC
FOR UPDATE;
-- App verifies COUNT == requested AND every row is AVAILABLE or (HELD AND hold_expires < NOW()), then:
UPDATE show_seats
SET status = 'HELD', hold_id = $3, held_by_user = $4, hold_expires = NOW() + INTERVAL '10 minutes'
WHERE show_id = $1 AND seat_id = ANY($2::text[]);
COMMIT;`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-31-2',
        question: 'Why should `show_seats` be sharded by `show_id` rather than `seat_id`?',
        options: [
          'Keeping all seats of one show on the same shard allows multi-seat holds (`[A2, A3, A4]`) to execute as a fast single-shard ACID transaction without 2PC',
          'Because `seat_id` cannot be indexed',
          'Because every show only has 1 seat',
          'To distribute 1 user\'s seats across 50 databases',
        ],
        correctIndex: 0,
        explanation: 'Co-locating a show\'s 50,000 seats on one shard (~5 MB!) eliminates distributed transactions while still letting you scale horizontally across thousands of concurrent shows.',
      },
      {
        id: 'q-31-3',
        question: 'During a Coldplay flash sale, why do we serve the interactive stadium seat map from a 2-second CDN/Redis snapshot instead of querying Postgres directly?',
        options: [
          'Read traffic is 1000x write traffic; tolerating 2s staleness during browsing offloads 99.9% of QPS while Postgres still enforces strict zero-double-booking at hold time',
          'Because Postgres cannot return JSON',
          'Because seat maps never change',
          'Because CDNs support ACID transactions',
        ],
        correctIndex: 0,
        explanation: 'Separating eventually-consistent browse reads from strongly-consistent transactional holds is a core SDE-3 HLD pattern.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-31-2',
        interviewerQuestion: 'Scalpers spin up 10,000 headless browsers to hold every seat for 10 minutes, let them expire, and immediately re-hold them so real fans never get tickets. How do you stop hold-hoarding?',
        whatTripsSde2: 'Only saying "reduce hold TTL to 1 minute" (hurts real users completing UPI/3DS!).',
        sde3ModelAnswer: 'Combine: (1) **Max 1 active hold (<=4 seats) per verified `user_id` + phone number** enforced in the DB, (2) **Cooldown penalty** (e.g., 5-min hold block after 2 abandoned holds), and (3) **Edge Bot Attestation** (invisible CAPTCHA / TLS fingerprint) before issuing the Waiting Room JWT.',
        mutationTwist: 'How do you handle a "Best Available" auto-assign mode where fans just pick "2 tickets in Gold Tier" instead of clicking individual seats?',
      },
    ],
  },
  'hld-uber-geo': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Location Ingestion at 1M Pings/Sec & H3 Ring Expansion Dispatch',
        instructorNarrative: [
          'At 1M active drivers pinging GPS every 4 seconds (`250k writes/sec`), writing every ping to PostgreSQL destroys disk IOPS! Instead, keep **ephemeral live driver locations** in an in-memory **H3 Hexagonal Index** (Redis Cluster / dedicated sharded Go/Java Location Service partitioned by `city_id + h3_res5`), and flush batched breadcrumbs asynchronously to Kafka -> ClickHouse/S3 for trip history & billing.',
          'Why **Uber H3 Hexagons** over GeoHash squares? A square has 4 edge neighbors (distance `d`) and 4 diagonal neighbors (distance `1.414 * d`), causing uneven radius queries; a hexagon has **6 equidistant neighbors** (`kRing(cell, 1)`), giving uniform spatial smoothing for surge pricing and ETA matching!',
        ],
        bulletPoints: [
          'Separate hot ephemeral GPS state (in-memory H3/Redis, 15s TTL) from durable trip state (sharded ACID Postgres).',
          'H3 hexagons eliminate GeoHash boundary-jump artifacts and diagonal distance distortion.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Spatial Index', l4: 'SQL `WHERE lat BETWEEN ...` full table scan', l5: 'GeoHash / QuadTree / Redis `GEOADD`', l6: 'Uber H3 Hexagonal Grid (`kRing` expansion) + road-network ETA reranking (OSRM/Valhalla)' },
      { dimension: 'Dispatch & Matching', l4: 'Broadcasts ride to all 50 drivers simultaneously', l5: 'Sequential / top-3 ranked offer with 15s lease TTL + atomic DB/Redis accept guard', l6: 'Batched matching window (2–5s) solving bipartite min-ETA assignment (Hungarian algorithm) + surge cells' },
    ],
    extraLabFiles: [
      {
        filename: 'geo_dispatch_lua.lua',
        language: 'lua',
        description: 'Production Lua script for atomic Redis execution',
        code: `-- Atomic Redis Lua Script: Accept Ride Offer (prevents 2 drivers winning 1 ride OR 1 driver winning 2 rides!)
-- KEYS[1] = ride:{rideId}:state   KEYS[2] = driver:{driverId}:state
-- ARGV[1] = driverId              ARGV[2] = rideId
local rideStatus = redis.call('HGET', KEYS[1], 'status')
local drvStatus  = redis.call('HGET', KEYS[2], 'status')

if rideStatus ~= 'OFFERED' then
  return {0, 'RIDE_ALREADY_TAKEN'}
end
if drvStatus ~= 'AVAILABLE' then
  return {0, 'DRIVER_BUSY'}
end

redis.call('HSET', KEYS[1], 'status', 'ASSIGNED', 'driver_id', ARGV[1])
redis.call('HSET', KEYS[2], 'status', 'ON_TRIP',  'ride_id',   ARGV[2])
return {1, 'ASSIGNED'}`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-32-2',
        question: 'Why did Uber build **H3 (Hexagonal Hierarchical Spatial Index)** instead of using standard GeoHash squares for surge pricing and driver matching?',
        options: [
          'Every hexagon has 6 equidistant neighbors (no diagonal `sqrt(2)` distortion), giving smooth radius expansion (`kRing`) and uniform surge boundaries',
          'Because hexagons use 0 bytes of RAM',
          'Because GeoHash does not work in India',
          'Because H3 replaces GPS satellites',
        ],
        correctIndex: 0,
        explanation: 'Hexagons minimize quantization error and have only one neighbor distance, making spatial smoothing and `kRing` search dramatically cleaner.',
      },
      {
        id: 'q-32-3',
        question: 'At 250,000 GPS pings/sec from active drivers, why should live driver coordinates be stored in memory (Redis/H3 service) with a 15s TTL rather than PostgreSQL?',
        options: [
          'Live GPS coordinates are ephemeral (stale after 10 seconds); writing 250k updates/sec to Postgres causes massive B+Tree WAL & MVCC vacuum bloat',
          'Because PostgreSQL cannot store `DOUBLE PRECISION` numbers',
          'Because Redis is ACID-compliant across continents',
          'Because drivers never move more than 1 meter',
        ],
        correctIndex: 0,
        explanation: 'Match storage durability to data semantics: ephemeral live location belongs in RAM; durable trip/billing state belongs in ACID SQL + Kafka->ClickHouse archive.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-32-2',
        interviewerQuestion: 'In Swiggy Instamart (10-minute delivery), a rider\'s GPS drops inside an apartment basement for 45 seconds. How do you avoid falsely marking them offline or mis-dispatching?',
        whatTripsSde2: 'Setting a 5-second TTL so the driver disappears immediately.',
        sde3ModelAnswer: 'Use a two-tier freshness model: **15s soft-stale** (stop sending *new* dispatch offers if no ping for 15s) vs **90s hard-offline** (keep active trip state alive + client queues offline GPS breadcrumbs locally and flushes on reconnect, snapping coordinates to the road graph via Hidden Markov Model map-matching).',
        mutationTwist: 'How do you extend this dispatch system for **Uber Pool / Swiggy Batched Orders** (2 pickups, 2 drop-offs on one route)?',
      },
    ],
  },

  // TRACK 4B: CORE HLD DEEP DIVES (Lessons 33-38)
  'hld-whatsapp-chat': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Group Chat Fan-Out, End-to-End Encryption (Signal) & Presence Storms',
        instructorNarrative: [
          'For 1:1 chats, the Gateway looks up `recipient_user_id -> gateway_node` in Redis Session Store and pushes over the persistent WebSocket (falling back to APNs/FCM push notification + Cassandra offline inbox if offline). For a **1,000-member WhatsApp Group**, avoid synchronous fan-out in the sender\'s request — publish 1 message to Kafka partitioned by `group_id`, and let Fan-out Workers batch-lookup member gateway nodes and push asynchronously.',
          'Presence ("Online / Last Seen") causes **N^2 fan-out storms** if every login broadcasts to 500 friends! Instead, use **Lazy Pull + Active Viewport Subscriptions**: only push live online/typing heartbeats for the 10–15 chats currently visible on screen or recently opened.',
        ],
        bulletPoints: [
          'Ensure strict per-chat message ordering using a server-assigned monotonic `seq_id` (Snowflake/per-chat counter), NEVER client timestamps!',
          'Use **Lazy Presence Subscriptions** instead of eager friend-list broadcast to prevent login storms.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Message Storage & Ordering', l4: 'MySQL table ordered by client `created_at` (clock skew scrambles chat!)', l5: 'Cassandra/ScyllaDB partitioned by `chat_id`, clustered by `message_id` (Snowflake DESC)', l6: 'Time-bucketed partition key `(chat_id, yyyy_mm)` to bound partition size + client-side `client_msg_id` dedup' },
      { dimension: 'Presence & Delivery Receipts', l4: 'Broadcasts online status to all 500 contacts every 5 seconds', l5: 'Heartbeat to Redis with 30s TTL + Lazy pull for visible contacts only', l6: '3-tick state machine (Sent -> Delivered -> Read) + E2EE Signal Sender Keys for group chats' },
    ],
    extraLabFiles: [
      {
        filename: 'whatsapp_messages.cql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- Time-Bucketed Partition Key prevents unbounded 10-year group chats from creating 10GB hot partitions!
CREATE TABLE chat.messages_by_bucket (
  chat_id        UUID,
  month_bucket   INT,      -- e.g. 202612
  message_id     BIGINT,   -- Snowflake ID (time-ordered monotonic!)
  sender_id      BIGINT,
  client_msg_id  UUID,     -- Idempotency key for flaky 4G mobile retries
  ciphertext     BLOB,     -- End-to-End Encrypted payload (Signal Protocol)
  PRIMARY KEY ((chat_id, month_bucket), message_id)
) WITH CLUSTERING ORDER BY (message_id DESC);`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-33-2',
        question: 'Why does a 10-year-old Discord channel or WhatsApp group partition Cassandra by `(chat_id, month_bucket)` instead of `(chat_id)` alone?',
        options: [
          'Unbounded partitions grow to gigabytes, causing JVM GC pauses and slow compactions; monthly bucketing caps every partition size while keeping recent reads on 1 partition',
          'Because Cassandra only allows 100 rows per table',
          'Because `UUID` cannot be a partition key',
          'To encrypt messages automatically',
        ],
        correctIndex: 0,
        explanation: 'Time-bucketing partition keys is the canonical Cassandra/ScyllaDB modeling pattern for unbounded append-only streams.',
      },
      {
        id: 'q-33-3',
        question: 'How do you prevent duplicate chat messages when a user on an Indian train loses 4G right after sending a message and the mobile app retries 3 times?',
        options: [
          'Attach a client-generated `client_msg_id` (UUID) per composed message and deduplicate on `(chat_id, client_msg_id)` before persisting/fanning out',
          'Disable retries in the mobile app',
          'Deduplicate by message text string (breaks sending "ok" twice!)',
          'Use UDP instead of TCP',
        ],
        correctIndex: 0,
        explanation: 'Client-generated idempotency UUIDs distinguish genuine duplicate sends ("ok", "ok") from network retries of the same send.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-33-2',
        interviewerQuestion: 'One WebSocket Gateway node holding 200,000 open connections suddenly crashes. All 200k clients reconnect in the exact same second, DDoSing your Auth and Session Redis! How do you prevent this?',
        whatTripsSde2: 'Saying "the load balancer routes them to other nodes."',
        sde3ModelAnswer: 'Enforce **Client-Side Exponential Backoff with Full Jitter** (spreads 200k reconnects smoothly over 15–30s), validate **stateless short-lived JWTs** at the Gateway edge without hitting the Auth DB, and use **Redis Pipeline batching** for session registration.',
        mutationTwist: 'How do you support multi-device sync (Phone + WhatsApp Web + iPad) when End-to-End Encryption is enabled?',
      },
    ],
  },
  'hld-news-feed': {
    extraSteps: [
      {
        stepNumber: 2,
        title: 'Hybrid Fan-Out Architecture (Push for Normal Users, Pull for Celebrities)',
        instructorNarrative: [
          'A naive **Fan-out on Write (Push)** pushes every new post into the Redis timeline (`ZADD feed:<follower_id>`) of every follower. That works brilliantly for normal users (500 followers -> 500 fast Redis writes, O(1) feed reads in <10ms!), but collapses catastrophically when **Virat Kohli (270M followers)** posts — triggering 270 million Redis writes and hours of celebrity lag!',
          'Conversely, pure **Fan-out on Read (Pull)** queries all 1,000 followees\' post tables and k-way merges at read time — burning massive DB/cache CPU on every scroll. The 1 Cr+ SDE-3 answer is **Hybrid Fan-Out**: push posts for normal users (`followers < 10k`) into followers\' precomputed Redis timelines, and **pull-merge** posts from the handful of followed celebrities (`followers >= 10k`) at read time!',
        ],
        bulletPoints: [
          'Classify authors dynamically by follower threshold (`< 10k` Push vs `>= 10k` Pull-merge on read).',
          'Store only `(post_id, timestamp/score)` in Redis timelines (~16 bytes/entry -> 500 posts = 8 KB/user!), hydrating full post text/media from a separate `PostCache`.',
        ],
      },
      {
        stepNumber: 3,
        title: 'Cursor Pagination, Ranking Integration & Handling Unfollows/Deletes',
        instructorNarrative: [
          'Never use `OFFSET 20 LIMIT 20` for infinite scroll — when new posts arrive, offset pagination shows **duplicate posts**! Use **Cursor-Based Pagination** (`before_post_id` / `before_score` via Redis `ZREVRANGEBYSCORE`).',
          'For modern algorithmic feeds (Instagram / X "For You"), the Hybrid Fan-Out cache acts as **Stage 1 Candidate Generation** (top 500 recent in-network posts + 200 out-of-network vector-retrieved posts), which are then scored by a lightweight **Stage 2 Ranking Model** (predicted engagement probability) before returning the top 20.',
        ],
        bulletPoints: [
          'Cursor-based pagination prevents duplicate/skipped posts during infinite scroll.',
          'Deletes/mutes are filtered lazily during post hydration (O(1) tombstoning in `PostCache`) instead of scanning millions of follower feeds!',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-hld-3',
        title: 'Hybrid Fan-Out Write & Read-Merge Sequence',
        caption: 'Normal author posts fan out via Kafka to follower Redis ZSETs; Celebrity posts stay in Author Cache and merge on read.',
        mermaid: `sequenceDiagram
  participant Author
  participant PostSvc as Post Service
  participant Kafka
  participant Fanout as Fan-Out Workers
  participant FeedRedis as Follower Feed ZSETs
  participant CelebCache as Celebrity Posts Cache
  participant Reader

  Author->>PostSvc: Create Post
  PostSvc->>PostSvc: Save Post to DB + PostCache
  alt Normal User (<10k followers)
    PostSvc->>Kafka: Publish PostCreated
    Kafka->>Fanout: Consume & lookup followers
    Fanout->>FeedRedis: ZADD feed:{followerId} ts postId
  else Celebrity (>=10k followers)
    PostSvc->>CelebCache: ZADD celeb:{authorId} ts postId
  end
  Reader->>FeedRedis: ZREVRANGE feed:{readerId} 0 100
  Reader->>CelebCache: Fetch followed celebrities' recent posts
  Reader->>Reader: K-Way Merge + ML Rank + Hydrate PostCache`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Fan-Out Strategy', l4: 'Pure Pull (SQL `JOIN` on `follows` + `posts`) or pure Push (melts on celebrities)', l5: 'Hybrid Fan-Out (Push `< 10k` followers, Pull-merge `>= 10k` celebrities)', l6: 'Active-user Push only (skip dormant users inactive >30d -> rebuild lazily on login!) + ML candidate merge' },
      { dimension: 'Timeline Storage & Pagination', l4: 'Stores full JSON post blobs in every follower feed + `OFFSET` pagination', l5: 'Stores `(post_id, ts)` tuples in Redis ZSETs + Cursor pagination + `PostCache` hydration', l6: 'Lazy delete/mute filtering at hydration + tiered cold-scroll fallback to Cassandra/RocksDB' },
      { dimension: 'Hot-Key & Ranking', l4: 'Chronological only; single Redis key melts on viral celebrity post', l5: 'L1 local cache for celebrity `PostCache` + Stage 2 ranking service', l6: 'Feature-store real-time engagement signals + diversity/freshness re-ranking + seen-post Bloom Filter' },
    ],
    extraLabFiles: [
      {
        filename: 'hybrid_feed_redis.sh',
        language: 'bash',
        description: 'Runnable Redis/CLI lab commands',
        code: `# 1. Fan-out on Write (Normal Author < 10k followers): store ONLY 16-byte (ts, postId) tuple!
ZADD feed:user_42 1735001200 "post_99881"
ZREMRANGEBYRANK feed:user_42 0 -501  # Cap timeline RAM to latest 500 posts per active user

# 2. Cursor-Based Infinite Scroll (zero duplicates when new posts arrive!)
ZREVRANGEBYSCORE feed:user_42 "(1735001200" -inf LIMIT 0 20

# 3. Celebrity Post Cache (Pulled & K-way merged at read time for Virat Kohli / PM Modi)
ZADD celeb_posts:author_virat 1735001250 "post_99999"`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-34-2',
        question: 'Why does a production News Feed store ONLY `(post_id, timestamp)` in each follower\'s Redis ZSET rather than the full post JSON + image URLs?',
        options: [
          'Storing 16-byte IDs cuts RAM by 100x AND ensures edits/deletes/like-counts update in one place (`PostCache`) without rewriting millions of follower timelines',
          'Because Redis ZSETs cannot store strings longer than 20 bytes',
          'Because JSON cannot be serialized in Java',
          'To force extra database joins on every read',
        ],
        correctIndex: 0,
        explanation: 'ID-only timelines keep RAM tiny (~8 KB/active user) and make post edits, likes, and deletes O(1) at hydration time.',
      },
      {
        id: 'q-34-3',
        question: 'How do you save 70% of Fan-Out Worker CPU and Redis RAM on a social network with 500M total users where only 100M are monthly active?',
        options: [
          'Skip fan-out writes for dormant users (inactive > 30 days) and lazily reconstruct their timeline on-demand if they ever log back in',
          'Delete dormant users\' accounts',
          'Switch all users to pure SQL JOIN',
          'Disable Redis persistence',
        ],
        correctIndex: 0,
        explanation: 'Skipping dormant followers eliminates massive wasted fan-out writes and Redis memory bloat with zero impact on active users.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-34-2',
        interviewerQuestion: 'A user who had 9,999 followers yesterday goes viral overnight and hits 500,000 followers today. How does your Hybrid Fan-Out system transition them cleanly?',
        whatTripsSde2: 'Hardcoding a static list of celebrity IDs in a config file.',
        sde3ModelAnswer: 'Compute `is_celebrity` dynamically from the `FollowGraph` counter (with **hysteresis** — promote at `>= 10k`, demote only below `8k` to prevent flapping!). Once promoted, new posts write ONLY to `celeb_posts:{authorId}` while older posts naturally age out of follower ZSETs; deduplicate by `post_id` during the read-time K-way merge.',
        mutationTwist: 'How do you ensure a user never sees the exact same post twice across sessions in an algorithmic "For You" feed?',
      },
    ],
  },
  'hld-ecommerce-search': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Quick-Commerce Inventory Sagas & Scatter-Gather Search Internals',
        instructorNarrative: [
          'In Swiggy Instamart / Blinkit / Flipkart, inventory is **hyper-local** (`(dark_store_id, sku_id)`). Reserving 2 liters of milk during checkout runs an atomic conditional update (`UPDATE inventory SET available = available - 2, reserved = reserved + 2 WHERE store_id = $1 AND sku_id = $2 AND available >= 2`) with a 10-minute reservation TTL. If payment fails or times out, the **Checkout Saga** compensates by restoring `available`!',
          'For Distributed Search (OpenSearch/Elasticsearch), shard the **Inverted Index** by `document_id` (not by term — term-sharding causes extreme hot shards on common words like "iphone"!). Queries use **Scatter-Gather**: the coordinator fans out to all shards, collects top-K `(doc_id, BM25_score)` pairs, merges globally, and fetches full product documents only for the final 20 results.',
        ],
        bulletPoints: [
          'Document-partitioned inverted indices balance load evenly across shards at the cost of Scatter-Gather fan-out.',
          'Keep Search Index updated in Near-Real-Time (NRT, ~1s) via Debezium CDC -> Kafka -> OpenSearch bulk indexer.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Inventory & Checkout', l4: 'Checks `qty > 0` in Redis cache and decrements after payment', l5: 'Atomic DB conditional reservation (`available >= qty`) + 10-min TTL + Saga compensation on payment failure', l6: 'Per-dark-store sharding + flash-sale Redis Lua pre-filter + Transactional Outbox to Fulfillment & Search' },
      { dimension: 'Distributed Search', l4: 'Postgres `LIKE \'%milk%\'` full table scan', l5: 'Document-sharded Inverted Index (BM25) + Scatter-Gather + CDC NRT indexing', l6: 'Hybrid BM25 + Semantic Vector Search + Dark-Store Availability Bitset Filter + Tail-latency Hedging' },
    ],
    extraLabFiles: [
      {
        filename: 'inventory_reservation.sql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- Hyper-local Quick-Commerce Inventory (Sharded by dark_store_id)
CREATE TABLE store_inventory (
  dark_store_id INT NOT NULL,
  sku_id        BIGINT NOT NULL,
  available_qty INT NOT NULL CHECK (available_qty >= 0),
  reserved_qty  INT NOT NULL DEFAULT 0,
  PRIMARY KEY (dark_store_id, sku_id)
);

-- Atomic Zero-Oversell Reservation (runs inside Checkout Saga Step 1):
UPDATE store_inventory
SET available_qty = available_qty - $3,
    reserved_qty  = reserved_qty  + $3
WHERE dark_store_id = $1 AND sku_id = $2 AND available_qty >= $3
RETURNING available_qty; -- 0 rows returned => Out of Stock (409 Conflict)!`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-35-2',
        question: 'Why do Elasticsearch/OpenSearch shard their Inverted Index by **Document ID** rather than by **Term (Keyword)**?',
        options: [
          'Term-sharding creates extreme hot shards on popular words ("iphone", "milk") and requires expensive cross-shard intersections for multi-word queries; Document-sharding distributes load uniformly',
          'Because Document IDs are always strings',
          'Because Term-sharding cannot store numbers',
          'Because Scatter-Gather only works with 1 shard',
        ],
        correctIndex: 0,
        explanation: 'Document-partitioned indices evaluate multi-word boolean queries (`"amul" AND "milk"`) locally on each shard and only merge tiny top-K ID lists.',
      },
      {
        id: 'q-35-3',
        question: 'In Blinkit/Instamart, a user searches "Amul Milk" in Indiranagar (dark store #42). How do you avoid showing SKUs that just went out of stock at store #42?',
        options: [
          'Store real-time per-store SKU availability in a fast Redis/in-memory bitset or OpenSearch parent-child/nested store availability filter updated via CDC within 1 second',
          'Rebuild the entire OpenSearch cluster every minute',
          'Query PostgreSQL for every product in the catalog on every search keystroke',
          'Only show products that are in stock in all 500 Indian dark stores',
        ],
        correctIndex: 0,
        explanation: 'Decoupling relatively static product metadata from fast-changing per-store stock availability avoids expensive full-document re-indexing on every order.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-35-2',
        interviewerQuestion: 'During Flipkart Big Billion Day, 100,000 users click "Buy Now" on a flash-sale iPhone with only 500 units in stock. Your Postgres row lock for `sku_iphone` melts. How do you protect Postgres?',
        whatTripsSde2: 'Saying "add read replicas" (reads don\'t help write row-lock contention!).',
        sde3ModelAnswer: 'Split the 500 units across **10 inventory buckets** (`sku_iphone#0..9`, 50 units each) OR put a **Redis Lua Atomic Counter** (`DECRBY` >= 0) as an admission gate in front of Postgres so 99,500 losing requests are rejected in 0.5ms in RAM and only the 500 winners ever hit Postgres!',
        mutationTwist: 'How do you handle a Redis crash mid-flash-sale without overselling the 500 iPhones?',
      },
    ],
  },
  'hld-scheduler-webhooks': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Multi-Tenant Webhook Isolation, HMAC Signing & Noisy-Neighbor Protection',
        instructorNarrative: [
          'In Razorpay / Stripe Webhooks, if Merchant A\'s endpoint starts timing out after 30 seconds, naive shared Kafka consumer threads get completely blocked — delaying webhooks for **every healthy merchant** (Head-of-Line Noisy Neighbor!).',
          'Production SDE-3 architecture: (1) Sign every payload with `X-Webhook-Signature: HMAC-SHA256(merchant_secret, timestamp + "." + body)` to prevent tampering & replay attacks; (2) enforce a **per-merchant Circuit Breaker + Bulkhead concurrency cap**; and (3) route slow/failing merchants into **tiered Delay Queues / Per-Tenant Retry Queues** (1m, 5m, 30m, 2h -> DLQ) so healthy merchants stay <200ms p99!',
        ],
        bulletPoints: [
          'Distributed Job Schedulers use **DB Leases + Monotonic Fencing Tokens** (`SELECT ... FOR UPDATE SKIP LOCKED`) so crashed workers\' jobs are reclaimed safely without zombie double-execution.',
          'Webhook platforms isolate slow merchants with per-tenant circuit breakers, strict connect/read timeouts, and exponential-backoff retry queues.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Job Claiming & Safety', l4: 'Cron polling `SELECT * WHERE run_at <= NOW()` (multiple workers pick same job!)', l5: 'Time-bucketed partitions + `SELECT ... FOR UPDATE SKIP LOCKED` + lease expiry', l6: 'Leases + monotonic Fencing Tokens + worker heartbeats + idempotent job execution' },
      { dimension: 'Webhook Isolation & Security', l4: 'Single shared worker pool calling merchant URLs synchronously', l5: 'HMAC-SHA256 + timestamp replay guard + exponential backoff retry topics + DLQ', l6: 'Per-tenant Circuit Breaker + Bulkhead + Shuffle-Sharded worker pools to stop noisy neighbors' },
    ],
    extraLabFiles: [
      {
        filename: 'scheduler_skip_locked.sql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- Time-Bucketed Distributed Job Queue (PostgreSQL / Sharded by shard_id)
CREATE TABLE scheduled_jobs (
  job_id         UUID PRIMARY KEY,
  run_at         TIMESTAMPTZ NOT NULL,
  status         VARCHAR(16) NOT NULL, -- PENDING, RUNNING, DONE, FAILED
  lease_owner    VARCHAR(64),
  lease_until    TIMESTAMPTZ,
  fencing_token  BIGINT NOT NULL DEFAULT 0,
  payload        JSONB NOT NULL
);
CREATE INDEX idx_jobs_due ON scheduled_jobs (run_at) WHERE status IN ('PENDING', 'RUNNING');

-- Zero-Contention Atomic Claim (handles BOTH new due jobs AND crashed-worker expired leases!):
UPDATE scheduled_jobs
SET status = 'RUNNING',
    lease_owner = $1,
    lease_until = NOW() + INTERVAL '60 seconds',
    fencing_token = fencing_token + 1
WHERE job_id IN (
  SELECT job_id FROM scheduled_jobs
  WHERE (status = 'PENDING' AND run_at <= NOW())
     OR (status = 'RUNNING' AND lease_until < NOW())
  ORDER BY run_at ASC
  LIMIT 50
  FOR UPDATE SKIP LOCKED
)
RETURNING job_id, fencing_token, payload;`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-36-2',
        question: 'Why does `SELECT ... FOR UPDATE SKIP LOCKED` dramatically outperform plain `SELECT ... FOR UPDATE` for a distributed job scheduler?',
        options: [
          'Concurrent workers immediately skip rows already locked by other workers instead of blocking in a lock queue, scaling throughput linearly across workers',
          'Because `SKIP LOCKED` disables ACID transactions',
          'Because it runs without any database index',
          'Because it guarantees jobs execute in alphabetical order',
        ],
        correctIndex: 0,
        explanation: '`SKIP LOCKED` eliminates lock-wait contention when dozens of scheduler workers poll due jobs simultaneously.',
      },
      {
        id: 'q-36-3',
        question: 'Why must a Webhook HMAC signature include the `timestamp` header (`HMAC(secret, ts + "." + body)`) and not just `HMAC(secret, body)`?',
        options: [
          'Including `timestamp` prevents **Replay Attacks** — the merchant rejects any webhook older than 5 minutes even if an attacker captured a valid signature',
          'Because SHA-256 requires a timestamp input',
          'To compress the JSON body',
          'To bypass TLS encryption',
        ],
        correctIndex: 0,
        explanation: 'Signing `timestamp + "." + payload` binds the payload to a narrow freshness window (Stripe/Razorpay standard).',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-36-2',
        interviewerQuestion: 'A malicious merchant registers `http://169.254.169.254/latest/meta-data/` (AWS IMDS) as their webhook callback URL. What happens?',
        whatTripsSde2: 'Not recognizing SSRF (Server-Side Request Forgery) at all.',
        sde3ModelAnswer: 'That is a critical **SSRF vulnerability**! Webhook delivery workers MUST run in an isolated egress-only VPC subnet with **DNS resolution + private/link-local IP blocking** (`10.0.0.0/8`, `169.254.169.254`, `127.0.0.0/8`, `::1`) checked *after* DNS resolution (to defeat DNS rebinding!) and disable unvalidated HTTP redirects.',
        mutationTwist: 'How do you scale the scheduler from 10k jobs/sec to 500k jobs/sec when PostgreSQL polling hits its ceiling?',
      },
    ],
  },
  'hld-metrics-adclick': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Watermarks, Late-Arriving Events & Exact Billing vs Probabilistic Analytics',
        instructorNarrative: [
          'In Ad-Click Aggregation (Google Ads / Flipkart Ads), mobile clicks arrive **out of order** (e.g., user clicked on a metro train and the phone reconnected 4 minutes later!). **Apache Flink** tracks **Event Time** using **Watermarks** (`max_event_ts - allowed_lateness`) so 1-minute tumbling windows close cleanly while late events within `allowed_lateness` emit updated aggregates (or route to a side-output reconciliation stream).',
          'Crucial SDE-3 distinction: use **Exact Deduplication + ClickHouse/RocksDB** for **Ad Billing** (where every Rs 10 click is real revenue — never use approximate sketches for billing!), and reserve **HyperLogLog (HLL)** (unique viewers in 12 KB RAM, <1% error) and **Count-Min Sketch (CMS)** (heavy-hitter top-K) for real-time dashboards!',
        ],
        bulletPoints: [
          'Always separate **Event Time** (when user clicked) from **Processing Time** (when server received it).',
          'Use Flink Chandy-Lamport checkpoints + Kafka transactional sinks for fault-tolerant stateful stream processing.',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'Stream Windowing', l4: 'Groups by server wall-clock `Processing Time`', l5: 'Flink `Event Time` + Watermarks + `allowedLateness` for delayed mobile clicks', l6: 'Dual Lambda/Kappa reconciliation: fast Flink stream for real-time pacing + hourly Spark/Iceberg exact audit for invoicing' },
      { dimension: 'Storage & Sketching', l4: 'Inserts 1M clicks/sec directly into MySQL', l5: 'Kafka -> Flink -> ClickHouse (columnar MergeTree) for OLAP dashboards', l6: 'Exact Click-ID dedup (RocksDB state) for billing vs HyperLogLog / Count-Min Sketch for sub-ms unique/top-K dashboards' },
    ],
    extraLabFiles: [
      {
        filename: 'clickhouse_ad_agg.sql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- ClickHouse Columnar OLAP Table for 1M+ Ad-Clicks/sec Real-Time Dashboards
CREATE TABLE ad_clicks_1m (
  campaign_id   UInt64,
  window_start  DateTime,
  click_count   AggregateFunction(sum, UInt64),
  unique_users  AggregateFunction(uniqHLL12, UInt64), -- HyperLogLog: 12KB RAM per bucket!
  spend_paise   AggregateFunction(sum, UInt64)
)
ENGINE = AggregatingMergeTree()
PARTITION BY toYYYYMM(window_start)
ORDER BY (campaign_id, window_start); -- Fast range scan for Advertiser Dashboard!`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-37-2',
        question: 'Why must you NEVER use HyperLogLog (HLL) or Count-Min Sketch (CMS) to compute advertiser invoices in an Ad-Click platform?',
        options: [
          'HLL and CMS are probabilistic sketches (~0.8%–2% error) — great for real-time dashboards, unacceptable for exact financial billing, which requires deterministic deduplicated counts',
          'Because HLL uses 100 GB of RAM per campaign',
          'Because ClickHouse does not support HLL',
          'Because sketches only work on strings',
        ],
        correctIndex: 0,
        explanation: 'Matching approximation tolerance to business impact (exact for billing, probabilistic for analytics) is a signature L5/L6 Staff signal.',
      },
      {
        id: 'q-37-3',
        question: 'In Apache Flink, what problem do **Watermarks** solve?',
        options: [
          'They declare a threshold in **Event Time** indicating no more older events are expected, letting Flink close tumbling/sliding windows despite network jitter and out-of-order mobile clicks',
          'They encrypt Kafka partitions',
          'They compress ClickHouse columns',
          'They replace RocksDB checkpoints',
        ],
        correctIndex: 0,
        explanation: 'Watermarks bound how long Flink waits for delayed events before emitting window results.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-37-2',
        interviewerQuestion: 'One viral IPL campaign gets 500,000 clicks/sec while 10,000 other campaigns get 5 clicks/sec. Your Flink `keyBy(campaign_id)` hits a massive hot-task bottleneck. How do you fix it?',
        whatTripsSde2: 'Saying "add more Flink TaskManagers" (same single `campaign_id` still hashes to 1 task!).',
        sde3ModelAnswer: 'Use **Two-Stage Salted Aggregation** (Local-Global Pre-Aggregation): Stage 1 keys by `(campaign_id, random_salt_0_to_31)` across 32 parallel Flink operators to compute partial 1-minute sums; Stage 2 keys by `campaign_id` and sums only the 32 partial results per minute — cutting hot-key load by 32x!',
        mutationTwist: 'How do you detect and filter out click-fraud bots (e.g., 500 clicks from one IP in 10 seconds) before billing?',
      },
    ],
  },
  'hld-zanzibar-collab': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Zanzibar Zookies (Defeating the New-Enemy Problem) & CRDT vs OT Trade-offs',
        instructorNarrative: [
          'In **Google Zanzibar** (Google Drive / Docs AuthZ), suppose Alice removes Bob from `doc:42` at timestamp `T1`, and then writes a secret salary table at `T2`. If Bob\'s permission check hits a stale AuthZ replica at `T0 < T1`, Bob reads the new secret — the **New-Enemy Problem**! Zanzibar defeats this with **Zookies** (opaque consistency tokens encoding `T2` passed on every `Check()` call so replicas MUST read at `>= T2`!).',
          'For **Collaborative Docs**, contrast **OT (Operational Transformation — Google Docs)** vs **CRDTs (Conflict-Free Replicated Data Types — Figma/Linear/Notion)**: OT requires a central server to serialize & transform concurrent ops (lower memory, simple rich-text invariants); CRDTs (RGA/Yjs) guarantee strong eventual consistency peer-to-peer & offline with zero central server, at the cost of tombstone metadata overhead.',
        ],
        bulletPoints: [
          'Zanzibar models all permissions as relation tuples `(object#relation@user)` and enforces causality via **Zookies**.',
          'OT = central sequencer + transform functions; CRDT = mathematically commutative/idempotent local merges (great for offline-first!).',
        ],
      },
    ],
    extraDepthRows: [
      { dimension: 'AuthZ Consistency', l4: 'Caches user permissions in Redis for 5 minutes (New-Enemy leak!)', l5: 'ReBAC tuple graph (`doc:42#viewer@group:eng#member`) + invalidation on ACL change', l6: 'Zanzibar **Zookies** (causality tokens) + Leopard precomputed group-membership index + request hedging' },
      { dimension: 'Collaborative Editing', l4: 'Last-Write-Wins on full document JSON (clobbers other user\'s typing!)', l5: 'Contrasts OT (central server transform) vs CRDT (Yjs/RGA commutative merge)', l6: 'Periodic CRDT snapshot compaction (tombstone GC), cursor presence over WebSockets, and undo/redo stacks' },
    ],
    extraLabFiles: [
      {
        filename: 'zanzibar_tuples.proto',
        language: 'protobuf',
        description: 'Production Protobuf contract schema',
        code: `syntax = "proto3";
package authz.zanzibar;

// Relation Tuple: e.g. (doc:42, "viewer", group:eng#member)
message RelationTuple {
  string object_namespace = 1; // "doc"
  string object_id        = 2; // "42"
  string relation         = 3; // "owner" | "editor" | "viewer"
  string subject          = 4; // "user:bob" or "group:eng#member"
}

message CheckRequest {
  RelationTuple tuple = 1;
  string zookie       = 2; // Opaque Spanner/HLC timestamp token preventing New-Enemy stale reads!
}

message CheckResponse {
  bool allowed = 1;
  string checked_at_zookie = 2;
}`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-38-2',
        question: 'What exact security bug do Google Zanzibar\'s **Zookies** prevent?',
        options: [
          'The **New-Enemy Problem** — ensuring a revoked user cannot read content written *after* their revocation due to hitting a lagging AuthZ replica',
          'SQL Injection in login forms',
          'DDoS attacks on DNS servers',
          'Memory leaks in WebSocket servers',
        ],
        correctIndex: 0,
        explanation: 'A Zookie encodes the document\'s latest mutation timestamp so Zanzibar serves permission checks from a snapshot at least as fresh as that write.',
      },
      {
        id: 'q-38-3',
        question: 'When would a Staff Engineer choose **CRDTs (e.g. Yjs / Automerge)** over **Operational Transformation (OT)** for a collaborative editor?',
        options: [
          'When offline-first editing, peer-to-peer sync, or decentralized multi-region merges without a single central sequencing server are required',
          'When zero metadata overhead is required for 100MB plain text files',
          'When only 1 user edits a document at a time',
          'When strong ACID SQL joins are needed',
        ],
        correctIndex: 0,
        explanation: 'CRDTs converge deterministically regardless of message delivery order or offline duration, eliminating OT\'s complex central transformation server.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-38-2',
        interviewerQuestion: 'In Zanzibar, a user belongs to 5 levels of nested groups (`user -> team -> dept -> org -> folder -> doc`), and 1M QPS of `Check()` calls hit the root folder. How do you keep p99 under 10ms?',
        whatTripsSde2: 'Saying "run a recursive SQL CTE on every request."',
        sde3ModelAnswer: 'Zanzibar uses **Leopard** (an in-memory precomputed reachability index that flattens nested group memberships into fast set intersections) + **Consistent-Hash-Routed Check Caches** (so repeated checks for `folder:root` hit the same hot cache node) + **Request Hedging**.',
        mutationTwist: 'How do you garbage-collect CRDT character tombstones safely when a user might be offline on a flight for 12 hours?',
      },
    ],
  },
};

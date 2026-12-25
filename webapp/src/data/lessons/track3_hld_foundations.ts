import type { Lesson } from '../../types/curriculum';

export const TRACK3_LESSONS: Lesson[] = [
  {
    id: 'hld-networking-io',
    number: 22,
    trackId: 'hld-foundations',
    title: 'Networking, OS I/O (epoll), HTTP/3 & Consistent Hashing',
    subtitle: 'How bytes move from client silicon to your Java service: TCP vs QUIC, L4 vs L7 Load Balancing, WebSockets/SSE, and Virtual Nodes.',
    difficulty: 'Foundation',
    estimatedMinutes: 30,
    companies: ['Google', 'Uber', 'Amazon', 'Cloudflare', 'Flipkart', 'Discord'],
    tags: ['TCP', 'HTTP/3', 'QUIC', 'epoll', 'L4/L7 LB', 'Consistent Hashing', 'WebSockets', 'SSE'],
    oneLineTakeaway: 'Knowing HTTP/3 QUIC head-of-line blocking elimination, epoll non-blocking sockets, and Consistent Hashing with Virtual Nodes unlocks almost every high-scale HLD deep dive.',
    learningObjectives: [
      'Compare HTTP/1.1 vs HTTP/2 (TCP HoL blocking) vs HTTP/3 (QUIC over UDP, 0-RTT)',
      'Choose cleanly between Short/Long Polling, SSE (LLM streaming!), WebSockets, and WebRTC',
      'Distinguish L4 (TCP/IP passthrough) vs L7 (HTTP/gRPC aware, TLS termination) Load Balancers',
      'Explain Consistent Hashing with Virtual Nodes (vnodes) and Bounded-Load Consistent Hashing',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'HTTP/1.1 -> HTTP/2 -> HTTP/3 (QUIC) & Real-Time Protocols',
        durationHint: '8 min',
        instructorNarrative: [
          'HTTP/2 multiplexed multiple streams over ONE TCP connection, solving application-level Head-of-Line (HoL) blocking. However, if ONE TCP packet drops on a flaky 4G mobile network in India, the OS kernel stalls ALL multiplexed HTTP/2 streams waiting for retransmission (TCP HoL blocking). HTTP/3 runs QUIC over UDP with independent per-stream recovery and 0-RTT connection resumption — ideal for mobile-heavy apps like Swiggy, Uber, and YouTube.',
        ],
        table: {
          headers: ['Protocol', 'Direction', 'Best SDE-3 Use Case'],
          rows: [
            ['HTTP + Long Polling', 'Client pulls', 'Simple infrequent updates, legacy firewalls'],
            ['Server-Sent Events (SSE)', 'Server -> Client stream (HTTP)', 'LLM token streaming (ChatGPT/Claude), live stock/cricket feeds'],
            ['WebSockets', 'Full-duplex bidirectional TCP', 'WhatsApp/Discord chat, Google Docs, live multiplayer'],
            ['WebRTC', 'Peer-to-peer UDP', 'Video/voice calls (Zoom/Meet), ultra-low latency media'],
          ],
        },
      },
      {
        stepNumber: 2,
        title: 'OS Concurrency (`epoll`) & Consistent Hashing with Virtual Nodes',
        durationHint: '8 min',
        instructorNarrative: [
          'Thread-per-connection servers choke at ~10k concurrent sockets due to ~1 MB stack RAM per thread and OS context switching. Nginx, Netty, Envoy, and Node use Linux `epoll` (non-blocking event loop) to multiplex 500k+ idle WebSocket connections per machine using a handful of threads.',
          'For sharding caches/DBs without reshuffling 90% of keys when a node joins/leaves (`hash(k) % N` fails!), Consistent Hashing places servers and keys on a 0..2^32-1 ring. Adding 100–200 **Virtual Nodes (vnodes)** per physical server prevents uneven ring arcs and spreads load evenly if a node crashes!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-net-ch',
        title: 'L4/L7 Load Balancing into Consistent Hash Ring',
        caption: 'Edge L4 (Anycast) absorbs raw TCP; L7 terminates TLS and routes by path/key.',
        mermaid: `flowchart LR
  U[Mobile / Web Clients] -->|HTTP/3 QUIC| L4[L4 LB<br/>Anycast / BGP]
  L4 --> L7[L7 API Gateway<br/>Envoy TLS + Auth]
  L7 -->|Consistent Hash + Vnodes| S1[Shard / Cache 1]
  L7 --> S2[Shard / Cache 2]
  L7 --> S3[Shard / Cache 3]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Networking & Sharding',
        l4: 'Draws a generic "Load Balancer" and uses `hash(key) % N` for sharding.',
        l5: 'Separates L4 vs L7, picks SSE vs WebSockets with rationale, uses Consistent Hashing + vnodes.',
        l6: 'Explains Google Bounded-Load Consistent Hashing for hot keys, TCP `TIME_WAIT` ephemeral port exhaustion, and connection pooling.',
      },
    ],
    handsOnLab: {
      title: 'Consistent Hash Ring with Virtual Nodes in Java 17',
      objective: 'Verify adding 1 node to a 4-node ring moves only ~20% of keys instead of ~80%.',
      starterPrompt: 'Implement a `ConsistentHashRing` using `TreeMap<Long, String>` with 150 vnodes per server and `ceilingEntry(hash)` wrapping to `firstEntry()`.',
      verificationChecklist: [
        'Uses `TreeMap.ceilingEntry()` with wrap-around to `firstEntry()`',
        '150 vnodes per physical node keeps standard deviation of key distribution < 10%',
      ],
      files: [
        {
          filename: 'ConsistentHashRing.java',
          language: 'java',
          description: 'Production-clean Consistent Hash Ring with virtual nodes.',
          code: `import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.CRC32;

public class ConsistentHashRing {
    private final int vnodes;
    private final TreeMap<Long, String> ring = new TreeMap<>();

    public ConsistentHashRing(int vnodes) { this.vnodes = vnodes; }

    private long hash(String key) {
        CRC32 crc = new CRC32();
        crc.update(key.getBytes(StandardCharsets.UTF_8));
        return crc.getValue();
    }

    public void addNode(String node) {
        for (int i = 0; i < vnodes; i++) ring.put(hash(node + "#" + i), node);
    }

    public String getNode(String key) {
        if (ring.isEmpty()) throw new IllegalStateException("Empty ring");
        var entry = ring.ceilingEntry(hash(key));
        return (entry != null ? entry : ring.firstEntry()).getValue();
    }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'net-q1',
        question: 'Why is Server-Sent Events (SSE) preferred over WebSockets for streaming LLM tokens from ChatGPT/Claude?',
        options: [
          'WebSockets cannot send UTF-8 text.',
          'Token streaming is strictly unidirectional (Server -> Client); SSE runs over standard HTTP/2, works seamlessly with L7 proxies/CDNs/auto-reconnect, and avoids WebSocket upgrade statefulness.',
          'SSE uses UDP.',
          'WebSockets are limited to 1 KB messages.',
        ],
        correctIndex: 1,
        explanation: 'SSE is simpler, firewall/proxy-friendly, and natively supports HTTP/2 multiplexing for one-way server-to-client token streams.',
      },
      {
        id: 'net-q2',
        question: 'What specific problem do Virtual Nodes (vnodes) solve in Consistent Hashing?',
        options: [
          'They eliminate hash collisions completely.',
          'They smooth out uneven key distribution across the ring and spread a failed node\'s load across ALL remaining nodes instead of overloading just one neighbor.',
          'They encrypt keys on the ring.',
          'They enable SQL joins across shards.',
        ],
        correctIndex: 1,
        explanation: 'Without vnodes, 4 physical nodes can land unevenly on the hash ring, and 1 node dying dumps 100% of its traffic onto a single clockwise neighbor (cascading failure).',
      },
    ],
    pushbacks: [
      {
        id: 'net-p1',
        interviewerQuestion: 'Even with 200 vnodes, one celebrity key (`user:virat_kohli`) gets 100k QPS and melts Shard 3. How does Consistent Hashing help?',
        whatTripsSde2: 'Saying "vnodes solve hot keys" (WRONG — all requests for the same key still hash to ONE node!).',
        sde3ModelAnswer: '"Consistent hashing only balances across MANY distinct keys; a single hot key still hits one node. Fix hot keys by: (1) local in-memory L1 cache (5s TTL) on app servers, (2) key salting (`virat_kohli#0..9`) fanned across 10 shards, or (3) read replicas behind the hot shard."',
      },
    ],
  },
  {
    id: 'hld-storage-engines',
    number: 23,
    trackId: 'hld-foundations',
    title: 'Storage Engines Under the Hood: B+ Trees, LSM-Trees, ACID & MVCC',
    subtitle: 'Why Postgres uses B+Trees while Cassandra/RocksDB use LSM-Trees, how Bloom Filters work, and real isolation anomalies (Write Skew!).',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 40,
    companies: ['Google', 'Amazon', 'Uber', 'Databricks', 'Rubrik', 'Razorpay', 'Flipkart'],
    tags: ['B+ Tree', 'LSM Tree', 'SSTable', 'WAL', 'Bloom Filter', 'MVCC', 'Write Skew', 'Sharding'],
    oneLineTakeaway: 'B+Trees optimize predictable in-place reads (random I/O on writes); LSM-Trees convert random writes into sequential append-only flushes (at the cost of compaction & read amplification).',
    learningObjectives: [
      'Explain B+Tree page splits, fan-out, and why 4 levels index billions of rows',
      'Trace LSM-Tree write path (WAL -> Memtable -> Immutable SSTables -> Compaction) and read path (Bloom Filter -> Sparse Index)',
      'Distinguish Read Committed, Snapshot Isolation (Repeatable Read), and Serializable — and spot Write Skew!',
      'Choose shard keys that avoid sequential-ID hot spots while supporting primary access patterns',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'B+ Tree vs LSM-Tree: Random I/O vs Sequential I/O',
        durationHint: '10 min',
        instructorNarrative: [
          'Every time an interviewer asks "Postgres or Cassandra?", they are really testing whether you understand B+Trees vs LSM-Trees:',
        ],
        table: {
          headers: ['Dimension', 'B+ Tree (Postgres / InnoDB)', 'LSM-Tree (Cassandra / RocksDB / ScyllaDB)'],
          rows: [
            ['Write Path', 'Append WAL + update 8KB/16KB page in-place (random disk I/O + page splits)', 'Append WAL + O(log n) in-memory Memtable -> sequential SSTable flush'],
            ['Read Path', 'Predictable O(log_B N) ~3-4 page hops; single canonical location per key', 'Check Memtable -> L0..Lk SSTables (mitigated by Bloom Filters & Sparse Index)'],
            ['Background Overhead', 'Minimal (MVCC Vacuum / Buffer Pool flush)', 'Heavy Size-Tiered or Leveled Compaction (can cause p99 latency spikes!)'],
            ['Best Workload', 'Transactional OLTP, updates, strong ACID, complex secondary indexes', 'Write-heavy telemetry, chat logs, time-series, append-mostly KV'],
          ],
        },
        callout: {
          type: 'invariant',
          title: 'Tombstones in LSM-Trees',
          body: 'In an LSM-Tree, `DELETE` does NOT erase bytes on disk (SSTables are immutable!). It writes a `TOMBSTONE` marker that is only reclaimed later during compaction. Millions of tombstones in one Cassandra partition cause severe read timeouts!',
        },
      },
      {
        stepNumber: 2,
        title: 'MVCC & The Write Skew Anomaly (L5/L6 Favorite)',
        durationHint: '8 min',
        instructorNarrative: [
          'PostgreSQL\'s `REPEATABLE READ` (Snapshot Isolation) prevents Dirty Reads, Non-Repeatable Reads, and Phantom Reads — yet STILL allows **Write Skew**! Classic example: Two on-call doctors both check `SELECT COUNT(*) FROM oncall WHERE active=true` (both see `2` on their snapshot) and simultaneously update DIFFERENT rows (`doctor_1 = off`, `doctor_2 = off`). Both commits succeed, leaving ZERO doctors on call!',
          'How to prevent Write Skew in interviews: (1) Lock the predicate/parent row with `SELECT ... FOR UPDATE`, (2) Use `SERIALIZABLE` (SSI in Postgres) with retry-on-serialization-failure, or (3) Materialize a conflict row.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-lsm-flow',
        title: 'LSM-Tree Write & Read Architecture',
        caption: 'Sequential writes to WAL + Memtable; Bloom filters skip SSTables that definitely lack the key.',
        mermaid: `flowchart TD
  W[Write Key=Val] --> WAL[1. Append Disk WAL<br/>Durability]
  W --> MEM[2. Insert RAM Memtable<br/>SkipList]
  MEM -->|Full -> Flush| L0[L0 Immutable SSTables]
  L0 -->|Background Compaction| L1[L1..Lk Sorted SSTables]
  R[Read Key] --> MEM
  R -->|Miss -> Check Bloom Filter| L0
  L0 -->|Miss -> Bloom Filter| L1`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Storage Engine Selection',
        l4: 'Says "SQL doesn\'t scale, use NoSQL."',
        l5: 'Justifies B+Tree vs LSM from read/write ratio, ACID needs, and partition key cardinality.',
        l6: 'Reasons about RUM conjecture (Read/Update/Memory amplification), LSM compaction stalls, MVCC Write Skew, and Postgres VACUUM bloat.',
      },
    ],
    handsOnLab: {
      title: 'Observe B+Tree vs MVCC Locking in Local Postgres',
      objective: 'Run SQL queries showing covering index scans and `SELECT FOR UPDATE SKIP LOCKED`.',
      starterPrompt: 'Inspect the SQL below showing how `SKIP LOCKED` builds a rock-solid, zero-contention Postgres job queue.',
      verificationChecklist: [
        'Understands why `SKIP LOCKED` prevents workers from blocking on each other',
        'Can explain why composite index `(tenant_id, created_at)` serves `WHERE tenant_id=? ORDER BY created_at` without sorting',
      ],
      files: [
        {
          filename: 'postgres_sde3_patterns.sql',
          language: 'sql',
          description: 'Production Postgres patterns: conditional reservation & SKIP LOCKED worker claim.',
          code: `-- 1. Authoritative Seat Hold (prevents double-booking across N app pods!)
UPDATE show_seats
SET status = 'HELD', held_by = $1, hold_expires_at = NOW() + INTERVAL '10 minutes', version = version + 1
WHERE show_id = $2 AND seat_id = $3
  AND (status = 'AVAILABLE' OR (status = 'HELD' AND hold_expires_at < NOW()))
RETURNING *;

-- 2. Zero-Contention Job Claiming with SKIP LOCKED
WITH next_job AS (
  SELECT id FROM jobs
  WHERE status = 'PENDING' AND run_at <= NOW()
  ORDER BY run_at ASC
  FOR UPDATE SKIP LOCKED
  LIMIT 1
)
UPDATE jobs SET status = 'RUNNING', leased_until = NOW() + INTERVAL '60 seconds'
FROM next_job WHERE jobs.id = next_job.id
RETURNING jobs.*;`,
        },
      ],
    },
    quiz: [
      {
        id: 'st-q1',
        question: 'In an LSM-Tree database, what guarantee does a Bloom Filter provide on a read lookup?',
        options: [
          'Zero false positives and zero false negatives.',
          'Zero false negatives (if it says "NOT present", we safely skip reading that SSTable from disk), with a small tunable false-positive rate.',
          'It stores the actual values in RAM.',
          'It replaces the Write-Ahead Log.',
        ],
        correctIndex: 1,
        explanation: 'Bloom filters never have false negatives — if the filter says a key is absent from an SSTable, we avoid an expensive disk seek completely.',
      },
      {
        id: 'st-q2',
        question: 'Which anomaly can STILL occur under Snapshot Isolation (PostgreSQL REPEATABLE READ) when two transactions read overlapping rows and write to DIFFERENT rows?',
        options: ['Dirty Read', 'Non-Repeatable Read', 'Write Skew', 'Lost Update on same row'],
        correctIndex: 2,
        explanation: 'Snapshot isolation detects write-write conflicts on the SAME row, but misses Write Skew across disjoint rows unless you use `SELECT FOR UPDATE` or `SERIALIZABLE`.',
      },
    ],
    pushbacks: [
      {
        id: 'st-p1',
        interviewerQuestion: 'You sharded your Orders table by `created_at` date range. What goes wrong during a Diwali Flipkart sale?',
        whatTripsSde2: 'Saying "date sharding is great for range queries."',
        sde3ModelAnswer: '"Range sharding on monotonic `created_at` sends 100% of live Diwali writes to the SINGLE newest shard (write hot spot!), leaving all other shards idle! Instead, hash-shard by `order_id` or `user_id` to spread writes uniformly across all shards, and use local secondary indexes or async OLAP (ClickHouse) for date-range analytics."',
      },
    ],
  },
  {
    id: 'hld-caching-disasters',
    number: 24,
    trackId: 'hld-foundations',
    title: 'Caching Topologies & Defeating the 4 Deadly Cache Disasters',
    subtitle: 'Cache-Aside vs Write-Through vs Write-Behind, Stampede/Penetration/Breakdown/Avalanche, and Redis Cluster 16,384 hash slots.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 25,
    companies: ['Amazon', 'Flipkart', 'Swiggy', 'Uber', 'Google', 'Meta'],
    tags: ['Redis', 'Cache-Aside', 'Cache Stampede', 'Bloom Filter', 'TTL Jitter', 'Singleflight'],
    oneLineTakeaway: 'A cache is easy to add and easy to catastrophically misconfigure: always defend against Stampede (singleflight/mutex), Penetration (Bloom/null cache), and Avalanche (TTL jitter).',
    learningObjectives: [
      'Pick accurately between Cache-Aside, Read-Through, Write-Through, and Write-Behind',
      'Mitigate all 4 production cache disasters: Stampede, Penetration, Breakdown, Avalanche',
      'Explain Redis single-threaded event loop, RDB vs AOF persistence, and Redis Cluster 16,384 hash slots',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'The 4 Deadly Cache Disasters & Production Defenses',
        durationHint: '8 min',
        instructorNarrative: [
          'Name these 4 failure modes proactively whenever you draw a Redis box:',
        ],
        table: {
          headers: ['Disaster', 'What Happens', 'SDE-3 Production Defense'],
          rows: [
            ['1. Cache Stampede (Thundering Herd)', 'A hot key expires; 5,000 concurrent requests miss cache and slam the DB simultaneously.', 'Request coalescing (Singleflight / per-key mutex) OR Probabilistic Early Expiration (XFetch).'],
            ['2. Cache Penetration', 'Malicious/buggy traffic queries non-existent IDs (`id=-999`) that always miss cache and hit DB.', 'Bloom Filter in front of cache + cache negative/null results with short TTL (30-60s).'],
            ['3. Cache Breakdown', 'One mega-hot celebrity key expires or evicts under peak load.', 'Never expire hot keys synchronously — use logical expiry + async background refresh worker.'],
            ['4. Cache Avalanche', '10M keys loaded at startup with identical 1-hour TTL all expire at the exact same second.', 'Add random TTL jitter (`ttl + random(0, 15%)`) + circuit breaker / graceful DB degradation.'],
          ],
        },
      },
      {
        stepNumber: 2,
        title: 'Cache Invalidation Race (DB Write vs Cache Delete)',
        durationHint: '6 min',
        instructorNarrative: [
          'In Cache-Aside, ALWAYS update the DB first and then DELETE (not update!) the cache key. Deleting is idempotent and avoids out-of-order concurrent writers leaving stale values in Redis. For mission-critical freshness, tail the DB WAL via CDC (Debezium -> Kafka -> Cache Invalidator) so invalidation survives app crashes after DB commit!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-cache-cdc',
        title: 'Crash-Safe Cache Invalidation via CDC',
        caption: 'Eliminates stale cache windows when an app pod crashes between DB commit and Redis DEL.',
        mermaid: `flowchart LR
  App[App Service] -->|1. Read Miss| R[(Redis Cluster)]
  App -->|2. Write| DB[(PostgreSQL)]
  DB -.->|3. WAL CDC| K[[Kafka]]
  K -->|4. DEL key| R`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Caching Depth',
        l4: 'Draws Redis box and says "we set a 5-minute TTL."',
        l5: 'Defends against Stampede (singleflight), Penetration (Bloom/null), Avalanche (jitter), and deletes-on-write.',
        l6: 'Designs L1 local Caffeine + L2 Redis two-tier caching for mega-hot keys, CDC invalidation, and Redis Cluster hash-tag co-location.',
      },
    ],
    handsOnLab: {
      title: 'Singleflight Request Coalescer in Java 17',
      objective: 'Ensure 1,000 concurrent cache misses for the same key trigger strictly ONE DB query.',
      starterPrompt: 'Use `ConcurrentHashMap<K, CompletableFuture<V>>` with `putIfAbsent` so concurrent misses await the single in-flight DB fetch.',
      verificationChecklist: [
        '1,000 concurrent misses for key K -> strictly 1 DB fetch executed',
        'Placeholder removed in `finally` block so future misses after TTL can reload',
      ],
      files: [
        {
          filename: 'SingleflightLoader.java',
          language: 'java',
          description: 'Zero-stampede request coalescer (Go singleflight equivalent in Java 17).',
          code: `import java.util.concurrent.*;
import java.util.function.Supplier;

public class SingleflightLoader<K, V> {
    private final ConcurrentHashMap<K, CompletableFuture<V>> inflight = new ConcurrentHashMap<>();

    public V loadOnce(K key, Supplier<V> dbFetch) {
        CompletableFuture<V> created = new CompletableFuture<>();
        CompletableFuture<V> existing = inflight.putIfAbsent(key, created);
        if (existing != null) {
            return existing.join(); // Coalesce onto the single in-flight DB call!
        }
        try {
            V value = dbFetch.get();
            created.complete(value);
            return value;
        } catch (RuntimeException ex) {
            created.completeExceptionally(ex);
            throw ex;
        } finally {
            inflight.remove(key, created);
        }
    }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'ca-q1',
        question: 'Why is `DELETE key` preferred over `SET key newValue` in Cache-Aside after updating a database row?',
        options: [
          'Redis DELETE is 100x faster.',
          'Concurrent writes can finish in reverse order (Write A commits DB first, Write B commits DB second, then Write A overwrites Redis last -> permanently stale cache!). DELETE avoids blind overwrites.',
          'Redis does not support SET on existing keys.',
          'DELETE saves network bandwidth only.',
        ],
        correctIndex: 1,
        explanation: 'Out-of-order concurrent `SET`s leave the older value stuck in cache until TTL expires. Invalidating (deleting) forces the next reader to pull fresh state from DB.',
      },
    ],
    pushbacks: [
      {
        id: 'ca-p1',
        interviewerQuestion: 'If your entire Redis Cluster crashes right now during peak IPL traffic, does your app stay up?',
        whatTripsSde2: 'Saying "yes, it just falls back to Postgres" (without checking if Postgres can handle 50x traffic!).',
        sde3ModelAnswer: '"If cache hit rate was 98%, a total Redis outage sends 50x traffic to Postgres and instantly melts it. Defense: (1) L1 short-TTL local in-memory cache (10-30s) absorbs hot keys, (2) DB-protecting concurrency bulkhead / rate limiter sheds non-critical reads with 503/stale fallback, and (3) warm standby Redis replicas with auto-failover."',
      },
    ],
  },
  {
    id: 'hld-kafka-async',
    number: 25,
    trackId: 'hld-foundations',
    title: 'Kafka Internals, Delivery Semantics & The Transactional Outbox',
    subtitle: 'Append-only commit log, OS Page Cache + Zero-Copy `sendfile`, ISR, Partitioning, At-Least-Once + Idempotent Consumers, and Debezium CDC.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Confluent', 'Uber', 'Amazon', 'Flipkart', 'Razorpay', 'Swiggy', 'Stripe'],
    tags: ['Kafka', 'Zero-Copy', 'ISR', 'Transactional Outbox', 'CDC', 'Debezium', 'DLQ'],
    oneLineTakeaway: 'Kafka is fast because of sequential disk I/O + OS Page Cache + zero-copy `sendfile`; pair it with Transactional Outbox + Idempotent Consumers to eliminate dual-write bugs.',
    learningObjectives: [
      'Explain why Kafka achieves millions of msg/sec on spinning/SSD disks (sequential append + Page Cache + `sendfile`)',
      'Design partition keys for per-entity ordering without creating hot partitions',
      'Solve the Dual-Write Problem using Transactional Outbox + Debezium CDC',
      'Handle poison-pill messages cleanly with Retry Topics + Dead-Letter Queues (DLQ)',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why Kafka Is Fast & How Partitioning Works',
        durationHint: '8 min',
        instructorNarrative: [
          'Unlike traditional brokers that track per-message ACK state in RAM, Kafka is a distributed **append-only commit log**. Writes append sequentially to segment files in the OS Page Cache; reads use Linux `sendfile()` (zero-copy DMA transfer straight from Page Cache to NIC without copying bytes into JVM user space!).',
          'Parallelism Rule: Inside one Consumer Group, each partition is consumed by at most ONE consumer instance. Having 20 consumers on a 4-partition topic leaves 16 consumers completely idle! Set `acks=all` + `min.insync.replicas=2` (with RF=3) to prevent data loss on broker failure.',
        ],
      },
      {
        stepNumber: 2,
        title: 'The Dual-Write Bug & Transactional Outbox + CDC',
        durationHint: '8 min',
        instructorNarrative: [
          'Classic SDE-2 bug: `db.save(order); kafka.publish(orderCreated);`. What if the pod crashes between line 1 and line 2? The order is saved in Postgres, but the Kafka event NEVER fired — payment/shipping never happens!',
          'The SDE-3 fix: Write `orders` AND an `outbox_events` row inside the **SAME local ACID Postgres transaction**. Then a Debezium CDC connector tails the Postgres WAL (`pg_logical`) and publishes every committed outbox row to Kafka with at-least-once delivery. Downstream consumers deduplicate on `event_id`!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-outbox-cdc',
        title: 'Transactional Outbox + Debezium CDC Pattern',
        caption: 'Eliminates the dual-write gap without slow 2-Phase Commit across DB and Kafka.',
        mermaid: `flowchart LR
  Svc[Order Service] -->|Single ACID TX:<br/>INSERT order + INSERT outbox| DB[(PostgreSQL<br/>WAL)]
  DB -.->|Tail WAL| Deb[Debezium CDC]
  Deb -->|At-Least-Once| K[[Kafka Topic]]
  K --> C[Idempotent Consumer<br/>Dedup by event_id]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Messaging & Correctness',
        l4: 'Writes DB then publishes to Kafka directly; claims "Kafka gives exactly-once end-to-end."',
        l5: 'Uses Transactional Outbox + CDC, explains `acks=all`/ISR, partition key ordering, DLQ, and idempotent consumers.',
        l6: 'Explains why Kafka EOS only covers Kafka-to-Kafka streams (not external side effects), handles consumer rebalance storms with CooperativeStickyAssignor.',
      },
    ],
    handsOnLab: {
      title: 'Outbox Table Schema & Idempotent Consumer SQL',
      objective: 'Write the exact Postgres Outbox schema and consumer deduplication table.',
      starterPrompt: 'Review how `processed_events(event_id PRIMARY KEY)` inside the consumer\'s local transaction guarantees idempotent processing.',
      verificationChecklist: [
        'Outbox insert happens in the exact same DB transaction as the domain update',
        'Consumer inserts `event_id` + updates its domain table in one transaction (duplicate event hits PK conflict and is safely skipped)',
      ],
      files: [
        {
          filename: 'outbox_and_dedup.sql',
          language: 'sql',
          description: 'Production Outbox + Consumer Deduplication SQL pattern.',
          code: `-- Producer DB (same TX as INSERT INTO orders)
CREATE TABLE outbox_events (
  event_id     UUID PRIMARY KEY,
  aggregate_id VARCHAR(64) NOT NULL, -- becomes Kafka partition key!
  event_type   VARCHAR(64) NOT NULL,
  payload      JSONB NOT NULL,
  created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Consumer DB (atomic idempotent processing)
BEGIN;
  INSERT INTO processed_events(event_id, processed_at)
  VALUES ($1, NOW())
  ON CONFLICT (event_id) DO NOTHING;
  -- Only apply business side-effect if row was actually inserted (ROW_COUNT = 1)!
COMMIT;`,
        },
      ],
    },
    quiz: [
      {
        id: 'kf-q1',
        question: 'If a Kafka topic has 6 partitions and you scale your Consumer Group to 12 pod instances, how many pods actively consume messages?',
        options: ['12 pods', '6 pods (the other 6 sit idle as hot standbys)', '1 pod', '24 pods'],
        correctIndex: 1,
        explanation: 'Kafka assigns at most one consumer per partition within a consumer group to preserve per-partition ordering. Max parallelism = number of partitions.',
      },
      {
        id: 'kf-q2',
        question: 'Does the Transactional Outbox pattern alone guarantee that a downstream consumer processes each event strictly once?',
        options: [
          'Yes, it guarantees exactly-once end-to-end.',
          'No — it guarantees at-least-once event publication; CDC retries or consumer crashes can still deliver duplicates, so consumers MUST be idempotent.',
          'No, it only provides at-most-once delivery.',
          'Only if you disable WAL.',
        ],
        correctIndex: 1,
        explanation: 'Outbox solves the DB-to-Broker dual-write gap with at-least-once reliability; consumer-side idempotency closes the loop.',
      },
    ],
    pushbacks: [
      {
        id: 'kf-p1',
        interviewerQuestion: 'One malformed JSON message lands in Partition 2 and crashes your consumer in an infinite loop, blocking 50,000 valid orders behind it! How do you fix this?',
        whatTripsSde2: 'Saying "we log the error and skip it" (losing data!) or "retry forever."',
        sde3ModelAnswer: '"Classify errors: non-retryable deserialization/4xx bugs go IMMEDIATELY to a Dead-Letter Queue (DLQ) topic with alert + replay tooling. Transient 5xx errors go to a non-blocking Retry Topic (e.g., 1m -> 5m -> 30m delay) before DLQ so Partition 2 never stalls behind a single poison pill."',
      },
    ],
  },
  {
    id: 'hld-distributed-theory',
    number: 26,
    trackId: 'hld-foundations',
    title: 'Distributed Systems Theory: CAP/PACELC, Quorums, Raft & Fencing Tokens',
    subtitle: 'The Staff-level core: why wall clocks lie, Raft leader election, `R + W > N` quorums, 2PC vs Saga, and defeating zombie workers with Fencing Tokens.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 40,
    companies: ['Google', 'Amazon', 'Uber', 'Databricks', 'Rubrik', 'Confluent', 'Stripe'],
    tags: ['CAP', 'PACELC', 'Raft', 'Quorums', 'TrueTime', 'Saga', 'Fencing Tokens', 'Split-Brain'],
    oneLineTakeaway: 'Never say "pick 2 of 3 in CAP" — networks always partition! Reason with PACELC, prove quorum overlap (`R + W > N`), and stop zombie workers with monotonic Fencing Tokens.',
    learningObjectives: [
      'Apply PACELC (Partition -> A vs C; Else -> Latency vs Consistency) to real databases',
      'Explain Raft consensus (Term, Leader Election, AppendEntries, Log Matching) at an architectural level',
      'Compare 2PC (blocking coordinator) vs Saga (Orchestration vs Choreography)',
      'Trace the Zombie Worker GC-pause bug and how Fencing Tokens at the storage layer defeat it',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'CAP Is Incomplete — Use PACELC & Quorum Math',
        durationHint: '8 min',
        instructorNarrative: [
          'Physical networks ALWAYS experience partitions, so "CA" does not exist in distributed systems. Even when there is NO partition (99.99% of the time), you still face a trade-off: **Latency vs Consistency (ELC)**! Dynamo/Cassandra are `PA/EL` (favor availability on partition, low latency normally); Spanner/etcd/ZooKeeper are `PC/EC` (favor strong consistency always).',
          'In leaderless Quorum systems (`N` replicas), setting `W + R > N` (e.g., `N=3, W=2, R=2`) guarantees the read set and write set overlap on at least 1 replica holding the latest version (though sloppy quorums or concurrent writes still require Vector Clocks / LWW + read repair!).',
        ],
      },
      {
        stepNumber: 2,
        title: 'Raft Consensus & Why Distributed Locks Need Fencing Tokens',
        durationHint: '10 min',
        instructorNarrative: [
          'When you need a strongly consistent metadata store, leader election, or config registry (like S3\'s key index or Kubernetes etcd), you use **Raft** across 3 or 5 nodes (`2f + 1` tolerates `f` failures). A Raft Leader appends entries to a majority quorum before committing; if partitioned, a minority old leader cannot commit writes.',
          'Now trace the **Zombie Worker Bug** (Martin Kleppmann\'s classic DDIA Chapter 8 trap): Worker 1 acquires a 30s lock/lease from etcd, then hits a 45-second JVM Stop-The-World GC pause! etcd expires the lease and grants it to Worker 2. Worker 2 writes to S3/DB. Then Worker 1 wakes up, thinks it still holds the lock, and overwrites Worker 2\'s data!',
          'The L6+ Fix — **Fencing Tokens**: Every time etcd/ZooKeeper grants a lease, it issues a strictly monotonic integer token (`token = 33` to Worker 1, `token = 34` to Worker 2). The storage server remembers `max_seen_token = 34` and REJECTS Worker 1\'s stale write carrying `token = 33`!',
        ],
        callout: {
          type: 'invariant',
          title: 'Distributed Lock Without Fencing = Optimization Only',
          body: 'Use a distributed lock without fencing ONLY to avoid duplicate wasted work (efficiency). For correctness (preventing corruption or double billing), the authoritative storage layer MUST validate a fencing token or conditional version.',
        },
      },
    ],
    diagrams: [
      {
        id: 'hld-fencing-seq',
        title: 'How Monotonic Fencing Tokens Defeat Zombie Workers',
        caption: 'Storage rejects stale writes from a GC-paused worker even after its lease expired.',
        mermaid: `sequenceDiagram
  participant W1 as Worker 1 (Zombie)
  participant L as Lock Service (etcd/Raft)
  participant S as Storage Engine
  participant W2 as Worker 2
  W1->>L: Acquire Lease
  L-->>W1: OK (fencing_token = 33)
  Note over W1: 45s JVM GC Pause! Lease expires!
  W2->>L: Acquire Lease
  L-->>W2: OK (fencing_token = 34)
  W2->>S: Write(data, token=34)
  S-->>W2: 200 OK (max_token = 34)
  W1->>S: Write(stale_data, token=33)
  S-->>W1: 409 REJECTED (33 < 34)!`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Distributed Correctness',
        l4: 'Says "use CAP theorem" and "use a Redis lock so two workers don\'t clash."',
        l5: 'Applies PACELC, quorum math (`R+W>N`), Saga compensations vs 2PC, and Raft 3/5 node sizing.',
        l6: 'Traces GC-pause zombie workers + Fencing Tokens, explains NTP clock skew vs TrueTime commit-wait, and avoids split-brain.',
      },
    ],
    handsOnLab: {
      title: 'Fencing-Token Guarded Storage Writer in Java 17',
      objective: 'Verify a storage engine rejects stale writes with `token <= lastAcceptedToken`.',
      starterPrompt: 'Implement `FencedStorage.write(String key, String value, long fencingToken)` rejecting any token <= highest seen token for that key.',
      verificationChecklist: [
        'Write with token=34 succeeds',
        'Delayed zombie write with token=33 is rejected with `StaleFencingTokenException`',
      ],
      files: [
        {
          filename: 'FencedStorage.java',
          language: 'java',
          description: 'Authoritative storage check enforcing monotonic fencing tokens.',
          code: `import java.util.concurrent.ConcurrentHashMap;

public class FencedStorage {
    private record VersionedValue(String value, long token) {}
    private final ConcurrentHashMap<String, VersionedValue> store = new ConcurrentHashMap<>();

    public void write(String key, String value, long fencingToken) {
        store.compute(key, (k, existing) -> {
            if (existing != null && fencingToken <= existing.token()) {
                throw new IllegalStateException(
                    "REJECTED stale zombie write: token " + fencingToken + " <= " + existing.token()
                );
            }
            return new VersionedValue(value, fencingToken);
        });
    }
}`,
        },
      ],
    },
    quiz: [
      {
        id: 'dt-q1',
        question: 'How many nodes are needed in a Raft consensus cluster (e.g., etcd) to survive 2 simultaneous node failures?',
        options: ['3 nodes', '4 nodes', '5 nodes (2f + 1 where f=2)', '6 nodes'],
        correctIndex: 2,
        explanation: 'A Raft cluster needs a strict majority `(N/2)+1` to operate. With 5 nodes, majority is 3, so it tolerates 2 failures (4 nodes only tolerates 1 failure because majority is still 3!).',
      },
      {
        id: 'dt-q2',
        question: 'Why does Two-Phase Commit (2PC) struggle in high-availability microservices compared to the Saga Pattern?',
        options: [
          '2PC cannot work with SQL databases.',
          '2PC holds database locks across network RPCs and BLOCKS indefinitely if the Coordinator crashes during the Commit phase; Saga uses local transactions + compensating actions.',
          'Saga guarantees strict serializable isolation automatically.',
          '2PC is deprecated in Java.',
        ],
        correctIndex: 1,
        explanation: '2PC is a blocking protocol that couples availability of all participants. Saga trades strict isolation for high availability using local commits + compensating rollbacks.',
      },
    ],
    pushbacks: [
      {
        id: 'dt-p1',
        interviewerQuestion: 'Why not just use `System.currentTimeMillis()` timestamps from each server to resolve write conflicts (Last-Write-Wins)?',
        whatTripsSde2: 'Saying "NTP keeps server clocks synced so timestamps are accurate."',
        sde3ModelAnswer: '"NTP only syncs clocks to within ~10–100 milliseconds (and can jump backwards!). If Server A\'s clock is 40ms ahead of Server B, a newer write on Server B gets a SMALLER timestamp and is silently dropped by LWW! Use Lamport/Vector clocks, Hybrid Logical Clocks (HLC), or a Raft/TrueTime linearized authority when causality matters."',
      },
    ],
  },
];

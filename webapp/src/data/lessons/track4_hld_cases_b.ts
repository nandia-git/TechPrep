import type { Lesson } from '../../types/curriculum';

export const TRACK4B_LESSONS: Lesson[] = [
  {
    id: 'hld-whatsapp-chat',
    number: 33,
    trackId: 'hld-cases',
    title: 'WhatsApp / Discord Real-Time Chat & Presence System',
    subtitle: '50M concurrent WebSockets, stateful Chat Gateways + Session Registry, Cassandra/ScyllaDB `(channel_id, msg_id)` storage, and Presence fan-out.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Meta', 'Discord', 'Microsoft', 'Uber', 'Swiggy', 'Amazon'],
    tags: ['WebSockets', 'Cassandra', 'ScyllaDB', 'Presence', 'Fan-out', 'E2E Encryption'],
    oneLineTakeaway: 'Scale chat by keeping WebSocket Gateways thin and stateless of business logic, routing via a Redis Session Registry (`user_id -> gateway_host`), and storing messages in LSM-Tree storage keyed by `(chat_id, snowflake_msg_id)`.',
    learningObjectives: [
      'Design stateful WebSocket Gateways handling 500k connections/node with `epoll`',
      'Model Cassandra/ScyllaDB chat partitions `(channel_id, bucket_month)` to avoid unbounded mega-partitions',
      'Prevent Presence heartbeat storms (100M users * 1 ping/10s) using lazy-pull + debounce',
    ],
    steps: [
      {
        stepNumber: 1,
        title: '1-to-1 & Group Message Delivery Path',
        durationHint: '8 min',
        instructorNarrative: [
          'When Alice sends a message to Bob: (1) Alice\'s WebSocket Gateway assigns a k-sortable Snowflake `msg_id` and persists to ScyllaDB/Cassandra (`chat_id` partition key, `msg_id` clustering key DESC); (2) Gateway looks up `Bob -> Gateway_42` in Redis Session Registry; (3) If online, pushes over internal gRPC to `Gateway_42` -> Bob\'s WebSocket (and ACKs delivery receipt); (4) If offline, triggers Push Notification (APNs/FCM) and syncs when Bob reconnects using `last_synced_msg_id`.',
        ],
      },
      {
        stepNumber: 2,
        title: 'Discord\'s Mega-Partition Trap & Presence Optimization',
        durationHint: '8 min',
        instructorNarrative: [
          'In Cassandra, partitioning solely by `channel_id` means an active 5-year-old group chat grows to 50M messages in ONE partition (killing compaction and RAM!). Discord fixed this by adding a time bucket: `PRIMARY KEY ((channel_id, bucket_10days), message_id)`.',
          'For Online Presence: NEVER broadcast "Alice came online" to all 5,000 members of a Discord server every time her 4G flickers! Debounce disconnects by 30 seconds, and only push presence updates to users currently viewing the same active channel/DM list.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-chat-arch',
        title: 'WhatsApp / Discord WebSocket & Message Storage Flow',
        caption: 'Session Registry decouples sender gateway from receiver gateway; ScyllaDB stores time-bucketed chat history.',
        mermaid: `flowchart LR
  A[Alice] <-->|WebSocket| GW1[Chat Gateway 1]
  GW1 -->|1. Persist| SC[(ScyllaDB / Cassandra<br/>PK: chat_id, bucket)]
  GW1 -->|2. Lookup Bob| REG[(Redis Session Registry)]
  GW1 -->|3. Internal gRPC| GW2[Chat Gateway 2]
  GW2 <-->|WebSocket| B[Bob]
  GW1 -.->|If Offline| PUSH[APNs / FCM Push]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Storage & Group Scale',
        l4: 'Polls HTTP every 2 seconds and stores messages in a single MySQL table.',
        l5: 'WebSocket Gateways + Redis Session Registry + Cassandra/ScyllaDB time-bucketed partitions + offline sync cursor.',
        l6: 'Handles multi-device sync, large Discord servers (100k members -> read-time pull / Kafka fan-out instead of synchronous push), and E2E Signal Protocol key exchange.',
      },
    ],
    handsOnLab: {
      title: 'ScyllaDB / Cassandra Time-Bucketed Chat Schema',
      objective: 'Verify partition-key design supporting instant `LIMIT 50` reverse-chronological pagination.',
      starterPrompt: 'Check why `CLUSTERING ORDER BY (message_id DESC)` returns the latest 50 messages in a single sequential SSTable read!',
      verificationChecklist: [
        'Composite partition key `(channel_id, bucket)` bounds max partition size to < 100 MB',
        'Snowflake `message_id DESC` gives both global uniqueness and timestamp ordering',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'ch-q1',
        question: 'Why did Discord add a 10-day `bucket` to its Cassandra partition key `((channel_id, bucket), message_id)`?',
        options: [
          'Cassandra cannot sort by message_id.',
          'To bound maximum partition size so long-lived high-volume channels don\'t grow into multi-GB hot partitions that cause GC pauses and compaction timeouts.',
          'To delete messages after 10 days.',
          'To support SQL JOINs.',
        ],
        correctIndex: 1,
        explanation: 'Unbounded partitions degrade LSM compaction and read latency; time-bucketing bounds every partition cleanly.',
      },
    ],
    pushbacks: [
      {
        id: 'ch-p1',
        interviewerQuestion: 'Chat Gateway #7 crashes while holding 400,000 active WebSocket connections! What happens in the next 5 seconds?',
        whatTripsSde2: 'Saying "clients just reconnect immediately."',
        sde3ModelAnswer: '"400k simultaneous instant reconnects create a Reconnect Thundering Herd that melts the Auth service and remaining gateways! Defense: (1) Clients reconnect with randomized exponential backoff + jitter (1–15s), (2) Session Registry entries carry a 45s TTL heartbeat so stale routes auto-expire, and (3) Clients send `last_seen_msg_id` to delta-sync missed messages."',
      },
    ],
  },
  {
    id: 'hld-news-feed',
    number: 34,
    trackId: 'hld-cases',
    title: 'Social News Feed (Instagram / X Hybrid Fan-out)',
    subtitle: 'Fan-out on Write (Push) vs Fan-out on Read (Pull), the Celebrity Problem (100M followers), and ML ranking hydration.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 30,
    companies: ['Meta', 'X', 'LinkedIn', 'Google', 'Flipkart', 'ShareChat'],
    tags: ['News Feed', 'Hybrid Fan-out', 'Celebrity Problem', 'Redis Sorted Set', 'Ranking'],
    oneLineTakeaway: 'Push posts into followers\' Redis feeds for normal users (<10k followers), but PULL posts at read-time for mega-celebrities (Virat Kohli / Taylor Swift) and merge both lists!',
    learningObjectives: [
      'Quantify why pure Fan-out-on-Write breaks for a 100M-follower celebrity (100M Redis writes per post!)',
      'Design Hybrid Fan-out merging precomputed Redis Sorted Sets with live celebrity post caches',
      'Explain Hydration (storing only `(post_id, score)` in feed caches, hydrating content/likes at read time)',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Hybrid Fan-Out Architecture',
        durationHint: '8 min',
        instructorNarrative: [
          'Normal User (<10k followers) posts -> Kafka -> Fan-out Workers push `ZADD feed:{follower_id} timestamp post_id` (capped at top 500 IDs, only for active users who logged in within the last 30 days!).',
          'Celebrity (>10k followers) posts -> Write ONLY to `celebrity_posts:{author_id}`! When a user opens Instagram, the Feed Service reads their precomputed Redis Sorted Set + pulls the latest posts from the ~5–20 celebrities they follow, merges + deduplicates, runs the ML Ranking model, and hydrates full post objects/media URLs from CDN/Post Cache.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-feed-arch',
        title: 'Hybrid Push + Pull News Feed Architecture',
        caption: 'Normal users fan-out async via Kafka; celebrities are merged dynamically on read.',
        mermaid: `flowchart LR
  P[New Post] --> PS[Post Service] --> PDB[(Post DB)]
  PS -->|Normal User| K[[Kafka]] --> FW[Fan-out Workers] --> RF[(Redis User Feeds<br/>ZSET of post_ids)]
  PS -->|Celebrity| CF[(Celebrity Posts Cache)]
  R[User Opens Feed] --> AGG[Feed Aggregator + ML Ranker]
  AGG --> RF
  AGG --> CF
  AGG --> HYD[Post & Media Hydrator / CDN]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Feed Scaling',
        l4: 'Runs `SELECT * FROM posts WHERE author_id IN (SELECT followee FROM follows)` on every page load.',
        l5: 'Hybrid Push/Pull fan-out, active-user filtering, storing only `post_id` in Redis ZSETs + read-time hydration.',
        l6: 'Cursor-based pagination (no offset drift), seen-post Bloom Filter deduplication, and multi-stage ML feed ranking.',
      },
    ],
    handsOnLab: {
      title: 'Memory Math: Why Feed Caches Store Only `post_id`',
      objective: 'Compare storing 8-byte `post_id` vs 2 KB full JSON across 100M active users * 500 posts.',
      starterPrompt: '8B IDs + 8B timestamp = 16B * 500 * 100M = 800 GB RAM (affordable cluster!). Storing 2KB JSON would need 100 TB RAM AND make edits/deletes impossible to invalidate!',
      verificationChecklist: [
        'Storing only `(post_id, score)` shrinks RAM by ~100x',
        'Deleted/edited posts disappear automatically during read-time hydration',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'nf-q1',
        question: 'Why should Feed caches store ONLY `post_id`s instead of denormalized full post JSON (text, author avatar, like count)?',
        options: [
          'Redis cannot store strings.',
          'Storing only 8-byte IDs cuts RAM by ~100x AND ensures edits, deletes, and live like counts stay fresh when hydrated at read time.',
          'JSON breaks Sorted Sets.',
          'It eliminates the need for Kafka.',
        ],
        correctIndex: 1,
        explanation: 'ID-only feed lists keep Redis lean and prevent stale/deleted content from lingering across millions of follower feeds.',
      },
    ],
    pushbacks: [
      {
        id: 'nf-p1',
        interviewerQuestion: 'If a user follows 500 people and scrolls down to page 3, why does `OFFSET 40 LIMIT 20` cause duplicate posts to appear?',
        whatTripsSde2: 'Not knowing offset pagination shifts as new posts arrive.',
        sde3ModelAnswer: '"When 3 new posts are inserted at the top while the user reads page 1, `OFFSET 20` shifts down and shows the last 3 posts of page 1 again! Use **Cursor-based pagination** (`ZREVRANGEBYSCORE feed:u1 (last_seen_timestamp -inf LIMIT 20`), which is both duplicate-free and O(log N) instead of O(offset)."',
      },
    ],
  },
  {
    id: 'hld-ecommerce-search',
    number: 35,
    trackId: 'hld-cases',
    title: 'Quick-Commerce Checkout (Swiggy/Flipkart) & Distributed Search Engine',
    subtitle: 'Dark-store inventory Saga (Reserve -> Pay -> Confirm) + Distributed Inverted Index sharding, Scatter-Gather, and NRT indexing.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 40,
    companies: ['Flipkart', 'Amazon', 'Swiggy', 'Zepto', 'Google', 'Atlassian'],
    tags: ['Inventory Reservation', 'Saga', 'Inverted Index', 'Elasticsearch', 'Scatter-Gather', 'BM25'],
    oneLineTakeaway: 'Never oversell the last iPhone or milk packet at a dark store (atomic inventory reservation with TTL + Saga); power instant product search via document-sharded Inverted Indexes with Scatter-Gather BM25 ranking.',
    learningObjectives: [
      'Design Dark-Store / Warehouse Inventory Reservation (`available -= qty, reserved += qty`) with TTL expiry + Saga compensation',
      'Compare Document-Partitioned vs Term-Partitioned Inverted Indexes (and why Elasticsearch uses Document-Partitioning)',
      'Trace Near-Real-Time (NRT) search indexing from Catalog DB -> Debezium CDC -> Kafka -> Lucene Segments',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Inventory Reservation & Checkout Saga',
        durationHint: '8 min',
        instructorNarrative: [
          'In Flipkart/Swiggy Instamart, stock is scoped by `(dark_store_id, sku_id)`. At checkout initiation: `UPDATE inventory SET available = available - $qty, reserved = reserved + $qty WHERE store_id=$1 AND sku_id=$2 AND available >= $qty`. If `ROW_COUNT == 0`, fail fast with "Out of Stock". Insert a `reservation` row with 10-min TTL. On payment success -> commit (`reserved -= qty`); on payment failure/expiry -> Saga compensates (`available += qty, reserved -= qty`).',
        ],
      },
      {
        stepNumber: 2,
        title: 'Distributed Search Engine (Document-Sharded Inverted Index)',
        durationHint: '9 min',
        instructorNarrative: [
          'Why **Document-Partitioned** shards over Term-Partitioned? If you shard by Term ("apple" on Shard 1, "iphone" on Shard 2), a multi-word query `"apple iphone 16"` forces massive cross-network posting-list intersections AND hot terms melt one shard! With **Document-Partitioning**, each shard holds a full local Lucene Inverted Index for `1/K` of products; the Coordinator scatters `"apple iphone 16"` to all `K` shards in parallel, each shard returns its local top-50 by BM25 + ML score, and the Coordinator merges the final top-20 in <50ms!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-search-arch',
        title: 'NRT Catalog Indexing & Scatter-Gather Search',
        caption: 'CDC keeps search index fresh within ~1 second without coupling checkout writes to Elasticsearch.',
        mermaid: `flowchart LR
  CAT[(Catalog & Inventory DB)] -.->|CDC| K[[Kafka]] --> IDX[Indexer Workers]
  IDX --> S1[Search Shard 1<br/>Lucene Inverted Index]
  IDX --> S2[Search Shard 2]
  IDX --> S3[Search Shard 3]
  Q[User Search: iphone 16] --> CO[Search Coordinator<br/>Query Rewrite + Cache]
  CO -->|Scatter-Gather Top-50| S1 & S2 & S3`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Checkout & Search',
        l4: 'Uses SQL `LIKE "%iphone%"` and decrements inventory only after payment succeeds (overselling!).',
        l5: 'Atomic reserve-then-pay Saga + Document-partitioned Inverted Index + CDC NRT indexing.',
        l6: 'Handles partial shard failures (return partial results instead of 500!), dark-store availability bitsets in search filter cache, and tail-latency hedged shard queries.',
      },
    ],
    handsOnLab: {
      title: 'Scatter-Gather Tail Latency Math',
      objective: 'Understand why 50 search shards magnify p99 tail latency (`1 - 0.99^50 = 39.5%` chance at least 1 shard is slow!).',
      starterPrompt: 'How do Google/Amazon beat scatter-gather tail latency? Hedged requests (speculative retry to a replica shard after p95 delay) + partial-result deadline cutoffs!',
      verificationChecklist: [
        'Knows `P(at least 1 slow shard) = 1 - (1 - p)^N`',
        'Uses hedged requests + replica shards to keep p99 < 100ms',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'ec-q1',
        question: 'Why do Elasticsearch, Solr, and Google shard their Inverted Indexes by DOCUMENT ID instead of by TERM?',
        options: [
          'Terms cannot be hashed.',
          'Document sharding distributes hot terms evenly across all shards, makes single-document indexing touch only 1 shard, and computes multi-term intersections locally per shard without shuffling gigabytes of posting lists over the network.',
          'Term sharding cannot support BM25.',
          'Document sharding needs no coordinator.',
        ],
        correctIndex: 1,
        explanation: 'Document partitioning avoids hot-term skew and avoids shipping giant posting lists across the network for multi-word queries.',
      },
    ],
    pushbacks: [
      {
        id: 'ec-p1',
        interviewerQuestion: 'In Swiggy Instamart, Milk goes out of stock at Koramangala Dark Store #4 — if CDC takes 5 seconds to update Elasticsearch, users still see Milk in search results!',
        whatTripsSde2: 'Saying "5 seconds is fine" or "write directly to Elasticsearch on every order."',
        sde3ModelAnswer: '"Keep Elasticsearch for static/slow-changing catalog attributes (title, brand, embeddings), and check a fast Redis Dark-Store Stock Bitset (`store:{id}:oos_skus`) during search hydration/filtering! When stock hits 0, we flip 1 bit in Redis in <1ms so out-of-stock items vanish instantly."',
      },
    ],
  },
  {
    id: 'hld-scheduler-webhooks',
    number: 36,
    trackId: 'hld-cases',
    title: 'Distributed Job Scheduler & Multi-Tenant Webhook Platform',
    subtitle: 'Millions of delayed/cron jobs (leases + fencing tokens) + Stripe/Razorpay Webhook delivery (per-tenant circuit breakers, HMAC, DLQ, SSRF defense).',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Stripe', 'Razorpay', 'Atlassian', 'Uber', 'Amazon', 'Rippling'],
    tags: ['Job Scheduler', 'Leases', 'Fencing Tokens', 'Webhooks', 'Per-Tenant Queue', 'Noisy Neighbor'],
    oneLineTakeaway: 'Never let ONE slow merchant\'s broken webhook endpoint starve 10,000 healthy merchants — isolate tenants with per-tenant rate limits, circuit breakers, and tiered retry queues.',
    learningObjectives: [
      'Design a Distributed Job Scheduler polling time-bucketed partitions (`next_run_bucket`) with `SKIP LOCKED` leases',
      'Prevent duplicate/zombie job execution using heartbeats + monotonic fencing tokens',
      'Defend a multi-tenant Webhook Platform against Noisy Neighbors, slow endpoints, and SSRF attacks',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Distributed Job Scheduler (Partitioned by Time Bucket)',
        durationHint: '8 min',
        instructorNarrative: [
          'Do NOT scan a 500M-row `jobs` table with `WHERE run_at <= NOW()`. Partition jobs by `(shard_id, run_minute_bucket)`! Lightweight Poller nodes claim due jobs in batches (`FOR UPDATE SKIP LOCKED`), set `leased_until = NOW() + 60s` with an incremented `attempt_fencing_token`, and push them to Kafka -> Worker Fleet. If a worker dies, its lease expires after 60s and another worker safely reclaims the job.',
        ],
      },
      {
        stepNumber: 2,
        title: 'Multi-Tenant Webhook Delivery (Defeating Noisy Neighbors)',
        durationHint: '8 min',
        instructorNarrative: [
          'If Merchant X\'s webhook server hangs for 30 seconds on every POST, a shared worker pool exhausts all threads and delays Stripe/Razorpay webhooks for EVERY healthy merchant! Fix: (1) Strict connect/read timeouts (2s/5s), (2) Per-tenant concurrency cap + Circuit Breaker (trip after 50% 5xx -> divert Merchant X to a dedicated Slow/Retry topic), (3) Exponential backoff with jitter (`1m -> 5m -> 30m -> 2h -> DLQ`), and (4) Outbound proxy blocking RFC1918/169.254.169.254 IPs against SSRF!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-wh-arch',
        title: 'Multi-Tenant Webhook Delivery Engine',
        caption: 'Per-tenant circuit breakers & tiered delay topics prevent one broken merchant from starving others.',
        mermaid: `flowchart LR
  EV[Domain Events] --> K1[[Fast Delivery Topic]]
  K1 --> W[Delivery Workers<br/>HMAC Sign + 5s Timeout + SSRF Proxy]
  W -->|2xx| OK[Mark Delivered]
  W -->|5xx / Timeout| CB{Tenant Circuit<br/>Breaker}
  CB -->|Tripped| SLOW[[Slow / Retry Delay Topics<br/>1m -> 5m -> 30m]]
  SLOW -->|Max Retries| DLQ[[Tenant DLQ + Replay UI]]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Isolation & Reliability',
        l4: 'Single shared Kafka consumer calling merchant URLs with 30s timeout and inline `Thread.sleep` retries.',
        l5: 'Time-bucketed scheduler leases, HMAC signatures, 5s timeout, tiered Retry Topics + DLQ, per-tenant circuit breakers.',
        l6: 'Dedicated egress SSRF proxy (DNS rebinding defense), shuffle-sharded worker pools for enterprise tenants, and webhook delivery observability dashboard.',
      },
    ],
    handsOnLab: {
      title: 'SSRF-Safe Webhook Outbound Validation Checklist',
      objective: 'Verify how to prevent DNS rebinding SSRF when calling user-supplied webhook URLs.',
      starterPrompt: 'Never validate the DNS IP once and then let HttpClient resolve DNS a second time (DNS rebinding!). Resolve DNS -> verify public IP (reject 10.x, 127.x, 169.254.x) -> connect directly to that verified IP with the `Host` header.',
      verificationChecklist: [
        'Rejects RFC1918 private IPs, loopback, and cloud metadata `169.254.169.254`',
        'Pins resolved IP to defeat DNS rebinding attacks',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'wh-q1',
        question: 'Why must a webhook worker NEVER call `Thread.sleep(60_000)` to retry a failed merchant endpoint?',
        options: [
          'Java forbids sleeping in consumers.',
          'Blocking consumer threads stalls the entire Kafka partition for ALL other healthy merchants and triggers Kafka consumer rebalance timeouts!',
          'It breaks HMAC signatures.',
          'It doubles bandwidth cost.',
        ],
        correctIndex: 1,
        explanation: 'Always publish failed deliveries to non-blocking delayed Retry Topics (or a scheduled DB/Timing Wheel) so the fast partition keeps flowing.',
      },
    ],
    pushbacks: [
      {
        id: 'wh-p1',
        interviewerQuestion: 'Merchant Y configures a webhook URL pointing to `http://169.254.169.254/latest/meta-data/iam/security-credentials/`. What happens?',
        whatTripsSde2: 'Only checking `url.startsWith("https://")` (attackers use HTTP 302 redirects to internal IPs!).',
        sde3ModelAnswer: '"Route all webhook calls through a dedicated isolated Egress Proxy (e.g., Stripe Smokescreen) that disables automatic redirects (or re-validates every redirect hop), resolves DNS once, and blocks all private/link-local/metadata IP ranges at the network firewall level."',
      },
    ],
  },
  {
    id: 'hld-metrics-adclick',
    number: 37,
    trackId: 'hld-cases',
    title: 'Real-Time Metrics & Ad-Click Stream Aggregation (Flink + ClickHouse)',
    subtitle: '10M events/sec: Kafka + Apache Flink Event-Time Watermarks, Late Data handling, Exact Billing vs HyperLogLog/Count-Min Sketch, and Columnar OLAP.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 35,
    companies: ['Google', 'Meta', 'Uber', 'Amazon', 'Flipkart', 'Databricks', 'Hotstar'],
    tags: ['Apache Flink', 'Watermarks', 'ClickHouse', 'HyperLogLog', 'Count-Min Sketch', 'Exactly-Once'],
    oneLineTakeaway: 'Never aggregate 10M clicks/sec using `Processing Time` (network delays corrupt billing windows!) — use **Event Time + Watermarks** in Flink, exact deduplication for billing, and HyperLogLog/CMS for dashboards.',
    learningObjectives: [
      'Distinguish Event Time vs Processing Time and explain how Watermarks trigger windowed aggregations',
      'Handle late-arriving mobile events (e.g., subway tunnel reconnect) via Allowed Lateness + Side Outputs',
      'Choose Exact Aggregation (ad billing) vs Probabilistic Sketches (HyperLogLog for unique viewers, Count-Min Sketch for Top-K)',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Event Time, Watermarks & Late Data',
        durationHint: '8 min',
        instructorNarrative: [
          'Suppose a user clicks an ad at `12:00:58`, enters a metro tunnel, and their phone flushes the click event at `12:02:15`. Under Processing Time, that click lands in the wrong billing minute! Under **Event Time**, Flink tracks a **Watermark** (`max_seen_event_time - bounded_out_of_orderness_delay`) to close 1-minute windows accurately, while routing stragglers arriving after the watermark to a Late-Data Side Output that writes an adjustment delta to the OLAP store.',
        ],
      },
      {
        stepNumber: 2,
        title: 'Exact Billing vs Probabilistic Sketches (Hotstar 50M Viewers)',
        durationHint: '8 min',
        instructorNarrative: [
          'For **Ad Billing** (money on the line!): you MUST deduplicate by `click_id` (using RocksDB state in Flink with 24h TTL + exact reconciliation) because even 0.5% error costs millions. For **Live Cricket Concurrent Viewers / Top-K Trending Hashtags**: use **HyperLogLog** (counts 100M uniques in strictly **12 KB RAM** with ~0.81% error!) and **Count-Min Sketch** for Heavy Hitters!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-stream-arch',
        title: 'High-Throughput Stream Aggregation Pipeline',
        caption: 'Dual path: Real-time Flink -> ClickHouse dashboards + Immutable S3 Parquet -> Spark exact reconciliation.',
        mermaid: `flowchart LR
  C[10M Events/sec] --> ING[Edge Ingestion<br/>Protobuf + Batching]
  ING --> K[[Kafka<br/>Partitioned by ad_id]]
  K --> FL[Apache Flink<br/>Event-Time Watermarks + RocksDB Dedup]
  FL --> CH[(ClickHouse / Pinot<br/>Columnar OLAP)]
  K -.->|Raw Archive| S3[(S3 Parquet<br/>Exact Batch Recon)]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Streaming & Analytics',
        l4: 'Inserts every raw click directly into Postgres and runs `SELECT COUNT(*) GROUP BY ad_id`.',
        l5: 'Kafka -> Flink windowed aggregation -> ClickHouse/Pinot, Event-Time Watermarks, separate raw archive.',
        l6: 'Explains Chandy-Lamport Flink checkpoints, handles hot-ad key skew via 2-stage salted pre-aggregation (`ad_id#0..9 -> merge`), and chooses HLL/CMS vs exact billing.',
      },
    ],
    handsOnLab: {
      title: '2-Stage Salted Aggregation for Viral Ad Skew',
      objective: 'Solve Flink task-manager OOM when 1 IPL sponsor ad gets 40% of all clicks.',
      starterPrompt: 'Stage 1: `keyBy(ad_id + "#" + random(0..15))` computes partial 1-minute counts across 16 parallel tasks; Stage 2: `keyBy(ad_id)` sums strictly 16 numbers/min!',
      verificationChecklist: [
        'Eliminates single-partition hot-key bottleneck in Flink',
        'Preserves exact sum mathematically',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'ma-q1',
        question: 'How much memory does a standard HyperLogLog (HLL) data structure require to estimate 50,000,000 unique IPL viewers with ~0.81% standard error?',
        options: ['~500 MB', '~50 MB', '~12 KB (fixed size regardless of cardinality!)', '~4 GB'],
        correctIndex: 2,
        explanation: 'HyperLogLog uses `2^14` 6-bit registers (~12 KB) to estimate cardinalities up to billions with ~0.81% error.',
      },
    ],
    pushbacks: [
      {
        id: 'ma-p1',
        interviewerQuestion: 'An advertiser complains that 10,000 bot clicks from a click-farm charged them INR 5 Lakhs! Where does Fraud Filtering live?',
        whatTripsSde2: 'Saying "we block IPs in Nginx."',
        sde3ModelAnswer: '"Two-tier defense: (1) Real-time inline Flink Fraud Filter drops obvious click floods (>5 clicks/sec per user/IP/fingerprint, missing impression token) BEFORE billing; (2) Offline Spark ML model scans S3 Parquet logs nightly for coordinated botnets and emits automated billing credit memos."',
      },
    ],
  },
  {
    id: 'hld-zanzibar-collab',
    number: 38,
    trackId: 'hld-cases',
    title: 'Google Zanzibar (ReBAC AuthZ) & Collaborative Docs (CRDT vs OT)',
    subtitle: 'Two Staff/L6 signature systems: Planet-scale fine-grained permissions (Zookies preventing the New Enemy Problem) + real-time Google Docs sync.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 40,
    companies: ['Google', 'Atlassian', 'Rippling', 'Uber', 'Figma', 'Notion', 'Stripe'],
    tags: ['Google Zanzibar', 'ReBAC', 'Zookie', 'CRDT', 'OT', 'Collaborative Editing'],
    oneLineTakeaway: 'Zanzibar unifies RBAC & ACLs into relation tuples (`doc:1#viewer@group:eng#member`) with Zookie snapshot tokens defeating stale-cache security leaks; CRDTs beat OT for offline/decentralized multi-user editing.',
    learningObjectives: [
      'Model fine-grained permissions as Zanzibar Relation Tuples (`object#relation@user`)',
      'Explain the **New Enemy Problem** and how Zanzibar **Zookies** (causality snapshot tokens) prevent revoked users from seeing new edits',
      'Compare Operational Transformation (Google Docs central server) vs CRDTs (Figma/Notion/offline-first)',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Google Zanzibar & The "New Enemy" Security Bug',
        durationHint: '10 min',
        instructorNarrative: [
          'Suppose Alice removes Bob from `doc:secret` at `t=10`, and then writes confidential salary numbers into `doc:secret` at `t=11`. If the AuthZ service evaluates Bob\'s permission check using a stale cache snapshot from `t=9`, Bob reads Alice\'s new `t=11` edit! That is the **New Enemy Problem**.',
          'Zanzibar\'s genius fix: Every document edit returns a **Zookie** (an opaque timestamp token `t=11`). The doc stores `last_zookie = t=11`. When Bob requests the doc, the app passes `zookie = t=11` to Zanzibar, forcing Zanzibar to evaluate permissions at snapshot `>= t=11` (guaranteeing Bob\'s `t=10` revocation is honored while STILL allowing safe caching for unchanged docs!).',
        ],
      },
      {
        stepNumber: 2,
        title: 'Collaborative Editing: OT vs CRDT',
        durationHint: '8 min',
        instructorNarrative: [
          '**Operational Transformation (OT)** transforms concurrent character index offsets (`insert(pos=5, "a")`) through a single authoritative central server (Google Docs) — complex transformation matrix, hard to run peer-to-peer/offline. **CRDTs** (Conflict-Free Replicated Data Types like RGA / Yjs / Fractional Indexing) give every character a unique immutable ID so concurrent edits commute mathematically and converge to the identical document state in ANY delivery order — even after hours of offline editing!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-zanzibar-seq',
        title: 'Zanzibar Zookie Preventing the New Enemy Problem',
        caption: 'Zookie enforces causal freshness (`snapshot >= t11`) without disabling caching globally.',
        mermaid: `sequenceDiagram
  participant A as Alice
  participant Doc as Docs Service
  participant Zan as Zanzibar AuthZ
  participant B as Bob (Revoked)
  A->>Zan: Remove Bob from doc:1 (t=10)
  A->>Doc: Write secret text (gets Zookie t=11)
  B->>Doc: GET doc:1
  Doc->>Zan: Check(doc:1, viewer, Bob, zookie >= t=11)
  Zan-->>Doc: DENIED (honors t=10 revocation!)`,
      },
    ],
    depthLadder: [
      {
        dimension: 'AuthZ & Collaboration',
        l4: 'Hardcodes `if (role == ADMIN)` and locks the entire document while 1 user edits.',
        l5: 'ReBAC tuple graph + Leopard index caching; WebSocket OT/CRDT real-time editing with periodic snapshots.',
        l6: 'Explains Zookies defeating New Enemy Problem, Leopard transitive group-membership index, and CRDT tombstone compaction.',
      },
    ],
    handsOnLab: {
      title: 'Model an Enterprise Multi-Tenant Permission Graph in Zanzibar Tuples',
      objective: 'Express Org -> Team -> Folder -> Document inheritance cleanly in 4 tuples.',
      starterPrompt: 'Write tuples: `doc:design#parent@folder:q4`, `folder:q4#viewer@group:sde3#member`, `group:sde3#member@user:aranya` -> `Check(doc:design, viewer, user:aranya) == TRUE`!',
      verificationChecklist: [
        'Supports nested groups and folder inheritance without modifying app code',
        'Understands why deep transitive group checks require the Leopard inverted index',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'zan-q1',
        question: 'What specific security vulnerability does a Zanzibar **Zookie** prevent?',
        options: [
          'SQL injection.',
          'The "New Enemy Problem" — where a user whose access was revoked at t=10 reads new content written at t=11 because AuthZ evaluated a stale cache from t=9.',
          'DDoS attacks.',
          'Weak passwords.',
        ],
        correctIndex: 1,
        explanation: 'Zookies enforce minimum snapshot freshness (`snapshot >= content_write_ts`) so newly written content can never be authorized by a pre-revocation cache entry.',
      },
    ],
    pushbacks: [
      {
        id: 'zan-p1',
        interviewerQuestion: 'In a CRDT collaborative editor, if every deleted character stays as a Tombstone forever, won\'t a 2-year-old Google Doc bloat to 500 MB?',
        whatTripsSde2: 'Saying "just delete tombstones immediately" (breaks concurrent offline merges!).',
        sde3ModelAnswer: '"Run periodic **Checkpoint / Snapshot Compaction**: once all active sessions acknowledge version `V` (or after a 30-day offline horizon, forcing older clients to full-resync), compact the CRDT log into a clean snapshot and garbage-collect tombstones older than `V`."',
      },
    ],
  },
];

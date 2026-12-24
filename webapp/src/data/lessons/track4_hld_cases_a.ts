import type { Lesson } from '../../types/curriculum';

export const TRACK4A_LESSONS: Lesson[] = [
  {
    id: 'hld-url-shortener-snowflake',
    number: 27,
    trackId: 'hld-cases',
    title: 'URL Shortener + Distributed Unique ID Generator (Snowflake)',
    subtitle: 'Your HLD warm-up done at Staff depth: Base62 math, Snowflake 64-bit layout, 301 vs 302 analytics trade-offs, and hot-URL L1 caching.',
    difficulty: 'Foundation',
    estimatedMinutes: 30,
    companies: ['Amazon', 'Flipkart', 'Microsoft', 'Google', 'Swiggy'],
    tags: ['URL Shortener', 'Snowflake ID', 'Base62', '301 vs 302', 'Hot Keys'],
    oneLineTakeaway: 'Avoid MD5 collision loops and DB auto-increment bottlenecks — generate k-sortable 64-bit IDs via Snowflake (or Ticket Ranges) and encode to 7-char Base62.',
    learningObjectives: [
      'Derive capacity math: 7-char Base62 = 62^7 = 3.52 trillion URLs (~110 years at 1,000 writes/sec)',
      'Choose 301 (browser cached, lower server load) vs 302 (hits server every click, enables analytics)',
      'Design Twitter Snowflake 64-bit IDs and handle NTP backward clock drift safely',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Capacity Math & HTTP 301 vs 302 Decision',
        durationHint: '7 min',
        instructorNarrative: [
          'Suppose 100M new URLs/day (~1,150 writes/sec, 3.5k peak) and 100:1 read/write ratio (~115k reads/sec, 350k peak). At 500 bytes/row, 5 years of data = `100M * 365 * 5 * 500B = 91 TB`. A 7-char Base62 code gives `62^7 = 3.52T` unique codes — plenty for 96 years.',
          'Always ask the interviewer: "Do we need click analytics?" If YES -> return **HTTP 302 Found** (or 307) so browsers hit our edge on every click (emitting async click events to Kafka -> ClickHouse). If NO (pure cost minimization) -> return **HTTP 301 Moved Permanently** so browsers cache the redirect locally.',
        ],
      },
      {
        stepNumber: 2,
        title: 'ID Generation: Why Snowflake / Range-Allocator Beats MD5',
        durationHint: '8 min',
        instructorNarrative: [
          'Hashing `MD5(longUrl)` and truncating to 7 chars causes collisions and requires a DB read-before-write check! Instead, assign each URL a globally unique 64-bit integer from a **Snowflake Generator** (`1 sign + 41 timestamp ms + 10 workerId + 12 sequence = 4,096 IDs/ms/worker`) or a **Range Allocator** (each app pod reserves a block of 100k IDs from etcd/Postgres and hands them out in RAM with `AtomicLong`).',
        ],
        callout: {
          type: 'redflag',
          title: 'Snowflake Clock-Skew Trap',
          body: 'If NTP shifts a worker\'s clock backward by 15ms, Snowflake could emit duplicate IDs! Defense: (1) If drift < 5ms, sleep until `lastTimestamp`; (2) If drift >= 5ms, fail-fast / rotate to a spare `workerId` or alert SRE.',
        },
      },
    ],
    diagrams: [
      {
        id: 'hld-url-arch',
        title: 'URL Shortener Read/Write Architecture',
        caption: 'Reads terminate at Edge/L1/Redis cache (~99% hit rate); analytics flow asynchronously via Kafka.',
        mermaid: `flowchart LR
  C[Client] --> LB[L7 API Gateway]
  LB -->|GET /abc1234| R[(Redis + Local L1)]
  R -->|Miss 1%| DB[(Sharded KV / Postgres)]
  LB -->|Async Click| K[[Kafka]] --> CH[(ClickHouse Analytics)]
  LB -->|POST /shorten| W[Write Service + Range/Snowflake ID] --> DB`,
      },
    ],
    depthLadder: [
      {
        dimension: 'ID Gen & Hot Keys',
        l4: 'Uses MD5(url) + single Postgres table.',
        l5: 'Snowflake / Range Allocator -> Base62, 301 vs 302 trade-off, Redis cache + async Kafka analytics.',
        l6: 'Handles NTP clock rollback on Snowflake, defends against predictable sequential ID scraping (Bijective Feistel permutation), and puts viral URLs on CDN/L1 cache.',
      },
    ],
    handsOnLab: {
      title: 'Base62 Encoder + Snowflake Bit-Packing Check',
      objective: 'Verify 64-bit Snowflake layout and Base62 encoding.',
      starterPrompt: 'Compute the max years supported by 41 timestamp bits (`2^41 ms / 86400000 / 365 = 69.7 years`).',
      verificationChecklist: [
        '41 bits = ~69.7 years from custom epoch (e.g., 2025-01-01)',
        '10 worker bits = 1,024 nodes; 12 sequence bits = 4,096 IDs/ms/node',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'url-q1',
        question: 'If a competitor can guess sequential short URLs (`/00001`, `/00002`, `/00003`) to scrape your business volume, how do you keep range-allocator speed while hiding sequence order?',
        options: [
          'Switch back to MD5.',
          'Apply a deterministic 1-to-1 Feistel cipher / XOR + bit-permutation on the integer ID BEFORE Base62 encoding (zero collisions, non-predictable output!).',
          'Add random sleep delays.',
          'Use UUIDv4 (36 chars).',
        ],
        correctIndex: 1,
        explanation: 'A bijective permutation (like a 42-bit Feistel network) maps unique sequential integers 1-to-1 to seemingly random integers with zero collisions and zero extra DB lookups.',
      },
    ],
    pushbacks: [
      {
        id: 'url-p1',
        interviewerQuestion: 'What if a single viral short URL from an IPL ad gets 2M requests/sec? Redis single shard caps at ~100k RPS!',
        whatTripsSde2: 'Saying "add more Redis shards" (still hashes to ONE shard!).',
        sde3ModelAnswer: '"Put immutable short-URL redirects behind CDN edge workers (Cloudflare/CloudFront) + an in-process Caffeine L1 cache (60s TTL) on every API gateway pod. 2M RPS absorbed at the edge without touching Redis or Postgres."',
      },
    ],
  },
  {
    id: 'hld-distributed-rate-limiter',
    number: 28,
    trackId: 'hld-cases',
    title: 'Distributed API Rate Limiter (Stripe / Cloudflare Scale)',
    subtitle: 'Redis Lua atomic scripts, Sliding Window Counter math, sync vs async local batching, and Fail-Open vs Fail-Closed trade-offs.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Stripe', 'Cloudflare', 'Uber', 'Amazon', 'Atlassian', 'Razorpay'],
    tags: ['Rate Limiter', 'Redis Lua', 'Sliding Window', 'Token Bucket', 'Fail-Open'],
    oneLineTakeaway: 'Never do `GET` then `SET` in Redis from app servers (race condition!) — execute Token Bucket or Sliding Window Counter inside ONE atomic Redis Lua script, and use local batch-syncing for >1M RPS.',
    learningObjectives: [
      'Compare Fixed Window (boundary burst bug), Sliding Window Log (high RAM), Sliding Window Counter, and Token Bucket',
      'Write an atomic Redis Lua Token Bucket script eliminating check-then-act races across pods',
      'Architect multi-region / ultra-high-QPS rate limiting using local in-memory quotas + async gossip/batching',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why Redis `GET` + `INCR` Fails & How Lua Fixes It',
        durationHint: '7 min',
        instructorNarrative: [
          'If 20 API Gateway pods read `tokens = 1` from Redis concurrently and each decrements it, all 20 pods allow the request through! Wrapping the read + refill + decrement inside a **Redis Lua script** executes atomically on Redis\'s single-threaded event loop in ~50 microseconds with 1 network round-trip.',
        ],
      },
      {
        stepNumber: 2,
        title: 'Fail-Open vs Fail-Closed & Local Token Batching',
        durationHint: '8 min',
        instructorNarrative: [
          'If Redis goes down: **Payment/Auth endpoints** may Fail-Closed (or fall back to conservative local per-pod limits) to prevent fraud/brute-force; **Public product browse APIs** should **Fail-Open** so a rate-limiter outage never takes down checkout revenue!',
          'For 2M RPS global API gateways, hitting central Redis on every single request adds ~1-2ms latency and saturates NICs. Solution: **Local Token Batching** — each gateway pod leases a batch of `K=50` tokens from Redis in 1 RPC and serves 49 requests locally in nanoseconds (bounded inaccuracy of `<= K * numPods`).',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-rl-arch',
        title: 'API Gateway Distributed Rate Limiter',
        caption: 'Rules pushed from Control Plane; Data Plane executes atomic Lua on sharded Redis with local fallback.',
        mermaid: `flowchart LR
  C[Client] --> GW[Envoy / API Gateway Pod<br/>Local Token Batch + Fallback]
  GW -->|Atomic Lua Script| R[(Sharded Redis Cluster)]
  CP[Config Control Plane] -.->|Push Rules| GW
  GW -->|429 + Retry-After| C`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Atomicity & Resilience',
        l4: 'Uses Fixed Window with separate Redis GET + INCR.',
        l5: 'Atomic Redis Lua Token Bucket / Sliding Window Counter, HTTP 429 + `X-RateLimit-Remaining`/`Retry-After`, Fail-Open fallback.',
        l6: 'Local token-batching for 1M+ RPS, multi-region eventual quota syncing, adaptive concurrency limiting (Little\'s Law / Vegas) instead of static RPS.',
      },
    ],
    handsOnLab: {
      title: 'Atomic Redis Lua Token Bucket Script',
      objective: 'Study the exact Lua script used in production gateways.',
      starterPrompt: 'Inspect how Redis `TIME` inside Lua avoids clock skew between app servers.',
      verificationChecklist: [
        'Uses Redis server `TIME` (not app server wall clock)',
        'Sets `EXPIRE` on the key so idle tenants don\'t leak Redis RAM forever',
      ],
      files: [
        {
          filename: 'token_bucket.lua',
          language: 'bash',
          description: 'Atomic Redis Lua script for distributed Token Bucket.',
          code: `-- KEYS[1] = rate limit key, ARGV[1] = capacity, ARGV[2] = refill_per_sec, ARGV[3] = now_ms
local bucket = redis.call('HMGET', KEYS[1], 'tokens', 'ts')
local tokens = tonumber(bucket[1]) or tonumber(ARGV[1])
local last_ts = tonumber(bucket[2]) or tonumber(ARGV[3])
local elapsed = math.max(0, (tonumber(ARGV[3]) - last_ts) / 1000.0)
tokens = math.min(tonumber(ARGV[1]), tokens + elapsed * tonumber(ARGV[2]))
if tokens >= 1 then
  tokens = tokens - 1
  redis.call('HMSET', KEYS[1], 'tokens', tokens, 'ts', ARGV[3])
  redis.call('EXPIRE', KEYS[1], 120)
  return {1, math.floor(tokens)}
end
return {0, 0}`,
        },
      ],
    },
    quiz: [
      {
        id: 'drl-q1',
        question: 'What is the "Boundary Burst Bug" in a Fixed Window rate limiter (e.g., 100 req/min)?',
        options: [
          'It uses too much RAM.',
          'A client can send 100 requests at 12:00:59 and 100 more at 12:01:01 — pushing 200 requests in 2 seconds (2x the limit!).',
          'It rejects valid traffic at midnight.',
          'Redis cannot store fixed windows.',
        ],
        correctIndex: 1,
        explanation: 'Fixed windows reset cleanly at minute boundaries, allowing 2x burst across the boundary. Sliding Window Counter or Token Bucket fixes this.',
      },
    ],
    pushbacks: [
      {
        id: 'drl-p1',
        interviewerQuestion: 'You return HTTP 429, and aggressive mobile SDKs immediately retry every 10ms, amplifying your gateway load 10x!',
        whatTripsSde2: 'Saying "429 stops them."',
        sde3ModelAnswer: '"Include `Retry-After` header with jitter, enforce exponential backoff in first-party SDKs, and push repeat offenders (malicious bots ignoring 429) down to L4/edge WAF (Cloudflare/Envoy tarpit or TCP drop) so they never even reach L7 Redis."',
      },
    ],
  },
  {
    id: 'hld-dynamo-kv',
    number: 29,
    trackId: 'hld-cases',
    title: 'Distributed Key-Value Store (Amazon Dynamo / Cassandra Architecture)',
    subtitle: 'Consistent hashing, tunable `R + W > N` quorums, Sloppy Quorums + Hinted Handoff, Vector Clocks, and Merkle Tree Anti-Entropy.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 40,
    companies: ['Amazon', 'Google', 'Databricks', 'Rubrik', 'Uber', 'Confluent'],
    tags: ['Dynamo', 'Cassandra', 'Quorum', 'Vector Clocks', 'Merkle Trees', 'Gossip', 'Hinted Handoff'],
    oneLineTakeaway: 'Dynamo sacrifices strict linearizability for "always-writable" availability using leaderless quorums, Hinted Handoff, Vector Clocks, and Merkle Tree repair.',
    learningObjectives: [
      'Trace Coordinator-driven quorum reads/writes (`N=3, W=2, R=2`) across a Consistent Hash Ring',
      'Explain Sloppy Quorums + Hinted Handoff for surviving transient node failures without dropping writes',
      'Resolve concurrent divergent versions using Vector Clocks vs Last-Write-Wins (LWW)',
      'Synchronize diverging replicas efficiently using Read Repair + Merkle Tree Anti-Entropy + Gossip',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Leaderless Architecture & Tunable Quorums',
        durationHint: '8 min',
        instructorNarrative: [
          'Any node on the Consistent Hash Ring can act as **Coordinator** for a request. It hashes `key`, finds the first `N=3` distinct physical nodes clockwise (skipping duplicate vnodes on the same host/AZ for fault-domain diversity!), and sends parallel RPCs. Once `W` nodes ACK, it returns success.',
          'Each node stores its data locally in an **LSM-Tree** (WAL + Memtable + SSTables) for ultra-fast sequential writes.',
        ],
      },
      {
        stepNumber: 2,
        title: 'Failure Detection (Gossip) & Replica Repair (Hinted Handoff + Merkle Trees)',
        durationHint: '10 min',
        instructorNarrative: [
          '1. **Gossip Protocol:** Every second, each node exchanges heartbeat counters with 2–3 random peers (`O(log N)` convergence). No single master failure detector!',
          '2. **Hinted Handoff (Temporary Outage):** If Replica B is down, the Coordinator writes to healthy Node D with a header ("hint: deliver to B when B wakes up").',
          '3. **Merkle Trees (Permanent/Extended Outage):** Comparing 100M keys between Replica A and B over the network is impossible. Both nodes maintain a hash tree (Merkle Tree) over key ranges. They compare the root hash in O(1); if different, they walk down ONLY the mismatched subtree, syncing strictly the divergent keys!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-dynamo-ring',
        title: 'Dynamo Leaderless Quorum Write (N=3, W=2)',
        caption: 'Coordinator fans out to 3 AZ-diverse replicas; returns 200 OK after W=2 ACKs.',
        mermaid: `flowchart LR
  C[Client] --> CO[Coordinator Node]
  CO -->|Write 1 ACK| R1[Replica 1 - AZ-a<br/>LSM-Tree]
  CO -->|Write 2 ACK| R2[Replica 2 - AZ-b<br/>LSM-Tree]
  CO -.->|Write 3 Slow/Down -> Hinted Handoff| R3[Replica 3 - AZ-c]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Distributed Storage',
        l4: 'Says "use Consistent Hashing and replicate 3 times."',
        l5: 'Tunable `N/W/R`, Coordinator routing, Gossip failure detection, Read Repair + Merkle Trees.',
        l6: 'Explains why `W+R>N` does NOT guarantee linearizability under Sloppy Quorums or concurrent failures, contrasts Vector Clocks (Amazon cart merge) vs LWW clock-skew loss.',
      },
    ],
    handsOnLab: {
      title: 'Vector Clock Conflict Detector in Java 17',
      objective: 'Distinguish causally ordered versions (`A < B`) from concurrent conflicts (`A || B`).',
      starterPrompt: 'Implement `compare(Map<String, Integer> v1, Map<String, Integer> v2)` returning `BEFORE`, `AFTER`, `EQUAL`, or `CONCURRENT`.',
      verificationChecklist: [
        '`{N1:1} < {N1:2}` -> strictly BEFORE (safe to overwrite)',
        '`{N1:2, N2:1}` vs `{N1:1, N2:2}` -> CONCURRENT (return both siblings to client or CRDT merge)',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'dyn-q1',
        question: 'Why do Dynamo/Cassandra replicas exchange Merkle Trees during Anti-Entropy synchronization?',
        options: [
          'To encrypt disk data.',
          'To identify the exact subset of keys that diverged between two replicas in O(log N) network messages instead of transferring entire terabyte partitions.',
          'To elect a Raft leader.',
          'To compress JSON payloads.',
        ],
        correctIndex: 1,
        explanation: 'Merkle trees let two nodes compare root hashes first and only drill into mismatched key-range subtrees.',
      },
    ],
    pushbacks: [
      {
        id: 'dyn-p1',
        interviewerQuestion: 'We configured `N=3, W=2, R=2` (`W+R=4 > 3`). Does that guarantee strict linearizability (strong consistency)?',
        whatTripsSde2: 'Saying "Yes! W + R > N proves strong consistency!"',
        sde3ModelAnswer: '"No! Classic L6 trap: (1) Under Sloppy Quorums, writes may land on fallback nodes not in the read set; (2) If a write succeeds on 1 node and fails on the other 2 (returning error to client), that partial write is NOT rolled back, so later reads can flip between old and new values; (3) Concurrent writes can interleave. True linearizability requires Paxos/Raft consensus (e.g., Cassandra LWT / Spanner / etcd)."',
      },
    ],
  },
  {
    id: 'hld-payment-upi-ledger',
    number: 30,
    trackId: 'hld-cases',
    title: 'Payment Gateway & UPI Double-Entry Ledger (Razorpay / PhonePe / Stripe)',
    subtitle: 'India\'s #1 1 Cr+ SDE-3 HLD round: Idempotency keys, immutable Double-Entry Ledger, Outbox + PSP orchestration, and 3-way T+1 Reconciliation.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 45,
    companies: ['Razorpay', 'PhonePe', 'Stripe', 'Amazon', 'Flipkart', 'Cred', 'Swiggy'],
    tags: ['UPI', 'Double-Entry Ledger', 'Idempotency', 'PSP Orchestration', 'Reconciliation', 'RBI'],
    oneLineTakeaway: 'Never store mutable `account.balance = balance - 100` alone — model money as an immutable append-only Double-Entry Ledger where `SUM(debits) == SUM(credits)` is enforced atomically.',
    learningObjectives: [
      'Design an immutable Double-Entry Ledger schema (`ledger_transactions` + `ledger_entries`) with zero lost paise',
      'Eliminate double charges end-to-end (Client Idempotency Key -> Payment State Machine -> PSP Idempotency)',
      'Handle async NPCI/PSP timeouts and webhooks safely without holding DB transactions open during external HTTP calls',
      'Architect T+1 3-Way Reconciliation (Internal Ledger vs PSP/NPCI Settlement File vs Bank Statement)',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Immutable Double-Entry Ledger (The Non-Negotiable Financial Invariant)',
        durationHint: '10 min',
        instructorNarrative: [
          'Every financial movement creates a balanced pair of immutable rows in `ledger_entries` inside ONE ACID Postgres transaction: `DEBIT Customer_Account -10000 paise` and `CREDIT Merchant_Account +10000 paise` (zero-sum!). Never `UPDATE` or `DELETE` a ledger entry — refunds write a NEW compensating journal entry.',
          'CRITICAL RULE: **NEVER hold a PostgreSQL transaction open while making an HTTP call to NPCI / Razorpay / Visa!** Network calls take 200ms–30s and exhaust DB connection pools in seconds. Instead: TX1 writes `PAYMENT_INITIATED` + Outbox -> commit -> call PSP outside TX -> TX2 updates `CAPTURED` + appends Ledger entries on webhook/response.',
        ],
        callout: {
          type: 'company',
          title: 'India Fintech Bar Raiser Signal (Razorpay / PhonePe)',
          body: 'Mention **Smart PSP Routing** (dynamically routing UPI traffic across HDFC/ICICI/Axis/YesBank PSP handles based on real-time sliding-window success rates and latency), **RBI data localization** (all payment data stored strictly in India regions `ap-south-1` / `ap-south-2`), and **3-Way T+1 Reconciliation**!',
        },
      },
      {
        stepNumber: 2,
        title: 'Handling Uncertain Timeouts & 3-Way Reconciliation',
        durationHint: '10 min',
        instructorNarrative: [
          'When a UPI bank call times out at 30 seconds, the payment is **UNKNOWN** — NOT failed! Marking it `FAILED` blindly lets the user retry and get debited twice. Keep it `PENDING_RECON`, poll the bank\'s `CheckTransactionStatus` API with exponential backoff, and reconcile nightly against NPCI\'s settlement CSV/SFTP files to auto-refund or auto-capture any discrepancy.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-upi-arch',
        title: 'UPI Payment Orchestrator & Double-Entry Ledger Flow',
        caption: 'DB transactions never span external PSP calls; Ledger and Outbox commit atomically.',
        mermaid: `flowchart LR
  App[Checkout Client<br/>Idempotency-Key] --> GW[API Gateway]
  GW --> PO[Payment Orchestrator<br/>FSM + Smart PSP Router]
  PO -->|TX1: PENDING| PDB[(Payment DB<br/>India Region)]
  PO -->|Outside TX: Async| PSP[NPCI / Bank PSPs<br/>HDFC / ICICI / Axis]
  PSP -->|HMAC Webhook| WH[Webhook Receiver]
  WH -->|TX2: CAPTURED + Ledger| LDB[(Double-Entry Ledger<br/>SUM = 0)]
  LDB -.->|CDC| K[[Kafka]] --> REC[T+1 3-Way Reconciler]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Correctness & Resilience',
        l4: 'Calls bank API inside a DB transaction; updates `balance = balance - X` directly.',
        l5: 'Idempotency keys, Double-Entry Ledger, DB TX separated from external PSP call, webhook HMAC verification.',
        l6: 'Smart PSP dynamic routing, hot-merchant ledger sharding (sub-accounts to avoid row-lock contention on Amazon/Flipkart merchant account!), 3-way T+1 reconciliation, RBI compliance.',
      },
    ],
    handsOnLab: {
      title: 'Double-Entry Ledger Schema & Hot-Account Sub-Sharding',
      objective: 'Review the exact SQL schema preventing negative balances and hot-merchant lock contention.',
      starterPrompt: 'Think: Flipkart receives 5,000 UPI payments/sec into ONE merchant account. Locking 1 Postgres row 5,000 times/sec will deadlock/timeout! How do you fix it? Split `merchant:flipkart` into 32 sub-accounts (`flipkart#0..31`) and sum them on settlement!',
      verificationChecklist: [
        'Immutable append-only `ledger_entries` with `UNIQUE(idempotency_key)`',
        'Zero external HTTP calls inside `BEGIN ... COMMIT`',
        'Sub-account sharding solves hot-merchant row-lock contention',
      ],
      files: [
        {
          filename: 'double_entry_ledger.sql',
          language: 'sql',
          description: 'Immutable Double-Entry Ledger with idempotency protection.',
          code: `CREATE TABLE ledger_transactions (
  tx_id           UUID PRIMARY KEY,
  idempotency_key VARCHAR(128) UNIQUE NOT NULL,
  reference_id    VARCHAR(64) NOT NULL,
  created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE ledger_entries (
  entry_id        BIGSERIAL PRIMARY KEY,
  tx_id           UUID NOT NULL REFERENCES ledger_transactions(tx_id),
  account_id      VARCHAR(64) NOT NULL, -- e.g., merchant:flipkart#07
  direction       VARCHAR(6) NOT NULL CHECK (direction IN ('DEBIT', 'CREDIT')),
  amount_paise    BIGINT NOT NULL CHECK (amount_paise > 0),
  created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);`,
        },
      ],
    },
    quiz: [
      {
        id: 'payh-q1',
        question: 'Flipkart\'s merchant ledger account receives 3,000 credits/sec during Big Billion Days, causing severe Postgres row-lock contention on `UPDATE accounts SET balance = balance + X`. What is the Staff-level fix?',
        options: [
          'Switch to MongoDB without transactions.',
          'Shard the hot merchant account into `K=32` sub-ledger accounts (`flipkart#0..31`), randomly pick one per payment (32x less lock contention), and aggregate across all 32 buckets during settlement!',
          'Remove all locks.',
          'Reject 90% of payments.',
        ],
        correctIndex: 1,
        explanation: 'Account sub-sharding (salted buckets) is the exact production technique used by Stripe, Razorpay, and Alipay for hot merchant/escrow accounts.',
      },
    ],
    pushbacks: [
      {
        id: 'payh-p1',
        interviewerQuestion: 'NPCI sends the SAME `PAYMENT_CAPTURED` webhook 3 times because of a network glitch. What stops you from crediting the merchant 3 times?',
        whatTripsSde2: 'Checking `if (status != CAPTURED)` without atomic DB uniqueness.',
        sde3ModelAnswer: '"We verify the HMAC-SHA256 webhook signature, then execute `INSERT INTO ledger_transactions(idempotency_key) VALUES (psp_txn_id)` with a UNIQUE constraint inside the same ACID transaction as the ledger entries. Duplicate webhooks #2 and #3 hit the unique constraint (or `ON CONFLICT DO NOTHING`) and return HTTP 200 OK idempotently with zero extra ledger entries."',
      },
    ],
  },
  {
    id: 'hld-ticketmaster',
    number: 31,
    trackId: 'hld-cases',
    title: 'High-Contention Ticket Booking (BookMyShow / Coldplay Flash Sale)',
    subtitle: 'Surviving 10M users hitting 50,000 seats at 12:00:00 PM: Virtual Waiting Room, authoritative DB holds, and SSE live seat maps.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Flipkart', 'Amazon', 'Uber', 'Swiggy', 'BookMyShow', 'Ticketmaster'],
    tags: ['Virtual Waiting Room', 'Seat Locking', 'Flash Sale', 'Optimistic Lock', 'Contention'],
    oneLineTakeaway: 'For Coldplay-scale flash sales (10M users -> 50k seats), database locks alone will melt — put a CDN-backed **Virtual Waiting Room** in front to admit traffic at your DB\'s exact sustainable rate.',
    learningObjectives: [
      'Architect a Virtual Waiting Room (FIFO token queue + signed admission JWT) protecting checkout from 10M-user spikes',
      'Compare Pessimistic Lock (`SELECT FOR UPDATE`), Optimistic Lock (`version`), and Redis Lease + Authoritative DB Conditional Update',
      'Serve live seat availability maps to 500k viewers via CDN + Redis without hammering Postgres',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why the Virtual Waiting Room Is Mandatory at 10M Users',
        durationHint: '7 min',
        instructorNarrative: [
          'When 10M fans refresh BookMyShow at 12:00 PM for 50,000 Coldplay tickets, 99.5% of users CANNOT buy a ticket. Letting 10M users slam the transactional Booking DB melts connection pools in 2 seconds. Instead, route `/event/coldplay` through an Edge **Virtual Waiting Room**: users receive a signed queue position token; a trickle controller admits only e.g. 5,000 users/min into the transactional Booking Zone with a short-lived signed `admission_jwt`!',
        ],
      },
      {
        stepNumber: 2,
        title: 'Authoritative Seat Hold (No Double-Booking Guarantee)',
        durationHint: '8 min',
        instructorNarrative: [
          'Inside the Booking Zone, use ONE conditional atomic SQL update on Postgres (sharded by `event_id` or `show_id`): `UPDATE seats SET status=HELD, user_id=$1, expires_at=NOW()+10m WHERE seat_id IN (...) AND (status=AVAILABLE OR expires_at < NOW())`. Verify `updated_rows == requested_seat_count` inside the transaction — if any seat was already grabbed, ROLLBACK immediately so the user gets all 4 adjacent seats or none!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-tm-arch',
        title: 'Flash-Sale Ticket Booking with Virtual Waiting Room',
        caption: 'Separates high-volume Browse/Queue traffic from strongly-consistent Booking DB.',
        mermaid: `flowchart LR
  U[10M Fans] --> CDN[CDN + Edge Waiting Room<br/>Queue Position + Admission JWT]
  CDN -->|Static Seat Map + SSE| RM[(Redis Seat Map Cache)]
  CDN -->|Admitted 5k/min| BS[Booking Service<br/>Verify Admission JWT]
  BS -->|Atomic Conditional UPDATE| DB[(Postgres Sharded by show_id)]
  BS --> PAY[Payment Orchestrator]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Flash-Sale Resilience',
        l4: 'Sends all users directly to Postgres `SELECT FOR UPDATE`.',
        l5: 'Virtual Waiting Room + Redis cached seat map + atomic Postgres conditional hold + payment expiry.',
        l6: 'Prevents seat-hoarding bots (CAPTCHA + per-user hold cap), handles payment-succeeded-after-hold-expired via auto-refund, and pre-allocates seat blocks for GA standing zones via Redis DECR.',
      },
    ],
    handsOnLab: {
      title: 'Atomic Multi-Seat All-or-Nothing Hold Transaction',
      objective: 'Verify how `ORDER BY seat_id` prevents deadlocks when locking 4 adjacent seats in Postgres.',
      starterPrompt: 'Notice `SELECT ... WHERE seat_id = ANY($1) ORDER BY seat_id ASC FOR UPDATE NOWAIT` fails fast in 1ms instead of piling up blocked DB connections!',
      verificationChecklist: [
        'Sorted lock order eliminates multi-seat deadlocks',
        '`FOR UPDATE NOWAIT` fails fast instead of exhausting DB thread pools under contention',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'tm-q1',
        question: 'Why is `FOR UPDATE NOWAIT` (or conditional `UPDATE`) better than blocking `FOR UPDATE` during a flash sale?',
        options: [
          'It disables ACID.',
          'Blocking locks hold DB connections open while waiting; `NOWAIT` fails immediately in <1ms so the user picks another seat and DB connection pools never exhaust.',
          'It automatically books a random seat.',
          'It bypasses the WAL.',
        ],
        correctIndex: 1,
        explanation: 'Fail-fast concurrency avoids thread-pool and DB-connection starvation during extreme hot-row contention.',
      },
    ],
    pushbacks: [
      {
        id: 'tm-p1',
        interviewerQuestion: 'For General Admission (standing zone with 20,000 identical tickets, no seat numbers), locking 1 `available_count` row in Postgres is still a single-row bottleneck! How do you scale it?',
        whatTripsSde2: 'Sticking to a single counter row.',
        sde3ModelAnswer: '"Split the 20,000 GA inventory across 20 sub-buckets of 1,000 tickets each (or Redis Lua `DECR` per bucket with async DB persistence + strict cap). Contention drops 20x with zero overselling."',
      },
    ],
  },
  {
    id: 'hld-uber-geo',
    number: 32,
    trackId: 'hld-cases',
    title: 'Uber / Swiggy Instamart Geospatial Dispatch & Live Tracking',
    subtitle: '500k driver GPS pings/sec: H3 Hexagons vs Geohash vs QuadTree, in-memory location index, and atomic dispatch matching.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 40,
    companies: ['Uber', 'Swiggy', 'Zomato', 'Ola', 'Google', 'Amazon'],
    tags: ['Uber H3', 'Geohash', 'QuadTree', 'Location Ingestion', 'ETA', 'Dispatch'],
    oneLineTakeaway: 'Never write 500k GPS pings/sec to a B+Tree SQL DB — ingest ephemeral driver locations into an in-memory spatial index (Uber H3 hexagons) sharded by city/region!',
    learningObjectives: [
      'Compare Geohash (boundary distortion), QuadTree (adaptive density), and Uber H3 Hexagons (uniform neighbor distance)',
      'Size 1M active drivers pinging every 4s = 250k writes/sec into RAM (not Postgres!)',
      'Design the Ride Dispatch state machine, ETA routing graph, and Surge Pricing aggregation',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Why Uber Replaced Geohash with H3 Hexagons',
        durationHint: '8 min',
        instructorNarrative: [
          'Squares (Geohash / S2) have 4 edge neighbors at distance `d` and 4 diagonal corner neighbors at distance `1.414 * d`, plus ugly prefix boundary cliffs (two points 5 meters apart across the equator/prime meridian share ZERO Geohash prefix!). **Uber H3 Hexagons** have 6 equidistant neighbors at every resolution (e.g., Resolution 8 ≈ 0.7 km^2), making k-ring radius searches (`kRing(riderCell, 1)`) and city-wide surge heatmaps clean and uniform!',
        ],
      },
      {
        stepNumber: 2,
        title: 'Location Ingestion (250k Writes/sec) vs Trip Storage (ACID)',
        durationHint: '8 min',
        instructorNarrative: [
          'Separate two radically different workloads: (1) **Ephemeral Location Index** (`250k writes/sec`, 10s staleness ok -> in-memory sharded by `city_id` / Redis Geo / custom Go/Java H3 memory grid with 30s TTL; async stream to Kafka for ML/billing audit); (2) **Trip State Machine** (`2k writes/sec`, strict ACID -> sharded Postgres/MySQL keyed by `trip_id` + `city_id`).',
        ],
      },
    ],
    diagrams: [
      {
        id: 'hld-uber-arch',
        title: 'Geospatial Ingestion & Ride Matching Architecture',
        caption: 'High-frequency GPS updates stay in RAM/H3; durable Trip transitions commit to ACID DB.',
        mermaid: `flowchart LR
  D[1M Drivers<br/>GPS every 4s] -->|250k/s| LOC[Location Ingestion<br/>Sharded by City]
  LOC --> H3[(In-Memory H3 Grid<br/>cell -> Set of Drivers)]
  LOC -.->|Async History| K[[Kafka -> Iceberg]]
  R[Rider Request] --> DISP[Dispatch Service]
  DISP -->|kRing Query| H3
  DISP -->|ETA Rank| ETA[Routing / OSRM Engine]
  DISP -->|Atomic Match| TRIP[(Trips ACID DB)]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Geospatial & Scale',
        l4: 'Stores driver lat/lng in Postgres and runs `WHERE SQRT(dx^2 + dy^2) < 5km` full table scan.',
        l5: 'H3/Geohash in-memory spatial index sharded by city, separate ephemeral GPS vs ACID Trip DB, ETA ranking.',
        l6: 'Handles driver GPS jitter (Kalman filter / map-matching to road segments), batched global matching (Uber Marketplace optimization vs greedy nearest-driver), and city-level cell isolation.',
      },
    ],
    handsOnLab: {
      title: 'Capacity Math: RAM Needed for 1M Active Drivers',
      objective: 'Prove that 1M active drivers fit easily in a single machine\'s RAM (~100 MB), so sharding is for QPS & fault isolation, not memory!',
      starterPrompt: 'Calculate: `1,000,000 drivers * (8B driverId + 16B lat/lng + 8B h3Cell + 8B timestamp + 60B overhead) = ~100 MB RAM`!',
      verificationChecklist: [
        'Total active driver state is only ~100 MB — fits entirely in RAM',
        'Sharding by `city_id` provides fault isolation (Bengaluru outage never affects Mumbai)',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'ub-q1',
        question: 'Why does Uber shard its Dispatch & Location services by `city_id` (Cell-Based Architecture) instead of globally hashing by `driver_id`?',
        options: [
          'UUIDs don\'t work globally.',
          'Geospatial queries are 100% city-local (zero cross-city scatter-gather!), and a failure/surge in Delhi never blasts Bengaluru or London.',
          'Postgres requires city names.',
          'H3 only works in one city.',
        ],
        correctIndex: 1,
        explanation: 'City-level sharding gives both data locality (all nearby drivers live on the same shard) and clean fault isolation.',
      },
    ],
    pushbacks: [
      {
        id: 'ub-p1',
        interviewerQuestion: 'Nearest Euclidean driver is 200 meters away — on the OPPOSITE side of a divided expressway requiring a 4 km U-turn! How do you fix that?',
        whatTripsSde2: 'Saying "just use Haversine distance."',
        sde3ModelAnswer: '"Two-stage ranking! Stage 1: Fast H3 k-ring spatial filter narrows 100,000 city drivers down to the top 15–20 candidates in <1ms. Stage 2: Call our Routing/ETA Engine (Contraction Hierarchies / OSRM over the directed road graph with live traffic speeds) ONLY on those 20 candidates to rank by actual driving ETA."',
      },
    ],
  },
];

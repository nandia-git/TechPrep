import type { LessonEnrichment } from './enrich_lld';

export const STORAGE_AI_ENRICHMENTS: Record<string, LessonEnrichment> = {
  // TRACK 5: CLOUD STORAGE, FILE SYNC & GLOBAL EDGE (Lessons 39-41)
  'cloud-amazon-s3': {
    extraSteps: [
      {
        stepNumber: 4,
        title: 'Garbage Collection, Prefix Auto-Splitting & Lifecycle Tiering',
        instructorNarrative: [
          'When a customer calls `DELETE s3://bucket/photo.jpg`, S3 NEVER synchronously overwrites 12 erasure-coded disk shards! Instead, it writes an atomic **Delete Marker** in the Metadata Store (returning `204 No Content` in <10ms) and lets asynchronous **Compaction / Garbage Collection** reclaim orphaned extents from Storage Nodes when a shard\'s live-data ratio drops below 60% — avoiding random disk fragmentation!',
          'Similarly, S3 handles hot key prefixes (e.g., `logs/2026-12-25/...`) via **Automatic Partition Splitting** in the Metadata Store (splitting range partitions once a prefix sustains >3,500 PUT/s or >5,500 GET/s) and seamlessly moves cold objects to Glacier via background **Lifecycle Policy Workers**.',
        ],
        bulletPoints: [
          'Data-plane durability FIRST (`RS(8,4)` across 3+ AZs) -> Metadata-plane linearization pointer commit SECOND gives strong read-after-write consistency.',
          'Deletes are metadata-only tombstones; physical disk space is reclaimed lazily by background Extent Compaction.',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-stai-1',
        title: 'S3 Multipart Upload & Strong Consistency Linearization Sequence',
        caption: 'Data chunks land durably on Storage Nodes before Metadata Store atomically publishes the new object version.',
        mermaid: `sequenceDiagram
  participant Client
  participant Front as S3 API Frontend
  participant Meta as Metadata Partition (Paxos/Raft)
  participant Data as Erasure-Coded Storage Nodes (3 AZs)

  Client->>Front: InitiateMultipartUpload(bucket, key)
  Front->>Meta: Create pending uploadId
  Meta-->>Client: uploadId
  par Upload Parts in Parallel
    Client->>Front: UploadPart(1..N, SHA-256)
    Front->>Data: Write RS(8,4) shards across 3 AZs + verify checksum
    Data-->>Front: Durable ACK (quorum of shards)
    Front-->>Client: ETag_i
  end
  Client->>Front: CompleteMultipartUpload(uploadId, [ETags])
  Front->>Meta: Atomic Compare-And-Swap: publish version -> [extent_ids]
  Meta-->>Client: 200 OK (Strong Read-After-Write Linearization Point!)`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Consistency & Linearization', l4: 'Writes metadata first, then streams bytes to disk (corrupt partial reads!)', l5: 'Writes durable data chunks FIRST, then commits atomic metadata pointer SECOND', l6: 'Paxos/Raft-backed Metadata Partitions + conditional writes (`If-None-Match: *`) + versioned snapshots' },
      { dimension: 'Durability & Bit-Rot', l4: '3x replication inside 1 datacenter (high cost, AZ-loss vulnerability)', l5: 'Reed-Solomon Erasure Coding `RS(8,4)` across >=3 AZs (1.5x overhead, survives 4 shard failures)', l6: 'End-to-end CRC64/SHA-256 checksums + continuous background Bit-Rot Scrubbing + proactive disk-failure re-replication' },
    ],
    extraLabFiles: [
      {
        filename: 's3_metadata_schema.sql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- S3 Metadata Plane (Range-Partitioned by (bucket_id, object_key) for fast ListObjects prefix scans!)
CREATE TABLE object_versions (
  bucket_id      BIGINT NOT NULL,
  object_key     TEXT NOT NULL,
  version_id     UUID NOT NULL,          -- Monotonic UUIDv7 for latest-first ordering
  is_delete_mark BOOLEAN NOT NULL DEFAULT FALSE,
  size_bytes     BIGINT NOT NULL,
  etag_sha256    CHAR(64) NOT NULL,
  storage_class  VARCHAR(24) NOT NULL,   -- STANDARD, IA, GLACIER
  extent_manifest JSONB NOT NULL,        -- [{chunk_idx, extent_id, az_shards: [s1..s12], crc64}]
  created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (bucket_id, object_key, version_id)
);

-- Strong Read-After-Write Invariant:
-- Row is ONLY inserted AFTER RS(8,4) shards are fsync'd across 3 AZs!`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-39-extra-1',
        question: 'In Amazon S3, why MUST the Data Plane durably persist all Erasure-Coded shards BEFORE the Metadata Plane commits the new `(bucket, key) -> extent_ids` pointer?',
        options: [
          'Because the metadata commit is the atomic linearization point; publishing metadata before data is durable would expose corrupt/missing objects to concurrent `GET` readers',
          'Because S3 Metadata servers cannot accept requests until midnight',
          'Because Erasure Coding only works on empty metadata tables',
          'To increase storage cost from 1.5x to 3x',
        ],
        correctIndex: 0,
        explanation: 'Data-first, Metadata-second guarantees that any reader observing the new version in Metadata is guaranteed to find durable, checksummed bytes on Storage Nodes.',
      },
      {
        id: 'q-39-extra-2',
        question: 'How does S3 prevent silent hard-drive **bit-rot** from destroying cold objects that nobody reads for 5 years?',
        options: [
          'Continuous background **Scrubber Daemons** read every shard, verify its CRC64/SHA-256 checksum, and immediately reconstruct corrupted shards from healthy Reed-Solomon parity shards',
          'It deletes objects not read for 1 year',
          'It keeps all petabytes in DRAM',
          'It asks customers to re-upload files every month',
        ],
        correctIndex: 0,
        explanation: 'Without proactive scrubbing, latent sector errors accumulate across multiple drives until >`m` shards fail simultaneously and data is lost forever.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-39-2',
        interviewerQuestion: 'A customer uploads 500 million tiny 4 KB IoT JSON files into S3. Storing each 4 KB file as 12 separate Erasure-Coded shards on spinning disks wastes massive IOPS and seeks. How does S3 handle tiny objects?',
        whatTripsSde2: 'Saying "erasure-code every 4 KB file individually into twelve 500-byte disk files."',
        sde3ModelAnswer: '**Append-Only Extent Packing (Log-Structured Storage)!** S3 packs thousands of tiny 4 KB objects sequentially into large immutable **64 MB–256 MB Extents** (recording `(extent_id, byte_offset, length)` in Metadata), and then Erasure-Codes the entire 64 MB Extent cleanly across 3 AZs — turning random tiny writes into sequential I/O with zero seek amplification!',
        mutationTwist: 'How does S3 support **Conditional Writes (`If-None-Match: *`)** so distributed data lakes (Apache Iceberg / Delta Lake) can commit atomic table snapshots without ZooKeeper?',
      },
    ],
  },
  'cloud-dropbox-sync': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Conflict Resolution, Offline Sync & Presigned Direct-to-S3 Chunk Uploads',
        instructorNarrative: [
          'Never stream 5 GB video chunks through your Java/Go Sync API servers — you will burn 2x egress bandwidth and melt app memory! Instead, the Sync API validates auth + returns **Presigned S3 PUT URLs** for ONLY the missing content-addressed chunk hashes (`SHA-256`), letting the desktop client upload chunks directly to S3 in parallel!',
          'When Laptop A (offline on a flight) and Laptop B both edit `report.docx` from `v4`, Laptop B commits `v5` first (`UPDATE files SET version = 5 WHERE file_id = $1 AND version = 4`). When Laptop A reconnects and tries `WHERE version = 4`, the OCC conditional update affects 0 rows! Dropbox **never** silently overwrites — it saves Laptop A\'s upload as `report (Laptop A\'s conflicted copy).docx` so zero user work is ever lost!',
        ],
        bulletPoints: [
          'Content-Defined Chunking (Rabin Fingerprint / FastCDC) defeats the **Byte-Shift Problem** where inserting 1 byte at the start of a 1 GB file invalidates every fixed-size 4 MB chunk.',
          'Chunk-level deduplication (`chunk_hash -> s3_key`) + OCC versioned metadata commits + conflict-copy creation preserve 100% of user edits.',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-stai-2',
        title: 'Dropbox Delta-Sync & Missing-Chunk Deduplication Sequence',
        caption: 'Client computes FastCDC chunk hashes -> Server checks which hashes exist -> Client uploads ONLY delta chunks directly to S3.',
        mermaid: `sequenceDiagram
  participant Client as Desktop Sync Client
  participant SyncAPI as Sync Metadata API
  participant MetaDB as Sharded Metadata DB
  participant S3 as Object Store (Chunks)
  participant Notify as Long-Poll / SSE Notifier

  Client->>Client: FastCDC Chunking -> [H1, H2_new, H3]
  Client->>SyncAPI: POST /sync/prepare (fileId, baseVer=4, [H1, H2_new, H3])
  SyncAPI->>MetaDB: Lookup existing chunk hashes
  MetaDB-->>SyncAPI: Missing = [H2_new]
  SyncAPI-->>Client: Presigned S3 PUT URL for H2_new only!
  Client->>S3: PUT chunk H2_new (direct upload)
  Client->>SyncAPI: POST /sync/commit (fileId, baseVer=4 -> 5, manifest)
  SyncAPI->>MetaDB: UPDATE files SET ver=5 WHERE id=fileId AND ver=4
  SyncAPI->>Notify: Push delta cursor to user's other devices`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Chunking & Deduplication', l4: 'Re-uploads entire 1 GB file on every 1-line edit', l5: 'Fixed 4 MB chunks (breaks on 1-byte insert at offset 0!)', l6: 'Content-Defined Chunking (Rabin Fingerprint / FastCDC) + SHA-256 content-addressed dedup' },
      { dimension: 'Conflict & Offline Sync', l4: 'Last-Write-Wins overwrites offline laptop\'s edits silently', l5: 'OCC version check (`WHERE version = base_ver`) + create Conflicted Copy on mismatch', l6: 'Per-device sync cursor (`rev_cursor`) + long-poll/SSE delta feed + LAN peer-to-peer sync' },
    ],
    extraLabFiles: [
      {
        filename: 'dropbox_sync_schema.sql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- File Metadata & Content-Addressed Chunk Deduplication Schema
CREATE TABLE files (
  file_id        UUID PRIMARY KEY,
  namespace_id   BIGINT NOT NULL,       -- Shared folder / workspace shard key
  path           TEXT NOT NULL,
  version        BIGINT NOT NULL DEFAULT 1,
  chunk_hashes   CHAR(64)[] NOT NULL,   -- Ordered SHA-256 list from FastCDC
  updated_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (namespace_id, path)
);

CREATE TABLE chunks (
  sha256_hash    CHAR(64) PRIMARY KEY,  -- Content-addressed global/tenant dedup!
  s3_extent_key  TEXT NOT NULL,
  size_bytes     INT NOT NULL,
  ref_count      BIGINT NOT NULL DEFAULT 1
);`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-40-extra-1',
        question: 'Why does **Content-Defined Chunking (Rabin Fingerprint / FastCDC)** crush fixed-size 4 MB chunking when a user inserts 10 bytes at the beginning of a 500 MB file?',
        options: [
          'Fixed-size chunking shifts every single chunk boundary by 10 bytes, forcing all 125 chunks to re-upload; CDC places boundaries on content hash patterns so only chunk #1 changes!',
          'Because fixed-size chunks cannot be hashed with SHA-256',
          'Because CDC compresses 500 MB into 10 bytes',
          'Because S3 rejects 4 MB uploads',
        ],
        correctIndex: 0,
        explanation: 'CDC achieves true byte-insertion-resilient delta sync by anchoring chunk boundaries to rolling hash matches rather than fixed byte offsets.',
      },
      {
        id: 'q-40-extra-2',
        question: 'Why is cross-tenant global deduplication (`if hash exists anywhere across ALL customers, skip upload`) a known security vulnerability?',
        options: [
          '**Side-Channel Confirmation Attack**: an attacker can test whether another company owns a specific confidential file by hashing it and observing whether the server skips uploading it; scope dedup per-tenant or use Convergent/Proof-of-Ownership protocols',
          'Because SHA-256 collides every 100 files',
          'Because S3 forbids duplicate hashes',
          'Because it increases upload bandwidth',
        ],
        correctIndex: 0,
        explanation: 'Scoping deduplication per-tenant/workspace (or requiring proof-of-ownership) prevents cross-customer information leakage.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-40-2',
        interviewerQuestion: 'A user deletes a 10 GB folder, and simultaneously another user uploads a file sharing 50 of those exact chunk hashes. How do you prevent Garbage Collection from deleting chunks still referenced by the new upload?',
        whatTripsSde2: 'Saying "decrement `ref_count` and delete from S3 immediately when `ref_count == 0`."',
        sde3ModelAnswer: 'Never delete S3 chunks synchronously! Use a **Grace-Period Mark-and-Sweep GC**: mark zero-ref chunks with `unreferenced_since = NOW()`, wait a safe grace window (e.g., 7 days, also supporting Trash restore!), and verify `unreferenced_since` is still set (no concurrent resurrection) before issuing the S3 Delete.',
        mutationTwist: 'How do you sync a shared folder with 200,000 tiny source-code files (`node_modules`) without hammering the Metadata DB with 200k separate HTTP commits?',
      },
    ],
  },
  'cloud-cdn-streaming': {
    extraSteps: [
      {
        stepNumber: 3,
        title: 'Hotstar IPL 50M Concurrent Live Streaming: HLS/DASH, Origin Shield & Instant Purge',
        instructorNarrative: [
          'During an India vs Pakistan World Cup final on JioHotstar (50M concurrent viewers!), a single video stream is split into **2-second / 4-second immutable `.ts` / `.m4s` HLS/DASH segments** across multiple bitrates (360p, 720p, 1080p, 4K) so clients run **Adaptive Bitrate (ABR)** seamlessly on fluctuating 4G.',
          'Without an **Origin Shield** (mid-tier regional cache), 200 global Edge PoPs all experiencing a cache miss on segment `#8421` simultaneously hammer the origin with 200 concurrent fetches (or millions if uncollapsed!). With **Request Collapsing (Single-Flight)** at Edge + Origin Shield, 50,000,000 viewers generate **exactly ONE fetch** to Origin per 2-second segment!',
        ],
        bulletPoints: [
          'Anycast BGP routes users to the topologically nearest Edge PoP automatically.',
          'Request Collapsing + Origin Shield turns 50M concurrent live-stream viewers into 1 origin fetch per segment.',
          'For instant global cache invalidation (<5s), prefer **versioned immutable URLs** (`app.a9f3c.js`) over expensive global purge broadcasts whenever possible.',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-stai-3',
        title: 'Global CDN Cache Miss, Request Collapsing & Origin Shield Flow',
        caption: '100k viewers miss simultaneously -> Edge PoP collapses to 1 request -> Origin Shield collapses across PoPs -> 1 S3 fetch.',
        mermaid: `sequenceDiagram
  participant Viewers as 100k Viewers (Mumbai)
  participant Edge as Mumbai Edge PoP (Anycast)
  participant Shield as Regional Origin Shield
  participant Origin as S3 / Media Packager

  Viewers->>Edge: 100,000x GET /ipl/seg_8421.m4s
  Note over Edge: Request Collapsing (Single-Flight)<br/>99,999 requests wait on 1 in-flight fetch
  Edge->>Shield: 1x GET /ipl/seg_8421.m4s
  Note over Shield: Collapses misses from Delhi, BLR, Chennai PoPs
  Shield->>Origin: 1x GET /ipl/seg_8421.m4s
  Origin-->>Shield: 200 OK (Cache-Control: public, max-age=31536000, immutable)
  Shield-->>Edge: Stream segment (chunked)
  Edge-->>Viewers: Fan out 100,000 responses from Edge RAM/NVMe`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Origin Protection', l4: 'Edge PoPs fetch directly from origin on every miss', l5: 'Request Collapsing (Single-Flight) at Edge + Tiered Origin Shield', l6: 'Multi-CDN steering (Cloudflare + Akamai + Fastly) + LL-HLS (Low-Latency CMAF chunks <3s glass-to-glass)' },
      { dimension: 'Video Ingestion & ABR', l4: 'Uploads 1 raw MP4 file and streams directly from S3', l5: 'DAG Transcoding pipeline (split into GOPs -> parallel H.264/AV1/VP9 encode -> HLS/DASH manifests)', l6: 'Per-title encoding ladder (Netflix) + DRM Widevine/FairPlay + server-side dynamic ad insertion (SSAI)' },
    ],
    extraLabFiles: [
      {
        filename: 'cdn_edge_headers.conf',
        language: 'nginx',
        description: 'Production Edge CDN Cache-Control & Request-Collapsing config',
        code: `# Immutable HLS Video Segments: cache forever at Edge & Origin Shield!
location ~* \.(m4s|ts)$ {
  add_header Cache-Control "public, max-age=31536000, immutable";
  proxy_cache_lock on;               # Request Collapsing (Single-Flight) on cache miss!
  proxy_cache_lock_timeout 5s;
  proxy_cache_use_stale updating error timeout http_500 http_502;
}

# Live HLS Playlist Manifest (.m3u8): short TTL + stale-while-revalidate so live edge stays fresh!
location ~* \.m3u8$ {
  add_header Cache-Control "public, max-age=1, stale-while-revalidate=2";
  proxy_cache_lock on;
}`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-41-extra-1',
        question: 'Why does a live HLS stream set `Cache-Control: max-age=31536000, immutable` on `.m4s` video segments, but `max-age=1` on the `.m3u8` playlist manifest?',
        options: [
          'Each `.m4s` segment is immutable once encoded (safe to cache forever), while the `.m3u8` manifest updates every 2 seconds to append the newest live segment URL',
          'Because `.m3u8` files are 10 GB large',
          'Because browsers cannot cache `.m4s` files',
          'To force Origin Shield misses on every video frame',
        ],
        correctIndex: 0,
        explanation: 'Separating short-TTL mutable manifests from immutable forever-cached media segments is the core trick behind 50M-viewer live streaming.',
      },
      {
        id: 'q-41-extra-2',
        question: 'What exact failure does **Request Collapsing (`proxy_cache_lock on`)** prevent at a CDN Edge PoP?',
        options: [
          'Cache Stampede (Thundering Herd) — collapsing 100,000 simultaneous misses for the same hot URL into a SINGLE upstream fetch to Origin Shield',
          'BGP route hijacking',
          'Video transcoding bit-rot',
          'Client-side TLS handshake failure',
        ],
        correctIndex: 0,
        explanation: 'Without request collapsing, a single cold live-video segment arriving at a PoP sends thousands of duplicate fetches upstream simultaneously.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-41-2',
        interviewerQuestion: 'During the last over of the IPL Final, one of your CDN providers (say Fastly) suffers a major PoP outage in Mumbai. How do you keep 50M viewers watching without interruption?',
        whatTripsSde2: 'Saying "manually update DNS CNAME records in Route53."',
        sde3ModelAnswer: 'Use **Active Multi-CDN Steering**: embed a lightweight client telemetry SDK reporting real-time rebuffer ratio & startup latency per ISP+city to a **Control Plane**, which dynamically re-weights CDN URLs inside the `.m3u8` manifest (or DNS/HTTP-redirect steering) within 10 seconds — automatically shifting Mumbai Jio/Airtel viewers to Akamai/CloudFront with zero manual intervention!',
        mutationTwist: 'How do you inject personalized regional ads (SSAI) into a 50M-viewer live stream without breaking CDN segment cacheability?',
      },
    ],
  },

  // TRACK 6: AI / LLM & ML SYSTEM DESIGN (Lessons 42-45)
  'ai-llm-inference': {
    extraSteps: [
      {
        stepNumber: 4,
        title: 'Disaggregated Prefill/Decode, Prefix Caching & Token-Aware Rate Limiting',
        instructorNarrative: [
          'Notice a fundamental hardware tension in LLM serving: **Prefill** (processing a 16k-token prompt) is **compute-bound** (saturates H100 Tensor Cores), while **Decode** (generating 1 token at a time) is **HBM memory-bandwidth-bound** (3.35 TB/s!). Mixing long prefills and decodes on the same GPU causes **TTFT vs ITL interference** (a new 32k-token prompt freezes token streaming for every other user on that GPU!).',
          'L6+ architectures solve this via **Chunked Prefill** (slicing big prompts into 512-token chunks interleaved with decodes) or **Disaggregated Prefill/Decode Pools** (dedicated Prefill GPUs transfer KV-cache pages over NVLink/RDMA InfiniBand to dedicated Decode GPUs). Add **Automatic Prefix Caching (RadixAttention)** so shared 4k-token system prompts are computed ONCE and reused across all requests, and enforce **Token-Per-Minute (TPM) Rate Limiting** with pre-estimation + post-generation token reconciliation!',
        ],
        bulletPoints: [
          'Separate **TTFT** (Time-To-First-Token, prefill compute-bound) from **ITL / TPOT** (Inter-Token Latency, decode HBM-bandwidth-bound).',
          'PagedAttention (vLLM) eliminates 60–80% KV-cache VRAM fragmentation via virtual 16-token KV blocks.',
          'Always account for **independent Weight vs KV-Cache precisions** (e.g., INT4 AWQ weights still use FP16 or FP8 KV-cache!) and power-of-2 Tensor Parallelism.',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-stai-4',
        title: 'vLLM Continuous Batching & SSE Token Streaming Sequence',
        caption: 'Token-aware Gateway -> Semantic/Prefix-Affinity Router -> vLLM Scheduler (PagedAttention) -> SSE Token Stream.',
        mermaid: `sequenceDiagram
  participant User
  participant GW as AI Gateway (TPM Limiter)
  participant Router as Prefix-Aware Router
  participant vLLM as vLLM Worker (H100 TP=4)

  User->>GW: POST /v1/chat/completions (stream=true)
  GW->>GW: Estimate input+max_output tokens -> Reserve TPM quota
  GW->>Router: Route by hash(system_prompt_prefix) for KV hit!
  Router->>vLLM: Enqueue request
  vLLM->>vLLM: Prefix Cache Hit (skip 4k system prompt!) + Prefill delta
  loop Continuous Batching Decode Loop
    vLLM-->>User: SSE chunk: data: {"delta": "token_i"}
  end
  vLLM->>GW: Emit actual_tokens_used -> Reconcile TPM & Billing`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Batching & Memory', l4: 'Static batching (pads to longest sequence, wastes 70% GPU!)', l5: 'Continuous (iteration-level) batching + vLLM PagedAttention', l6: 'Chunked Prefill / Disaggregated Prefill-Decode + RadixAttention Prefix Caching + Speculative Decoding' },
      { dimension: 'Routing & Rate Limiting', l4: 'Round-robin LB + simple Requests-Per-Minute (RPM) limit', l5: 'Prefix-hash affinity routing (maximizes KV cache hits) + Token-Per-Minute (TPM) reserve-and-reconcile', l6: 'Queue-depth + KV-pressure-aware routing + Speculative draft model + multi-tier graceful fallback (70B -> 8B)' },
    ],
    extraLabFiles: [
      {
        filename: 'vllm_prod_serving.yaml',
        language: 'yaml',
        description: 'Production vLLM serving manifest for 4x H100',
        code: `# Production vLLM Serving Spec for Llama-3 70B on 4x H100 (80GB)
# Weights (FP8 = 70GB) + KV-Cache headroom (~210GB across 4 GPUs)
command:
  - python3
  - -m
  - vllm.entrypoints.openai.api_server
  - --model=meta-llama/Meta-Llama-3-70B-Instruct
  - --tensor-parallel-size=4           # Power-of-2 matching 8 GQA KV heads!
  - --quantization=fp8
  - --kv-cache-dtype=fp8               # Independent KV precision (2x batch capacity)
  - --enable-prefix-caching            # Reuse shared system prompt KV blocks!
  - --enable-chunked-prefill           # Prevent long prompts stalling decode ITL!
  - --max-num-batched-tokens=8192
  - --gpu-memory-utilization=0.90`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-42-extra-1',
        question: 'Why does **Prefix-Aware Routing** (routing requests sharing the same system prompt / repo context to the same vLLM replica) dramatically reduce TTFT and GPU cost?',
        options: [
          'It maximizes **KV-Cache Prefix Hits** in GPU VRAM/host RAM, skipping redundant O(N^2) prefill computation for the shared prefix tokens',
          'Because GPUs can only process one user ID',
          'Because SSE cannot traverse load balancers',
          'Because it disables PagedAttention',
        ],
        correctIndex: 0,
        explanation: 'Round-robin routing destroys prefix cache locality across replicas; prefix-hash consistent routing (with load-aware overflow) cuts prefill compute by 3x–10x.',
      },
      {
        id: 'q-42-extra-2',
        question: 'Why is the LLM **Decode** phase (generating tokens one-by-one) limited by GPU **HBM Memory Bandwidth** (3.35 TB/s) rather than Compute FLOPs?',
        options: [
          'Generating 1 token requires reading ALL model weights (e.g., 140 GB) + KV-cache from HBM into SRAM for very few arithmetic ops (low arithmetic intensity); batching amortizes weight reads across users',
          'Because Decode runs on CPU instead of GPU',
          'Because Attention only uses integer addition',
          'Because weights are fetched from S3 on every token',
        ],
        correctIndex: 0,
        explanation: 'Batching lets a single HBM weight load compute next tokens for 32–128 users simultaneously, turning memory-bound decode into high-throughput serving.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-42-2',
        interviewerQuestion: 'Your Llama-3 70B cluster has 80ms inter-token latency, which feels sluggish for real-time code autocomplete. How do you cut decode latency 2x–3x WITHOUT degrading output quality?',
        whatTripsSde2: 'Saying "quantize to INT2" (destroys code quality!) or "switch to an 8B model."',
        sde3ModelAnswer: 'Use **Speculative Decoding**! Run a tiny fast draft model (e.g., Llama-3 1B/8B or Medusa/EAGLE draft heads) to propose `K=5` tokens cheaply, then let the 70B target model **verify all 5 tokens in ONE parallel forward pass** (since verification is compute-bound, not memory-bound!). Mathematically preserves the **exact** 70B output distribution while delivering 2x–3x faster token generation!',
        mutationTwist: 'When does Speculative Decoding STOP helping (hint: high batch size where GPUs are already compute-saturated)?',
      },
    ],
  },
  'ai-enterprise-rag': {
    extraSteps: [
      {
        stepNumber: 4,
        title: 'Document Ingestion Pipeline, Security ACL Pre-Filtering & RAG Evaluation',
        instructorNarrative: [
          'In an Enterprise RAG system (Atlassian Rovo / Glean / Slack AI), **Security Leakage** is a P0 blocker: if an intern asks "What is the CEO\'s compensation?", post-filtering top-10 vector results after ANN search either leaks snippets OR returns 0 results because all top-10 hits belonged to restricted HR docs! You MUST enforce **ACL Pre-Filtering** (passing `user_groups` bitset/metadata filter *inside* the HNSW/OpenSearch traversal) AND sync ACL revocations in <5s via CDC.',
          'Never deploy RAG without an automated **Evaluation Harness**: track **Retrieval Recall@K / MRR** separately from **Generation Faithfulness & Groundedness** (LLM-as-a-Judge checking every claim against cited chunk IDs) so you know whether a bad answer came from bad chunking/retrieval or LLM hallucination!',
        ],
        bulletPoints: [
          'Hybrid Search = **BM25 (exact keywords/error codes/SKUs)** + **Dense Embeddings (semantic meaning)** fused via **Reciprocal Rank Fusion (RRF)** -> **Cross-Encoder Reranker**.',
          'Always apply **ACL Pre-Filtering** inside the vector/BM25 query — NEVER post-filter top-K!',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-stai-5',
        title: 'Enterprise RAG Hybrid Retrieval + Pre-Filtered ACL Sequence',
        caption: 'Query -> AuthZ Group Expansion -> Parallel BM25 + HNSW with ACL filter -> RRF -> Cross-Encoder Rerank -> Grounded LLM.',
        mermaid: `sequenceDiagram
  participant User
  participant RagAPI as RAG Orchestrator
  participant AuthZ as Zanzibar / Okta Groups
  participant Search as Hybrid Index (BM25 + HNSW)
  participant Rerank as Cross-Encoder Reranker
  participant LLM as Grounded LLM

  User->>RagAPI: Ask("Why did UPI error ERR_4029 spike?")
  RagAPI->>AuthZ: Fetch user's allowed group_ids
  AuthZ-->>RagAPI: [eng-payments, all-staff]
  par ACL Pre-Filtered Parallel Retrieval
    RagAPI->>Search: BM25("ERR_4029") FILTER acl_groups INTERSECTS user_groups (Top 50)
    RagAPI->>Search: HNSW(embed(query)) FILTER acl_groups INTERSECTS user_groups (Top 50)
  end
  Search-->>RagAPI: Fuse via RRF (1/(60+rank)) -> Top 30
  RagAPI->>Rerank: Score (query, chunk) pairs -> Top 6 chunks
  RagAPI->>LLM: Prompt + Top 6 cited chunks ("Answer ONLY from context")
  LLM-->>User: Stream grounded answer with [doc#chunk] citations`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Retrieval Quality', l4: 'Pure dense vector search with naive 500-char fixed splits', l5: 'Structure-aware semantic chunking + Hybrid BM25 + Dense + RRF + Cross-Encoder Reranker', l6: 'Contextual chunk headers (Anthropic), query rewriting/HyDE, Matryoshka embeddings + binary quantization' },
      { dimension: 'Enterprise Security (ACLs)', l4: 'No ACLs or post-filters top-10 vector results in app code (0-result bug!)', l5: 'Metadata **ACL Pre-Filtering** (`acl_groups && user_groups`) inside HNSW/OpenSearch', l6: 'Zanzibar Zookie freshness check + real-time CDC ACL-revocation propagation + PII redaction' },
    ],
    extraLabFiles: [
      {
        filename: 'hybrid_rag_acl.sql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- PostgreSQL + pgvector Hybrid Search (BM25 tsvector + HNSW Vector + ACL Pre-Filter + RRF)
CREATE TABLE doc_chunks (
  chunk_id     BIGSERIAL PRIMARY KEY,
  doc_id       UUID NOT NULL,
  acl_groups   TEXT[] NOT NULL,          -- GIN-indexed for fast ACL Pre-Filtering!
  content      TEXT NOT NULL,
  tsv          TSVECTOR GENERATED ALWAYS AS (to_tsvector('english', content)) STORED,
  embedding    VECTOR(1536) NOT NULL
);
CREATE INDEX idx_chunks_acl ON doc_chunks USING GIN (acl_groups);
CREATE INDEX idx_chunks_tsv ON doc_chunks USING GIN (tsv);
CREATE INDEX idx_chunks_vec ON doc_chunks USING hnsw (embedding vector_cosine_ops);

-- Reciprocal Rank Fusion (RRF): k = 60
WITH bm25 AS (
  SELECT chunk_id, ROW_NUMBER() OVER (ORDER BY ts_rank_cd(tsv, plainto_tsquery($1)) DESC) AS r
  FROM doc_chunks WHERE acl_groups && $3::text[] AND tsv @@ plainto_tsquery($1) LIMIT 50
),
dense AS (
  SELECT chunk_id, ROW_NUMBER() OVER (ORDER BY embedding <=> $2::vector) AS r
  FROM doc_chunks WHERE acl_groups && $3::text[] LIMIT 50
)
SELECT COALESCE(b.chunk_id, d.chunk_id) AS chunk_id,
       COALESCE(1.0 / (60 + b.r), 0) + COALESCE(1.0 / (60 + d.r), 0) AS rrf_score
FROM bm25 b FULL OUTER JOIN dense d USING (chunk_id)
ORDER BY rrf_score DESC LIMIT 20;`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-43-extra-1',
        question: 'Why does pure Dense Vector Search often FAIL on exact enterprise queries like `"What caused error ERR_4029 in ticket JIRA-8812?"`?',
        options: [
          'Dense embeddings smooth out rare alphanumeric codes/IDs; **Hybrid Search** combining BM25 (exact lexical match) + Dense Vectors via RRF captures both exact tokens and semantic intent',
          'Because HNSW cannot index numbers',
          'Because vector databases only support English words',
          'Because embeddings are limited to 10 characters',
        ],
        correctIndex: 0,
        explanation: 'Lexical BM25 excels on exact identifiers, SKUs, and error codes; Dense ANN excels on conceptual synonyms. Hybrid + RRF + Reranking is the industry standard.',
      },
      {
        id: 'q-43-extra-2',
        question: 'Why is **ACL Post-Filtering** (fetching top-10 HNSW neighbors first, then dropping ones the user cannot access) broken in Enterprise RAG?',
        options: [
          'If a user only has access to 2% of documents, all top-10 unfiltered ANN hits may be unauthorized, returning 0 results even when relevant authorized docs exist!',
          'Because post-filtering uses too much GPU VRAM',
          'Because HNSW only returns 1 result',
          'Because PostgreSQL forbids `WHERE` clauses',
        ],
        correctIndex: 0,
        explanation: 'ACL Pre-Filtering (filtered HNSW / filtered IVF-PQ) guarantees top-K results are selected strictly from the user\'s authorized document subset.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-43-2',
        interviewerQuestion: 'You have 1 billion 1536-dim FP32 vectors (~6 TB RAM!). Fitting raw FP32 HNSW in RAM costs $100k/month. How do you slash memory 10x–30x while keeping >95% Recall@10?',
        whatTripsSde2: 'Saying "just store vectors on HDD and scan them."',
        sde3ModelAnswer: 'Use **Scalar Quantization (INT8 -> 4x smaller)** or **Binary Quantization / Product Quantization (IVF-PQ -> 16x–32x smaller)** in RAM to retrieve top-200 candidates in <5ms, followed by **DiskANN / NVMe Rescoring** of only those 200 full-precision vectors (oversampling + rescoring recovers >97% recall at 1/16th the RAM cost!).',
        mutationTwist: 'How do you handle incremental updates when a 50-page Confluence doc has 1 paragraph edited without re-embedding all 50 pages?',
      },
    ],
  },
  'ai-recs-feature-store': {
    extraSteps: [
      {
        stepNumber: 4,
        title: 'Point-in-Time Joins (Zero Training-Serving Skew) & Multi-Stage Ranking Funnel',
        instructorNarrative: [
          'The #1 silent killer of ML recommendation systems (Swiggy / YouTube / Uber Eats) is **Training-Serving Skew & Data Leakage**: offline Spark training joins a user\'s click at `12:00 PM` with their `orders_last_7d` feature computed at `11:59 PM` (leaking future clicks!), producing 0.92 offline AUC and terrible online CTR!',
          'A **Feature Store** (Feast / Tecton) solves this with a single feature definition materialized to TWO stores: an **Offline Store (Iceberg/Parquet)** queried with **Point-in-Time (`ASOF`) Joins** for leak-free training, and a low-latency **Online Store (Redis/DynamoDB)** updated in real time via **Flink** for `<5ms` online serving!',
        ],
        bulletPoints: [
          '4-Stage Funnel: **Candidate Generation (10M -> 1,000 via Two-Tower ANN + Trending)** -> **Light Ranker (1,000 -> 100)** -> **Heavy Deep Ranker (100 -> 20)** -> **Business Re-Ranking (diversity, ads, freshness, explore/exploit)**.',
          'Cold-start new users/items use content/metadata embeddings + contextual bandits (Thompson Sampling / epsilon-greedy).',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-stai-6',
        title: 'Multi-Stage Recommendation Funnel & Dual Feature Store Flow',
        caption: '10M Catalog -> Two-Tower ANN (1k) -> Online Feature Store Hydration -> Deep Ranker -> Diversity/Explore Re-Rank -> Top 20.',
        mermaid: `sequenceDiagram
  participant App as Swiggy / YouTube App
  participant RecSvc as Recs Orchestrator
  participant ANN as Two-Tower Vector Index
  participant FS as Online Feature Store (Redis)
  participant Ranker as Deep Ranking GPU (ONNX/Triton)

  App->>RecSvc: GET /feed (userId, location, timeOfDay)
  RecSvc->>FS: Fetch User Realtime Features (clicks_last_10m)
  RecSvc->>ANN: Compute UserTower(u) -> ANN Top 500 Items (<10ms)
  RecSvc->>FS: Batch MGET Item Features for 500 candidates (<5ms)
  RecSvc->>Ranker: Score 500 (user, item, context) pairs (<25ms)
  RecSvc->>RecSvc: Re-rank: Diversity + Cold-Start Bandit + Seen Filter
  RecSvc-->>App: Return Top 20 Ranked Items (<60ms p99)`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Retrieval & Ranking Funnel', l4: 'Runs one heavy neural network over all 1M items per request (10s latency!)', l5: 'Two-Tower Retrieval (1M -> 500 via ANN) + Deep Ranker (500 -> 20)', l6: 'Multi-source retrieval (Two-Tower + Co-visitation + Geo-trending) + Multi-task Ranker (CTR + WatchTime + Conversion) + MMR Diversity' },
      { dimension: 'Feature Engineering & Parity', l4: 'Separate Python scripts for offline training and Java code for online serving (skew!)', l5: 'Unified Feature Store (Offline Parquet + Online Redis) with Flink real-time aggregations', l6: 'Point-in-Time `ASOF` joins (zero future leakage) + feature-freshness SLOs + shadow-mode online A/B eval' },
    ],
    extraLabFiles: [
      {
        filename: 'feature_store_asof.sql',
        language: 'sql',
        description: 'Authoritative production schema & transactional query',
        code: `-- Leak-Free Point-in-Time (ASOF) Join for Offline Training Dataset Generation
-- Prevents future feature leakage by joining ONLY the latest feature snapshot <= label.event_ts!
SELECT
  l.user_id,
  l.item_id,
  l.clicked,
  l.event_ts,
  f.user_clicks_10m,
  f.user_orders_7d
FROM click_labels l
ASOF JOIN user_feature_snapshots f
  ON l.user_id = f.user_id
  AND f.feature_ts <= l.event_ts;  -- STRICT causality invariant: never peek into the future!`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-44-extra-1',
        question: 'Why does a **Two-Tower Neural Network** decouple the User Encoder and Item Encoder into two separate towers whose outputs only interact via a final dot product?',
        options: [
          'So all 10 million Item Embeddings can be **precomputed offline and indexed in HNSW/FAISS**, making online retrieval a single O(log N) ANN lookup instead of 10M neural net forward passes!',
          'Because GPUs can only train 2 layers',
          'Because dot products are more accurate than cross-attention',
          'To avoid needing user IDs',
        ],
        correctIndex: 0,
        explanation: 'Two-Tower trades fine-grained cross-feature interaction for millisecond retrieval over millions of items; the Heavy Ranker restores cross-feature interaction on the top 500 candidates.',
      },
      {
        id: 'q-44-extra-2',
        question: 'What exact ML production failure do **Point-in-Time (`ASOF`) Joins** in a Feature Store prevent?',
        options: [
          '**Temporal Data Leakage / Training-Serving Skew** — preventing offline training rows from accidentally joining future feature values computed *after* the user\'s click timestamp',
          'GPU out-of-memory errors',
          'Cold-start item popularity bias',
          'Redis network partitions',
        ],
        correctIndex: 0,
        explanation: 'Without strict `feature_ts <= event_ts` joins, offline metrics look artificially inflated while live production conversion craters.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-44-2',
        interviewerQuestion: 'A brand-new restaurant opens on Swiggy 5 minutes ago with 0 orders and 0 clicks. Your Two-Tower collaborative model never recommends it (Cold Start). How do you solve this?',
        whatTripsSde2: 'Saying "wait a week until it gets organic orders."',
        sde3ModelAnswer: 'Combine two mechanisms: (1) **Content-Based Cold-Start Embeddings** (encode cuisine, menu text, price tier, and H3 neighborhood into the Item Tower so new items get immediate semantic placement), and (2) **Exploration Slots via Contextual Bandits (Thompson Sampling / UCB)** reserving 5–10% of feed positions for high-uncertainty new restaurants to gather fast real-time feedback.',
        mutationTwist: 'How do you prevent **Feedback Loops / Popularity Bias** where the top 1% of viral items capture 90% of impressions forever?',
      },
    ],
  },
  'ai-agent-orchestration': {
    extraSteps: [
      {
        stepNumber: 4,
        title: 'Deterministic Policy Gates, Prompt-Injection Defense & Token-Budget Kill Switches',
        instructorNarrative: [
          'The #1 architectural rule for production AI Agents: **NEVER rely on the LLM prompt alone for security, billing limits, or irreversible actions!** Treat the LLM as an *untrusted reasoning engine* wrapped inside a **Deterministic Policy & Tool Gateway** outside the model.',
          'Every tool call passes through: (1) **Schema + RBAC Validator** (can this user invoke `refund_payment`?), (2) **Human-in-the-Loop (HITL) Durable Pause** (Temporal signal suspending the workflow until a human clicks Approve on actions > Rs 5,000), (3) **MicroVM Sandboxing** (Firecracker / gVisor for arbitrary code execution with zero internal VPC egress), and (4) **Hard Loop & Cost Caps** (`max_steps = 15`, `max_tokens = 50k`, doom-loop duplicate-tool-call detector)!',
        ],
        bulletPoints: [
          'Model agent execution as a **Durable Workflow (Temporal / Event-Sourced State Machine)** so worker crashes resume from step `N` instead of re-running paid LLM/tool calls from step 1!',
          'Enforce idempotency keys on every side-effecting tool call (`charge_card`, `send_email`) so workflow retries never double-execute.',
        ],
      },
    ],
    extraDiagrams: [
      {
        id: 'seq-stai-7',
        title: 'Durable AI Agent Workflow with Policy Gate & HITL Approval',
        caption: 'Temporal checkpoints every step -> Deterministic Policy Gate enforces RBAC/HITL -> Sandboxed Firecracker executes tools.',
        mermaid: `sequenceDiagram
  participant User
  participant Temporal as Durable Workflow Engine
  participant LLM as Model Router (Fast/Frontier)
  participant Policy as Deterministic Policy Gate
  participant Sandbox as Firecracker MicroVM / Tool API

  User->>Temporal: Start Agent Task (budget=$0.50, maxSteps=12)
  loop Checkpointed Agent Loop
    Temporal->>LLM: Reason(checkpointed_state)
    LLM-->>Temporal: ToolCall("refund_order", {orderId: 99, amt: 8000})
    Temporal->>Policy: Validate RBAC + Budget + Risk Tier
    alt High-Risk Side Effect (> Rs 5,000)
      Policy-->>Temporal: REQUIRE_HITL_APPROVAL
      Temporal-->>User: Suspend workflow & request human approval
      User->>Temporal: Signal: APPROVED
    end
    Temporal->>Sandbox: Execute(idempotency_key=wf_step_4)
    Sandbox-->>Temporal: ToolResult (persisted to event log)
  end
  Temporal-->>User: Final Verified Output + Audit Trace`,
      },
    ],
    extraDepthRows: [
      { dimension: 'Durability & Crash Recovery', l4: 'In-memory `while(true)` Python loop inside an HTTP request (times out & loses state!)', l5: 'Event-sourced durable workflow (Temporal) checkpointing every LLM turn & tool result', l6: 'Idempotent tool execution keys + resumable HITL signals + full OpenTelemetry trace replay' },
      { dimension: 'Safety & Sandboxing', l4: 'Tells LLM in system prompt "please do not run rm -rf" (trivially prompt-injected!)', l5: 'Deterministic Policy Gate outside LLM + Firecracker/gVisor MicroVM sandbox + egress firewall', l6: 'Dual-LLM / classifier prompt-injection guard + least-privilege short-lived OAuth tokens per tool + hard step/cost kill-switches' },
    ],
    extraLabFiles: [
      {
        filename: 'agent_policy_gate.ts',
        language: 'typescript',
        description: 'Deterministic Policy & HITL Gate outside the LLM',
        code: `// Deterministic Policy Gate (lives OUTSIDE the LLM — cannot be prompt-injected!)
export interface ToolPolicyDecision {
  action: 'ALLOW' | 'REQUIRE_HITL' | 'DENY';
  reason: string;
}

export function evaluateToolCall(
  toolName: string,
  args: Record<string, unknown>,
  ctx: { stepCount: number; spentUsd: number; maxBudgetUsd: number; allowedTools: Set<string> }
): ToolPolicyDecision {
  if (ctx.stepCount >= 15) return { action: 'DENY', reason: 'MAX_STEPS_EXCEEDED (doom-loop guard)' };
  if (ctx.spentUsd >= ctx.maxBudgetUsd) return { action: 'DENY', reason: 'TOKEN_BUDGET_EXCEEDED' };
  if (!ctx.allowedTools.has(toolName)) return { action: 'DENY', reason: 'RBAC_TOOL_FORBIDDEN' };

  // High-risk financial side effect -> pause durable Temporal workflow for Human-in-the-Loop!
  if (toolName === 'refund_payment' && Number(args.amountPaise ?? 0) > 5000_00) {
    return { action: 'REQUIRE_HITL', reason: 'REFUND_OVER_5000_INR' };
  }
  return { action: 'ALLOW', reason: 'POLICY_PASSED' };
}`,
      },
    ],
    extraQuiz: [
      {
        id: 'q-45-extra-1',
        question: 'Why must high-risk AI Agent authorization (e.g., blocking refunds > Rs 5,000) be enforced in a **Deterministic Policy Gate outside the LLM** rather than in the LLM\'s system prompt?',
        options: [
          'System prompts are vulnerable to **Indirect Prompt Injection** (e.g., malicious text inside a retrieved webpage/email hijacking the LLM); external deterministic code cannot be socially engineered',
          'Because system prompts are limited to 10 words',
          'Because LLMs cannot read numbers',
          'To make the LLM run slower',
        ],
        correctIndex: 0,
        explanation: 'Treat the LLM as an untrusted planner and enforce RBAC, spend caps, and HITL gates in deterministic code outside the model.',
      },
      {
        id: 'q-45-extra-2',
        question: 'Why is a **Durable Execution Engine (like Temporal)** preferred over a plain stateless REST endpoint for multi-step AI Agents?',
        options: [
          'Agent runs take minutes, call flaky external tools, and may pause hours for Human-in-the-Loop approval; Temporal checkpoints every step so crashes resume without re-running completed tool/LLM calls',
          'Because Temporal trains custom LLMs',
          'Because REST endpoints cannot send JSON',
          'Because Temporal eliminates the need for sandboxes',
        ],
        correctIndex: 0,
        explanation: 'Checkpointed durable execution prevents lost work, duplicate side effects, and HTTP gateway timeouts on long-running agentic workflows.',
      },
    ],
    extraPushbacks: [
      {
        id: 'pb-45-2',
        interviewerQuestion: 'An agent gets stuck in a reasoning loop calling `search_docs("billing")` 12 times in a row, burning $4 of frontier model tokens per user. How do you stop both doom loops and runaway costs?',
        whatTripsSde2: 'Only saying "use a smarter model."',
        sde3ModelAnswer: 'Combine 3 deterministic controls: (1) **Semantic/Hash Doom-Loop Detector** in the orchestrator (if the same `(tool, normalized_args)` is invoked twice consecutively, inject a hard nudge or terminate), (2) **Hard Step + Token-Budget Caps** (`max_steps=12`, `max_usd=$0.25`), and (3) **Tiered Model Routing** (use a fast/cheap 8B/Haiku model for classification/extraction steps and reserve Frontier models only for complex planning).',
        mutationTwist: 'How do you evaluate an AI Agent in CI/CD before deploying a prompt or tool change to production?',
      },
    ],
  },
};

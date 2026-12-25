import type { Lesson } from '../../types/curriculum';

export const TRACK5_LESSONS: Lesson[] = [
  {
    id: 'cloud-amazon-s3',
    number: 39,
    trackId: 'storage-edge',
    title: 'Design Amazon S3 (Planet-Scale Object Storage & 11 9s Durability)',
    subtitle: 'Metadata vs Data Plane, Strong Read-After-Write Consistency, Reed-Solomon Erasure Coding (8+4 vs 3x), Multipart Upload, Bit-Rot Scrubbing & GC.',
    difficulty: 'Staff / L6+',
    estimatedMinutes: 45,
    companies: ['Amazon', 'Google', 'Rubrik', 'Databricks', 'Microsoft', 'Cloudflare'],
    tags: ['Amazon S3', 'Erasure Coding', 'Reed-Solomon', '11 9s Durability', 'Strong Consistency', 'Multipart Upload', 'Scrubbing'],
    oneLineTakeaway: 'S3 separates a strongly-consistent sharded Key Index (Metadata Plane) from immutable append-only Data Extents encoded with Reed-Solomon Erasure Coding across >=3 AZs to hit 99.999999999% durability at 1.5x overhead instead of 3x!',
    learningObjectives: [
      'Architect strict separation between Metadata Plane (bucket/key -> extent locations) and Data Plane (immutable chunk/extent nodes)',
      'Explain how S3 achieved Strong Read-After-Write Consistency (December 2020) via a single atomic Metadata linearization point AFTER data durability',
      'Compare 3x Replication (3.0x storage, fast small writes) vs Reed-Solomon Erasure Coding `RS(8,4)` (1.5x storage, tolerates 4 failures!)',
      'Design Multipart Upload (>100 MB), Checksums (CRC32C/SHA-256), Bit-Rot Scrubbing, and Async Orphan Garbage Collection',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Metadata Plane vs Data Plane & The Linearization Point',
        durationHint: '10 min',
        instructorNarrative: [
          'Never store 5 GB video blobs inside your Metadata DB! S3 cleanly splits two planes: (1) **Metadata Plane** (horizontally sharded range-partitioned KV/LSM + Paxos/Raft consensus per shard) mapping `(bucket, key, version_id) -> list of (extent_id, offset, length, checksum, etag)` — range partitioning supports fast `LISTObjectsV2(prefix="2026/12/")`! (2) **Data Plane** (Storage Nodes managing immutable append-only 1 GB–4 GB Extent Files across drives in >=3 Availability Zones).',
          'How does S3 guarantee **Strong Read-After-Write Consistency** (even for overwrites and deletes)? During `PUT /bucket/key`: (1) Stream object bytes to Data Plane nodes -> durably write & verify CRC32C checksums across AZs -> receive immutable `extent_ids`; (2) Atomically commit `(bucket, key) -> new version_id + extent_ids` in the strongly-consistent Metadata Partition Leader (Raft/Paxos commit = the **Linearization Point**!). Only AFTER step 2 commits does S3 return `200 OK` — so any subsequent `GET` or `LIST` is guaranteed to see the new version immediately!',
        ],
        callout: {
          type: 'math',
          title: 'Use the S3 Erasure Coding Calculator!',
          body: 'At 100 PB raw data, 3x replication burns 300 PB of drives (~$60M+), while `RS(8,4)` burns only 150 PB (50% savings!) AND survives 4 simultaneous disk/AZ failures instead of 2! Try the built-in **S3 Erasure Coding Calculator** in the sidebar.',
        },
      },
      {
        stepNumber: 2,
        title: 'Erasure Coding vs 3x Replication & Achieving 11 9s Durability',
        durationHint: '10 min',
        instructorNarrative: [
          'Hot small objects (<1 MB) or freshly written extents start with **3x Replication** for ultra-low write latency (~10ms). Once an extent fills up (e.g., 1 GB sealed immutable extent), a background **Seal & Re-encode Worker** splits it into `k=8` data shards + `m=4` Reed-Solomon parity shards (`RS(8,4)`) distributed across 12 distinct racks/AZs — cutting storage overhead from `3.0x` to `1.5x` while tolerating up to 4 simultaneous failures!',
          'How do you actually prove **11 9s durability (`99.999999999%`)**? Math alone fails if silent disk **bit-rot** corrupts 3 shards unnoticed before disk #4 dies! Therefore S3 runs continuous **Background Data Scrubbers** reading every extent, recomputing CRC32C checksums, and triggering instant **Auto-Repair Workers** the moment any shard fails or a drive reports SMART errors (keeping Mean Time To Repair `MTTR` in minutes, not days!).',
        ],
      },
      {
        stepNumber: 3,
        title: 'Multipart Upload, Versioning & Async Garbage Collection',
        durationHint: '8 min',
        instructorNarrative: [
          'Uploading a 5 TB file in one HTTP request fails on any network blip. **Multipart Upload** works in 3 steps: (1) `InitiateMultipartUpload` -> returns `upload_id`; (2) Client uploads 5 MB–5 GB parts in parallel (`UploadPart(partNumber, MD5/SHA256)`) with independent retries; (3) `CompleteMultipartUpload` creates a single metadata manifest pointing to all part extents in O(1) without copying 5 TB of bytes!',
          'When a user deletes or overwrites an object, `DELETE` ONLY marks a tombstone in Metadata (returning in ~5ms). An async **Garbage Collector** reclaims orphaned extents after a grace period and compacts fragmented extents with <50% live bytes.',
        ],
      },
    ],
    diagrams: [
      {
        id: 'cloud-s3-arch',
        title: 'Amazon S3 Control/Metadata Plane vs Data Plane',
        caption: 'Data writes land durably in immutable multi-AZ extents BEFORE atomic Metadata commit.',
        mermaid: `flowchart TD
  C[Client PUT / GET / LIST] --> FE[Front-End Web Fleet<br/>Auth / SigV4 / Checksum]
  FE -->|2. Atomic Linearize| META[(Sharded Metadata Index<br/>Raft/Paxos Range-Partitioned)]
  FE -->|1. Stream Bytes| DP[Data Placement Service]
  DP --> AZ1[AZ-1 Storage Nodes<br/>Extents + RS Shards]
  DP --> AZ2[AZ-2 Storage Nodes]
  DP --> AZ3[AZ-3 Storage Nodes]
  SCR[Bit-Rot Scrubber & Auto-Repair] -.-> AZ1 & AZ2 & AZ3
  GC[Async Garbage Collector] -.-> META & DP`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Object Storage Architecture',
        l4: 'Stores files in HDFS/NFS or puts blobs in MongoDB GridFS with 3x replication.',
        l5: 'Separates Metadata vs Data Plane, explains Multipart Upload, Erasure Coding `RS(k,m)` math, and strong read-after-write consistency.',
        l6: 'Explains Prefix Partition Auto-Splitting (hot key prefix scaling), sealed-extent compaction + GC, bit-rot scrubbing keeping MTTR low for 11 9s, and zero-copy `CompleteMultipartUpload` manifests.',
      },
    ],
    handsOnLab: {
      title: 'Simulate S3 Erasure Coding Savings & Durability Math',
      objective: 'Compare 3x replication vs `RS(8,4)` vs `RS(10,4)` at 100 PB scale in the interactive calculator.',
      starterPrompt: 'Open the **Calculators** tab -> **S3 Erasure Coding**, test `k=8, m=4` vs `k=10, m=4`, and explain why higher `k` lowers storage cost but increases network repair bandwidth when 1 disk dies!',
      verificationChecklist: [
        'Understands `RS(k, m)` repair reads `k` healthy shards over the network to reconstruct 1 dead shard',
        'Knows why `PUT` commits to Data Plane FIRST and Metadata Plane SECOND',
      ],
      files: [],
    },
    quiz: [
      {
        id: 's3-q1',
        question: 'During an S3 `PUT`, why MUST bytes be durably written to Data Plane nodes BEFORE updating the Metadata Key Index?',
        options: [
          'Metadata DB is slower.',
          'If Metadata updated first and the Data Plane write failed, readers would get dangling pointers (corrupt/missing data!). Writing immutable extents first makes Metadata commit a clean atomic linearization point; failed writes simply leave unreferenced extents for async GC.',
          'Erasure coding requires Metadata to be empty.',
          'HTTP requires it.',
        ],
        correctIndex: 1,
        explanation: 'Writing immutable data first and flipping the metadata pointer atomically guarantees readers never see half-written or corrupt objects.',
      },
      {
        id: 's3-q2',
        question: 'What is the main operational trade-off of increasing Reed-Solomon parameters from `RS(6,3)` to `RS(16,4)`?',
        options: [
          'Storage overhead increases.',
          'Storage overhead drops (1.5x -> 1.25x), BUT rebuilding a single failed drive requires reading 16 surviving shards across the network instead of 6 (higher repair network bandwidth & latency!).',
          'Durability drops to 3 9s.',
          'Multipart upload stops working.',
        ],
        correctIndex: 1,
        explanation: 'Higher `k` reduces raw storage cost but increases reconstruction fan-in (`k` reads per lost shard), which is why real cloud providers also use Local Reconstruction Codes (Azure LRC).',
      },
    ],
    pushbacks: [
      {
        id: 's3-p1',
        interviewerQuestion: 'Millions of IoT devices upload logs with sequential keys `2026-12-25/00:01/dev1` into your range-partitioned Metadata Index. Why does throughput stall, and how did S3 fix it?',
        whatTripsSde2: 'Saying "switch to hash partitioning" (breaks `LISTObjects(prefix=...)`!).',
        sde3ModelAnswer: '"Range partitioning by `(bucket, key)` enables fast prefix `LIST`, but monotonic timestamp prefixes concentrate 100% of writes on the rightmost metadata shard! S3 solves this via **Dynamic Partition Auto-Splitting** (detecting >3,500 PUTs/sec on a prefix and splitting that key-range across fresh Raft partitions automatically) + recommending randomized hash prefixes only for legacy extreme bursts."',
      },
    ],
  },
  {
    id: 'cloud-dropbox-sync',
    number: 40,
    trackId: 'storage-edge',
    title: 'Dropbox / Google Drive File Sync Engine (Chunking & Delta Sync)',
    subtitle: 'Content-Defined Chunking (Rabin Fingerprinting), global content-addressable deduplication, delta sync, and offline conflict resolution.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Dropbox', 'Google', 'Microsoft', 'Rubrik', 'Atlassian', 'Amazon'],
    tags: ['Dropbox', 'Rabin Fingerprinting', 'CDC Chunking', 'Deduplication', 'Delta Sync', 'S3'],
    oneLineTakeaway: 'Never use fixed 4 MB chunking for file sync (inserting 1 byte at offset 0 shifts EVERY chunk hash!) — use Content-Defined Chunking (Rabin/FastCDC) + SHA-256 content-addressable S3 blocks.',
    learningObjectives: [
      'Explain why Fixed-Size Chunking fails on byte insertion and how Content-Defined Chunking (FastCDC / Rabin) fixes it',
      'Design a Content-Addressable Block Store (`SHA-256(chunk) -> S3`) achieving massive cross-user deduplication',
      'Architect real-time multi-device sync notifications (Long-Poll / WebSocket Sync Service) and offline conflict branching',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Fixed Chunking vs Content-Defined Chunking (FastCDC)',
        durationHint: '8 min',
        instructorNarrative: [
          'If you edit 1 character at the beginning of a 500 MB file and use fixed 4 MB chunks, every single byte shifts by 1, invalidating ALL 125 chunk SHA-256 hashes — forcing a full 500 MB re-upload! **Content-Defined Chunking (Rabin Fingerprinting / FastCDC)** slides a rolling hash window over bytes and cuts a chunk boundary whenever `rollingHash & MASK == 0` (avg 4 MB). Inserting 1 byte at the start ONLY changes Chunk #1; Chunks #2..#125 keep identical SHA-256 hashes and are skipped completely (**Delta Sync**)!',
        ],
      },
      {
        stepNumber: 2,
        title: 'Sync Metadata, Cross-Device Notifications & Conflict Handling',
        durationHint: '7 min',
        instructorNarrative: [
          'Each file is simply an ordered list of chunk hashes (`version=4 -> [h1, h2_new, h3]`) stored in a sharded ACID Metadata DB. Before uploading chunks, the desktop client calls `POST /chunks/exists([h1, h2_new, h3])` — if `h1` and `h3` already exist in S3 (even uploaded by a teammate!), zero bytes are re-uploaded. If two offline laptops edit `v4` simultaneously, the first commit succeeds (`v5`); the second sees optimistic lock mismatch (`expected v4 != current v5`) and saves a safe `"report (Alice\'s conflicted copy).docx"` so zero user work is ever silently lost!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'cloud-dropbox-arch',
        title: 'Dropbox Chunked Delta-Sync Architecture',
        caption: 'Desktop Watcher splits modified files via FastCDC, uploads only missing chunks to S3, and commits versioned chunk lists.',
        mermaid: `flowchart LR
  D1[Laptop A<br/>FS Watcher + FastCDC] -->|1. Upload Only Missing Chunks| BS[Block Server] --> S3[(S3 Content-Addressable<br/>Key = SHA-256)]
  D1 -->|2. Commit File Manifest v5| MS[Metadata Service] --> MDB[(Sharded Postgres<br/>Optimistic Version Lock)]
  MS -->|3. Notify| NS[Notification Service<br/>Long-Poll / WS]
  NS -->|4. Pull Delta Chunk h2| D2[Laptop B]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Sync Efficiency & Safety',
        l4: 'Re-uploads the whole file on every save and overwrites blindly on conflict.',
        l5: '4 MB chunking + SHA-256 dedup + presigned S3 URLs + optimistic locking conflict copy.',
        l6: 'Uses Content-Defined Chunking (FastCDC/Rabin) against byte-shift invalidation, client-side encryption trade-off with cross-user dedup (convergent encryption), and SQLite local sync journal.',
      },
    ],
    handsOnLab: {
      title: 'Why Client-Side Encryption Breaks Cross-User Deduplication',
      objective: 'Reason through the Security vs Storage-Cost trade-off for Rubrik/Dropbox.',
      starterPrompt: 'If Alice and Bob encrypt the identical PDF with different random AES keys, their ciphertexts have completely different SHA-256 hashes (0% dedup!). How do backup systems handle this? Per-tenant/org dedup scope OR Convergent Encryption (`key = Hash(plaintext)` — with known confirmation-of-a-file attack trade-offs!).',
      verificationChecklist: [
        'Understands FastCDC rolling hash boundaries',
        'Uses presigned S3 URLs so 100 Gbps of file bytes bypass Metadata/API servers',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'dbx-q1',
        question: 'Why do Dropbox and rsync use Content-Defined Chunking (Rabin/FastCDC) instead of fixed 4 MB chunks?',
        options: [
          'Fixed chunks cannot be hashed with SHA-256.',
          'Inserting even 1 byte near the start of a file shifts all fixed chunk boundaries (invalidating 100% of hashes), whereas Content-Defined Chunking re-synchronizes boundaries at content patterns so only 1 chunk changes!',
          'It compresses video 10x.',
          'S3 requires variable chunk sizes.',
        ],
        correctIndex: 1,
        explanation: 'Content-defined boundaries localize insertions/deletions to strictly the edited chunk.',
      },
    ],
    pushbacks: [
      {
        id: 'dbx-p1',
        interviewerQuestion: 'If 50 million users share a 10 MB public PDF and 1 user deletes it from their Dropbox, how do you avoid deleting the S3 chunk while 49,999,999 other users still reference it?',
        whatTripsSde2: 'Using a single mutable `ref_count` row in Postgres (massive lock contention!).',
        sde3ModelAnswer: '"Never mutate a hot `ref_count` synchronously on upload/delete! Treat chunks as immutable, and run an offline Mark-and-Sweep Garbage Collector (Spark/MapReduce job scanning live Metadata chunk manifests vs S3 inventory) to delete chunks with zero references older than a 7-day safety window."',
      },
    ],
  },
  {
    id: 'cloud-cdn-streaming',
    number: 41,
    trackId: 'storage-edge',
    title: 'Global CDN, Origin Shield & Video Streaming (YouTube / Hotstar)',
    subtitle: 'Anycast BGP edge routing, Pull vs Push CDN, Origin Shield collapse, Adaptive Bitrate (HLS/DASH) DAG transcoding, and global cache purge.',
    difficulty: 'SDE-3 Core',
    estimatedMinutes: 35,
    companies: ['Cloudflare', 'Google', 'Amazon', 'Hotstar', 'Netflix', 'Meta'],
    tags: ['CDN', 'Anycast', 'Origin Shield', 'HLS/DASH', 'Video Transcoding', 'Cache Purge'],
    oneLineTakeaway: 'An Origin Shield mid-tier cache collapses 300 edge PoP misses into ONE origin fetch; Adaptive Bitrate (HLS/DASH) slices video into 4-second immutable segments at multiple resolutions so CDN caches hit ~99%.',
    learningObjectives: [
      'Explain how Anycast BGP routes users to the nearest healthy Edge PoP automatically',
      'Prevent Origin meltdown on cold viral videos using Request Collapsing + Origin Shield',
      'Architect an async Video Transcoding DAG (Split -> Parallel H.264/AV1 Encode -> Stitch -> HLS/DASH Manifest)',
    ],
    steps: [
      {
        stepNumber: 1,
        title: 'Anycast Edge, Request Collapsing & Origin Shield',
        durationHint: '8 min',
        instructorNarrative: [
          'Suppose 300 global CDN Edge PoPs all receive their first request for a brand-new IPL highlight clip at the exact same second. Without protection, 300 PoPs x 100 concurrent users = 30,000 requests slam your S3/Origin! Two layers save you: (1) **Request Collapsing** at each Edge PoP (coalesce 100 local misses into 1 upstream fetch); (2) **Origin Shield** (a regional mid-tier cache between the 300 Edge PoPs and S3, collapsing 300 PoP misses into strictly **1** origin read!).',
        ],
      },
      {
        stepNumber: 2,
        title: 'Video Transcoding DAG & Adaptive Bitrate Streaming (HLS/DASH)',
        durationHint: '8 min',
        instructorNarrative: [
          'Never serve a single 2 GB `.mp4` file! On upload to S3 Raw Bucket, a DAG Orchestrator splits the video at GOP keyframes into 4-second chunks and fans out parallel GPU/CPU transcoding workers (360p, 720p, 1080p, 4K x H.264/VP9/AV1) -> writes immutable `.ts`/`.m4s` segments + `.m3u8` HLS manifest to S3 -> serves via CDN. When a commuter\'s 5G drops to 3G inside a tunnel, the video player seamlessly switches the next 4-second segment from 1080p to 360p with zero buffering!',
        ],
      },
    ],
    diagrams: [
      {
        id: 'cloud-cdn-arch',
        title: 'Global CDN Hierarchy & Video Transcoding Pipeline',
        caption: 'Immutable 4-second HLS segments achieve ~99% edge cache hit rates.',
        mermaid: `flowchart LR
  CR[Creator Upload] --> RAW[(S3 Raw)] --> DAG[Transcode DAG<br/>Split -> Encode 360p..4K] --> SEG[(S3 HLS Segments)]
  SEG --> OS[Origin Shield<br/>Regional Mid-Tier Cache]
  OS --> POP1[Mumbai Edge PoP<br/>Request Collapse]
  OS --> POP2[Bengaluru Edge PoP]
  POP1 --> V[Viewers<br/>ABR HLS/DASH Player]`,
      },
    ],
    depthLadder: [
      {
        dimension: 'Edge & Media Scale',
        l4: 'Streams raw `.mp4` files directly from S3/backend servers.',
        l5: 'GOP-split parallel transcoding DAG -> HLS/DASH segments -> CDN + Origin Shield + Request Collapsing.',
        l6: 'Explains Push CDN (Netflix Open Connect ISP boxes for top 10% titles) vs Pull CDN (long tail), sub-second global purge via pub-sub invalidation tree, and Multi-CDN steering (Hotstar IPL).',
      },
    ],
    handsOnLab: {
      title: 'Bandwidth Math for 50M Concurrent Hotstar IPL Viewers',
      objective: 'Compute why a SINGLE CDN provider cannot carry 50M concurrent cricket streams alone.',
      starterPrompt: '50M viewers * 3 Mbps avg bitrate = **150 Tbps** (terabits/sec)! That exceeds any single CDN in India — hence Hotstar uses **Multi-CDN** (Akamai + CloudFront + Fastly + ISP peering) with dynamic client-side switching on stall telemetry!',
      verificationChecklist: [
        '50M * 3 Mbps = 150 Tbps egress',
        'Multi-CDN steering avoids single-vendor regional saturation',
      ],
      files: [],
    },
    quiz: [
      {
        id: 'cdn-q1',
        question: 'What is the primary purpose of an **Origin Shield** in a global CDN architecture?',
        options: [
          'To transcode 4K videos.',
          'To act as a centralized mid-tier cache layer that collapses cache misses from hundreds of global Edge PoPs into a single fetch to your Origin/S3.',
          'To assign IPv6 addresses.',
          'To replace HTTPS.',
        ],
        correctIndex: 1,
        explanation: 'Origin Shield dramatically reduces origin load and cloud egress bills by consolidating global PoP misses.',
      },
    ],
    pushbacks: [
      {
        id: 'cdn-p1',
        interviewerQuestion: 'You need to instantly purge a leaked copyrighted video across 300 global CDN PoPs in under 2 seconds! How do you avoid waiting for a 24-hour TTL?',
        whatTripsSde2: 'Saying "just shorten TTL to 5 seconds" (destroys cache hit ratio!).',
        sde3ModelAnswer: '"Keep long TTLs (days) + immutable versioned URLs for normal updates, and build a dedicated **Global Purge Control Plane** (Kafka/gRPC fan-out tree to all 300 PoPs) that broadcasts a Surrogate-Key / URL invalidation event in ~150ms–1s globally."',
      },
    ],
  },
];

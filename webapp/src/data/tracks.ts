import type { Track } from '../types/curriculum';

export const TRACKS: Track[] = [
  {
    id: 'playbook',
    title: 'SDE-3 Playbook, Tooling & L5/L6 Differentiators',
    shortTitle: '0. Playbook & Differentiators',
    description:
      '45-min HLD & 90-min Machine Coding scripts, Linguistic Decomposition, Excalidraw/IDE/Docker tooling, Security/AuthZ, Zero-Downtime Migrations, and SRE/FinOps.',
    badge: 'Track 0 · Meta-Skills',
    color: 'indigo',
  },
  {
    id: 'lld-foundations',
    title: 'LLD & Java 17 Concurrency Foundations',
    shortTitle: '1. LLD & Java Concurrency',
    description:
      'Object invariants, SOLID refactoring, pragmatic GoF patterns, Java Memory Model (JMM), StampedLock/CAS/LongAdder, ConcurrentHashMap internals, and Clean Architecture.',
    badge: 'Track 1 · Java Foundations',
    color: 'emerald',
  },
  {
    id: 'lld-cases',
    title: 'Java 17 Machine Coding & LLD Case Studies',
    shortTitle: '2. Java LLD Case Studies',
    description:
      '12 production-grade, compiled & concurrency-tested Java 17 systems — from BookMyShow and LRU Cache to Transactional MVCC KV Store, Ride Dispatch, Feature Flags, and Order Matching Engine.',
    badge: 'Track 2 · 12 Runnable Java Labs',
    color: 'teal',
  },
  {
    id: 'hld-foundations',
    title: 'HLD Core Distributed Building Blocks',
    shortTitle: '3. HLD Building Blocks',
    description:
      'Networking & epoll, B+Tree vs LSM storage engines, ACID/MVCC isolation, caching disasters, Kafka commit log internals, CAP/PACELC, Raft consensus, Outbox & Fencing Tokens.',
    badge: 'Track 3 · Distributed Internals',
    color: 'sky',
  },
  {
    id: 'hld-cases',
    title: 'Core & India 1 Cr+ HLD System Design Deep Dives',
    shortTitle: '4. Core HLD Deep Dives',
    description:
      '12 flagship SDE-3 systems with capacity math, Mermaid diagrams, L4/L5/L6+ ladders, and Bar-Raiser drills: Payments/UPI, Ticketmaster, Uber, WhatsApp, Dynamo, Quick-Commerce, Zanzibar, Job Scheduler.',
    badge: 'Track 4 · 12 Flagship Systems',
    color: 'violet',
  },
  {
    id: 'storage-edge',
    title: 'Cloud Storage (Amazon S3), File Sync & Global Edge',
    shortTitle: '5. S3, Storage & CDN',
    description:
      'Planet-scale object storage (Amazon S3 erasure coding, 11 9s durability, Raft metadata plane, strong consistency), Dropbox delta sync, YouTube streaming DAG, and Cloudflare Global CDN.',
    badge: 'Track 5 · Storage & Edge',
    color: 'amber',
  },
  {
    id: 'ai-systems',
    title: 'AI / LLM & ML System Design (2025–2026 Bar)',
    shortTitle: '6. AI / LLM Systems',
    description:
      'vLLM & PagedAttention KV-cache serving, Enterprise RAG & HNSW Vector Search with ACLs/reranking, Real-Time Recommendations & Feature Store, and AI Agent Tool-Calling Orchestration.',
    badge: 'Track 6 · Modern AI/LLM Bar',
    color: 'rose',
  },
];

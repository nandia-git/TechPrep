import React from 'react';
import { CodeBlock } from './CodeBlock';
import { RichText } from './RichText';
import { Wrench, Cpu, Database, Layers, Terminal } from 'lucide-react';

export const ToolingCheatsheetsView: React.FC = () => {
  return (
    <div className="max-w-5xl mx-auto space-y-8 pb-16">
      <div>
        <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 dark:text-white">
          SDE-3 Interview Tooling & Quick-Reference Cheatsheets
        </h1>
        <p className="text-sm text-slate-600 dark:text-slate-400 mt-1">
          The exact diagramming tools, IDE machine-coding setup, local Docker labs, latency numbers, and storage/pattern matrices you need to execute calmly under interview pressure.
        </p>
      </div>

      {/* Section 1: Diagramming & Interview Tools */}
      <section className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
        <h2 className="text-lg font-bold text-slate-900 dark:text-white flex items-center gap-2">
          <Wrench className="w-5 h-5 text-indigo-500" />
          1. Recommended Interview & Practice Tools
        </h2>
        <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
          <table className="w-full text-left text-xs sm:text-sm border-collapse">
            <thead>
              <tr className="bg-slate-100 dark:bg-slate-800/80 text-slate-700 dark:text-slate-200">
                <th className="px-4 py-2.5 font-semibold">Category</th>
                <th className="px-4 py-2.5 font-semibold">Best Tool(s)</th>
                <th className="px-4 py-2.5 font-semibold">How Top SDE-3 Candidates Use It</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200 dark:divide-slate-800 text-slate-700 dark:text-slate-300">
              <tr>
                <td className="px-4 py-3 font-semibold text-slate-900 dark:text-white">HLD Whiteboard</td>
                <td className="px-4 py-3 font-mono text-xs">Excalidraw / Eraser.io / Google Draw</td>
                <td className="px-4 py-3"><RichText text="Practice shortcuts (`R` rect, `A` arrow, `T` text, `Cmd+D` duplicate). Keep boxes to 2 lines (Name + Tech). Put numbered flow arrows (`1. Write`, `2. Outbox`)." /></td>
              </tr>
              <tr>
                <td className="px-4 py-3 font-semibold text-slate-900 dark:text-white">Diagrams-as-Code</td>
                <td className="px-4 py-3 font-mono text-xs">Mermaid.js / PlantUML</td>
                <td className="px-4 py-3">Version-control class, sequence, and architecture diagrams right inside your Markdown RFCs and study notes.</td>
              </tr>
              <tr>
                <td className="px-4 py-3 font-semibold text-slate-900 dark:text-white">Java Machine Coding IDE</td>
                <td className="px-4 py-3 font-mono text-xs">IntelliJ IDEA Community / VS Code</td>
                <td className="px-4 py-3"><RichText text="Pre-configure Java 17/21 SDK, live templates (`psvm`, `sout`), and auto-import. Keep a 4-package mental template: `model/`, `strategy/`, `repository/`, `service/`." /></td>
              </tr>
              <tr>
                <td className="px-4 py-3 font-semibold text-slate-900 dark:text-white">Local HLD Hands-On Lab</td>
                <td className="px-4 py-3 font-mono text-xs">Docker Compose (Postgres + Redis + Kafka)</td>
                <td className="px-4 py-3"><RichText text="Test `EXPLAIN ANALYZE`, MVCC isolation anomalies (`SELECT FOR UPDATE`), Redis Lua rate-limiting scripts, and Kafka consumer group rebalancing locally." /></td>
              </tr>
              <tr>
                <td className="px-4 py-3 font-semibold text-slate-900 dark:text-white">Load & Latency Testing</td>
                <td className="px-4 py-3 font-mono text-xs">k6 / wrk / hey</td>
                <td className="px-4 py-3">Observe real p50 vs p99 tail latency, connection pool exhaustion, and cache stampedes on localhost.</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      {/* Section 2: Hardware Latency Numbers */}
      <section className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
        <h2 className="text-lg font-bold text-slate-900 dark:text-white flex items-center gap-2">
          <Cpu className="w-5 h-5 text-indigo-500" />
          2. Hardware Latency & Scale Numbers Every SDE-3 Must Know Cold
        </h2>
        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-3">
          {[
            { k: 'L1 Cache Reference', v: '0.5 ns' },
            { k: 'Main Memory (RAM)', v: '100 ns' },
            { k: 'NVMe SSD Random Read', v: '16 - 50 us' },
            { k: '1 MB Sequential RAM Read', v: '3 us' },
            { k: '1 MB Sequential SSD Read', v: '50 - 200 us' },
            { k: 'Same-AZ Network RTT', v: '0.5 ms' },
            { k: 'Cross-AZ (Same Region) RTT', v: '1 - 2 ms' },
            { k: 'Cross-Continent (India -> US)', v: '180 - 250 ms' },
            { k: 'Postgres Single Primary Writes', v: '~5k - 15k TPS' },
            { k: 'Redis Single Core Ops', v: '~100k ops/sec' },
            { k: 'Kafka Single Partition', v: '~50 - 100 MB/s' },
            { k: 'H100 80GB HBM3 Bandwidth', v: '3.35 TB/s' },
          ].map((item) => (
            <div
              key={item.k}
              className="p-3.5 rounded-xl bg-slate-50 dark:bg-slate-950/60 border border-slate-200 dark:border-slate-800 flex items-center justify-between gap-2"
            >
              <span className="text-xs text-slate-600 dark:text-slate-400">{item.k}</span>
              <span className="text-xs font-mono font-bold text-indigo-600 dark:text-indigo-400 shrink-0">
                {item.v}
              </span>
            </div>
          ))}
        </div>
      </section>

      {/* Section 3: Storage Selection Matrix */}
      <section className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
        <h2 className="text-lg font-bold text-slate-900 dark:text-white flex items-center gap-2">
          <Database className="w-5 h-5 text-indigo-500" />
          3. Storage Engine Selection Matrix (Justified Architecture)
        </h2>
        <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
          <table className="w-full text-left text-xs sm:text-sm border-collapse">
            <thead>
              <tr className="bg-slate-100 dark:bg-slate-800/80 text-slate-700 dark:text-slate-200">
                <th className="px-4 py-2.5 font-semibold">Workload / Invariant</th>
                <th className="px-4 py-2.5 font-semibold">Engine Choice</th>
                <th className="px-4 py-2.5 font-semibold">Why (Under the Hood)</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200 dark:divide-slate-800 text-slate-700 dark:text-slate-300">
              <tr>
                <td className="px-4 py-2.5 font-semibold text-slate-900 dark:text-white">Financial Ledger, Bookings, Inventory</td>
                <td className="px-4 py-2.5 font-mono text-xs">PostgreSQL / MySQL (B+Tree, ACID)</td>
                <td className="px-4 py-2.5"><RichText text="Strong ACID transactions, unique constraints, `SELECT FOR UPDATE`, MVCC, predictable point/range reads." /></td>
              </tr>
              <tr>
                <td className="px-4 py-2.5 font-semibold text-slate-900 dark:text-white">High-Write Time-Series / Chat / Telemetry</td>
                <td className="px-4 py-2.5 font-mono text-xs">Cassandra / ScyllaDB / RocksDB (LSM)</td>
                <td className="px-4 py-2.5">Append-only WAL + Memtable + sequential SSTable flushes eliminate random disk I/O on write spikes.</td>
              </tr>
              <tr>
                <td className="px-4 py-2.5 font-semibold text-slate-900 dark:text-white">Sub-ms Cache, Rate Limiting, Leaderboards</td>
                <td className="px-4 py-2.5 font-mono text-xs">Redis Cluster (In-Memory)</td>
                <td className="px-4 py-2.5">Single-threaded event loop + atomic Lua scripts + Sorted Sets/HyperLogLog. Never treat as durable source of truth alone.</td>
              </tr>
              <tr>
                <td className="px-4 py-2.5 font-semibold text-slate-900 dark:text-white">Blobs, Media, Parquet, Model Weights</td>
                <td className="px-4 py-2.5 font-mono text-xs">Amazon S3 / GCS (Object Store)</td>
                <td className="px-4 py-2.5">11 9s durability via Erasure Coding, infinite horizontal capacity, presigned direct uploads bypass app servers.</td>
              </tr>
              <tr>
                <td className="px-4 py-2.5 font-semibold text-slate-900 dark:text-white">Full-Text + Semantic RAG Search</td>
                <td className="px-4 py-2.5 font-mono text-xs">OpenSearch / Qdrant / pgvector</td>
                <td className="px-4 py-2.5">Inverted index (BM25) + HNSW/IVF-PQ ANN vector index + metadata pre-filtering for ACLs.</td>
              </tr>
              <tr>
                <td className="px-4 py-2.5 font-semibold text-slate-900 dark:text-white">Global Strong Consistency (Multi-Region)</td>
                <td className="px-4 py-2.5 font-mono text-xs">Spanner / CockroachDB</td>
                <td className="px-4 py-2.5">Multi-Paxos/Raft per shard + TrueTime/HLC gives external consistency across continents (at higher write latency).</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      {/* Section 4: Local Docker Lab + Java Compile Command */}
      <section className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
        <h2 className="text-lg font-bold text-slate-900 dark:text-white flex items-center gap-2">
          <Terminal className="w-5 h-5 text-indigo-500" />
          4. One-Command Local Lab Commands (Java 17 + Docker)
        </h2>
        <CodeBlock
          language="bash"
          title="Compile & Run All TechPrep Java 17 LLD Labs"
          code={`# From <repo-root>:
rm -rf /tmp/lld-out && mkdir -p /tmp/lld-out
javac -d /tmp/lld-out $(find LLD -name "*.java")

# Example: Run BookMyShow 50-thread concurrent seat-hold stress test
java -cp /tmp/lld-out lld.bookmyshow.BookMyShowDemo

# Example: Run Transactional KV Store (MVCC + Nested Transactions)
java -cp /tmp/lld-out lld.kvstore.TransactionalKVStoreDemo`}
        />
        <CodeBlock
          language="bash"
          title="Spin Up Local Postgres + Redis + Kafka for HLD Experiments"
          code={`# Quick local Redis for testing Lua rate limiter scripts:
docker run -d --name prep-redis -p 6379:6379 redis:7-alpine

# Quick local Postgres 16 for testing MVCC & SELECT FOR UPDATE SKIP LOCKED:
docker run -d --name prep-pg -e POSTGRES_PASSWORD=prep -p 5432:5432 postgres:16-alpine`}
        />
      </section>

      {/* Section 5: LLD Pattern Decision Matrix */}
      <section className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
        <h2 className="text-lg font-bold text-slate-900 dark:text-white flex items-center gap-2">
          <Layers className="w-5 h-5 text-indigo-500" />
          5. Pragmatic Java LLD Pattern Selector
        </h2>
        <div className="grid sm:grid-cols-2 gap-3 text-xs">
          {[
            { p: 'Strategy', w: 'Interchangeable algorithms at runtime (Pricing, Spot Allocation, Eviction, Rate Limit Algo, Split Type).' },
            { p: 'State', w: 'Explicit finite state machine transitions (Vending Machine, Payment Lifecycle, Circuit Breaker, Order Status).' },
            { p: 'Chain of Responsibility', w: 'Ordered validation/middleware pipeline (Auth -> RateLimit -> Cache -> Handler, Log Appenders).' },
            { p: 'Observer / Pub-Sub', w: 'Decoupled event fan-out (Scoreboard displays, Cache eviction listeners, Spreadsheet cell recalc).' },
            { p: 'Composite / Specification', w: 'Recursive tree evaluation (Feature Flag Boolean AST rules, File System directories).' },
            { p: 'Builder + Java Record', w: 'Immutable Value Objects & complex config construction without telescoping constructors.' },
          ].map((item) => (
            <div key={item.p} className="p-3.5 rounded-xl bg-slate-50 dark:bg-slate-950/60 border border-slate-200 dark:border-slate-800">
              <span className="font-bold text-indigo-600 dark:text-indigo-400 block mb-1">{item.p} Pattern</span>
              <span className="text-slate-600 dark:text-slate-300 leading-relaxed">{item.w}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};

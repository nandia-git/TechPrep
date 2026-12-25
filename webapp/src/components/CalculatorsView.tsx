import React, { useState } from 'react';
import { Calculator, Cpu, HardDrive } from 'lucide-react';

type CalcTab = 'hld' | 'llm' | 's3';

function formatBytes(bytes: number): string {
  if (bytes >= 1e15) return `${(bytes / 1e15).toFixed(2)} PB`;
  if (bytes >= 1e12) return `${(bytes / 1e12).toFixed(2)} TB`;
  if (bytes >= 1e9) return `${(bytes / 1e9).toFixed(2)} GB`;
  if (bytes >= 1e6) return `${(bytes / 1e6).toFixed(2)} MB`;
  if (bytes >= 1e3) return `${(bytes / 1e3).toFixed(2)} KB`;
  return `${bytes.toFixed(0)} B`;
}

export const CalculatorsView: React.FC = () => {
  const [tab, setTab] = useState<CalcTab>('hld');

  // HLD Capacity State
  const [dauMillions, setDauMillions] = useState(50);
  const [writesPerUserDay, setWritesPerUserDay] = useState(2);
  const [readWriteRatio, setReadWriteRatio] = useState(50);
  const [payloadKB, setPayloadKB] = useState(2);
  const [peakMultiplier, setPeakMultiplier] = useState(4);
  const [retentionYears, setRetentionYears] = useState(5);

  const avgWriteQps = (dauMillions * 1e6 * writesPerUserDay) / 86400;
  const peakWriteQps = avgWriteQps * peakMultiplier;
  const avgReadQps = avgWriteQps * readWriteRatio;
  const peakReadQps = avgReadQps * peakMultiplier;
  const writeBytesPerSec = peakWriteQps * payloadKB * 1000;
  const readBytesPerSec = peakReadQps * payloadKB * 1000;
  const dailyStorageBytes = dauMillions * 1e6 * writesPerUserDay * payloadKB * 1000;
  const totalStorageBytes = dailyStorageBytes * 365 * retentionYears;
  const replicatedStorageBytes = totalStorageBytes * 3;
  // 80/20 rule: cache top 20% of daily hot working set (capped at 20% of total retention data)
  const cacheRamBytes = Math.min(totalStorageBytes * 0.2, dailyStorageBytes * 0.2 * Math.min(7, Math.max(1, Math.log2(readWriteRatio + 1))));
  const dbShardsNeeded = Math.max(1, Math.ceil(peakWriteQps / 5000));

  // LLM KV-Cache State (Weights and KV-Cache have INDEPENDENT precisions in production vLLM/TRT-LLM!)
  const [modelPreset, setModelPreset] = useState<'7b' | '70b' | '405b'>('70b');
  const [weightPrecisionBytes, setWeightPrecisionBytes] = useState(2); // FP16=2, FP8=1, INT4 AWQ=0.5
  const [kvPrecisionBytes, setKvPrecisionBytes] = useState(2); // Production KV-Cache is FP16 (2B) or FP8 (1B), NOT INT4!
  const [seqLen, setSeqLen] = useState(4096);
  const [batchSize, setBatchSize] = useState(32);

  const presets = {
    '7b': { paramsB: 7, layers: 32, kvHeads: 8, headDim: 128, label: 'Llama-3 8B / 7B (GQA)' },
    '70b': { paramsB: 70, layers: 80, kvHeads: 8, headDim: 128, label: 'Llama-3 70B (GQA)' },
    '405b': { paramsB: 405, layers: 126, kvHeads: 8, headDim: 128, label: 'Llama-3 405B (GQA)' },
  };
  const m = presets[modelPreset];
  const weightsGB = m.paramsB * weightPrecisionBytes;
  // KV cache per token = 2 (K+V) * layers * kvHeads * headDim * kvPrecisionBytes
  const kvBytesPerToken = 2 * m.layers * m.kvHeads * m.headDim * kvPrecisionBytes;
  const kvPerReqMB = (kvBytesPerToken * seqLen) / 1e6;
  const totalKvGB = (kvBytesPerToken * seqLen * batchSize) / 1e9;
  const totalVramGB = weightsGB + totalKvGB;
  const rawGpus = Math.max(1, Math.ceil((totalVramGB * 1.15) / 80)); // 15% activation/overhead headroom
  // Tensor Parallelism requires power-of-2 GPUs up to 8 (matching 8 KV heads) or multi-node multiples of 8
  const h100Count = rawGpus <= 1 ? 1 : rawGpus <= 2 ? 2 : rawGpus <= 4 ? 4 : rawGpus <= 8 ? 8 : Math.ceil(rawGpus / 8) * 8;
  const monthlyGpuCostUsd = h100Count * 3.0 * 730; // ~$3/hr H100 estimate

  // S3 Erasure Coding State
  const [rawDataPB, setRawDataPB] = useState(10);
  const [dataShardsK, setDataShardsK] = useState(10);
  const [parityShardsM, setParityShardsM] = useState(4);

  const ecMultiplier = (dataShardsK + parityShardsM) / dataShardsK;
  const ecStoredPB = rawDataPB * ecMultiplier;
  const rep3StoredPB = rawDataPB * 3;
  const pbSaved = rep3StoredPB - ecStoredPB;
  const savingsPct = ((rep3StoredPB - ecStoredPB) / rep3StoredPB) * 100;
  // Approximate raw disk + DC cost ~$15k/PB/month
  const annualSavingsUsdM = (pbSaved * 15000 * 12) / 1e6;

  return (
    <div className="max-w-5xl mx-auto space-y-6 pb-16">
      <div>
        <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 dark:text-white">
          SDE-3 Back-of-the-Envelope & Capacity Calculators
        </h1>
        <p className="text-sm text-slate-600 dark:text-slate-400 mt-1">
          Build quantitative intuition for HLD scale math, LLM GPU KV-Cache sizing, and S3 Erasure Coding trade-offs.
        </p>
      </div>

      <div className="flex flex-wrap gap-2 p-1.5 rounded-xl bg-slate-100 dark:bg-slate-900 border border-slate-200 dark:border-slate-800">
        <button
          onClick={() => setTab('hld')}
          className={`flex-1 inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-lg text-xs sm:text-sm font-semibold transition ${
            tab === 'hld'
              ? 'bg-white dark:bg-indigo-600 text-indigo-600 dark:text-white shadow-sm'
              : 'text-slate-600 dark:text-slate-400'
          }`}
        >
          <Calculator className="w-4 h-4" />
          HLD Capacity Estimator
        </button>
        <button
          onClick={() => setTab('llm')}
          className={`flex-1 inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-lg text-xs sm:text-sm font-semibold transition ${
            tab === 'llm'
              ? 'bg-white dark:bg-indigo-600 text-indigo-600 dark:text-white shadow-sm'
              : 'text-slate-600 dark:text-slate-400'
          }`}
        >
          <Cpu className="w-4 h-4" />
          LLM GPU & KV-Cache Sizer
        </button>
        <button
          onClick={() => setTab('s3')}
          className={`flex-1 inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-lg text-xs sm:text-sm font-semibold transition ${
            tab === 's3'
              ? 'bg-white dark:bg-indigo-600 text-indigo-600 dark:text-white shadow-sm'
              : 'text-slate-600 dark:text-slate-400'
          }`}
        >
          <HardDrive className="w-4 h-4" />
          S3 Erasure Coding Math
        </button>
      </div>

      {tab === 'hld' && (
        <div className="grid lg:grid-cols-2 gap-6">
          <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-5">
            <h2 className="text-base font-bold text-slate-900 dark:text-white">Workload Assumptions</h2>

            {[
              { label: 'Daily Active Users (Millions)', val: dauMillions, set: setDauMillions, min: 1, max: 500, step: 1, unit: 'M' },
              { label: 'Writes per User / Day', val: writesPerUserDay, set: setWritesPerUserDay, min: 1, max: 50, step: 1, unit: '' },
              { label: 'Read : Write Ratio', val: readWriteRatio, set: setReadWriteRatio, min: 1, max: 200, step: 1, unit: ':1' },
              { label: 'Average Payload Size (KB)', val: payloadKB, set: setPayloadKB, min: 0.5, max: 100, step: 0.5, unit: ' KB' },
              { label: 'Peak Traffic Multiplier', val: peakMultiplier, set: setPeakMultiplier, min: 2, max: 10, step: 1, unit: 'x' },
              { label: 'Retention Horizon (Years)', val: retentionYears, set: setRetentionYears, min: 1, max: 10, step: 1, unit: ' yrs' },
            ].map((item) => (
              <div key={item.label} className="space-y-1.5">
                <div className="flex justify-between text-xs font-semibold">
                  <span className="text-slate-600 dark:text-slate-300">{item.label}</span>
                  <span className="font-mono text-indigo-600 dark:text-indigo-400">
                    {item.val}
                    {item.unit}
                  </span>
                </div>
                <input
                  type="range"
                  min={item.min}
                  max={item.max}
                  step={item.step}
                  value={item.val}
                  onChange={(e) => item.set(Number(e.target.value))}
                  className="w-full accent-indigo-600"
                />
              </div>
            ))}
          </div>

          <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
            <h2 className="text-base font-bold text-slate-900 dark:text-white">Derived SDE-3 Capacity Numbers</h2>
            <div className="grid grid-cols-2 gap-3">
              {[
                { label: 'Avg Write QPS', val: `${Math.round(avgWriteQps).toLocaleString()} /s` },
                { label: 'Peak Write QPS', val: `${Math.round(peakWriteQps).toLocaleString()} /s`, highlight: true },
                { label: 'Avg Read QPS', val: `${Math.round(avgReadQps).toLocaleString()} /s` },
                { label: 'Peak Read QPS', val: `${Math.round(peakReadQps).toLocaleString()} /s`, highlight: true },
                { label: 'Peak Write Ingress', val: `${formatBytes(writeBytesPerSec)}/s` },
                { label: 'Peak Read Egress', val: `${formatBytes(readBytesPerSec)}/s` },
                { label: `Raw Storage (${retentionYears}y)`, val: formatBytes(totalStorageBytes) },
                { label: '3x Replicated Storage', val: formatBytes(replicatedStorageBytes), highlight: true },
                { label: 'Est. Hot Cache RAM', val: formatBytes(cacheRamBytes) },
                { label: 'Write DB Shards (@5k/s)', val: `${dbShardsNeeded} shards` },
              ].map((stat) => (
                <div
                  key={stat.label}
                  className={`p-3.5 rounded-xl border ${
                    stat.highlight
                      ? 'border-indigo-500/40 bg-indigo-50/70 dark:bg-indigo-950/30'
                      : 'border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-950/50'
                  }`}
                >
                  <span className="block text-[11px] text-slate-500 dark:text-slate-400">{stat.label}</span>
                  <span className="block text-base font-mono font-bold text-slate-900 dark:text-white mt-0.5">
                    {stat.val}
                  </span>
                </div>
              ))}
            </div>
            <div className="p-3.5 rounded-xl bg-slate-100 dark:bg-slate-950 text-xs font-mono text-slate-600 dark:text-slate-400 space-y-1">
              <p>Formula: Avg Write QPS = (DAU * Writes/Day) / 86,400</p>
              <p>Interview Shortcut: 1 Day ≈ 10^5 sec; 100M/day ≈ 1,200 QPS</p>
            </div>
          </div>
        </div>
      )}

      {tab === 'llm' && (
        <div className="grid lg:grid-cols-2 gap-6">
          <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-5">
            <h2 className="text-base font-bold text-slate-900 dark:text-white">LLM Serving Parameters</h2>

            <div className="space-y-2">
              <label className="text-xs font-semibold text-slate-600 dark:text-slate-300">Model Architecture (Grouped-Query Attention)</label>
              <div className="grid grid-cols-3 gap-2">
                {(['7b', '70b', '405b'] as const).map((k) => (
                  <button
                    key={k}
                    onClick={() => setModelPreset(k)}
                    className={`py-2 px-3 rounded-lg text-xs font-semibold border transition ${
                      modelPreset === k
                        ? 'bg-indigo-600 text-white border-indigo-600'
                        : 'border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-300'
                    }`}
                  >
                    {k.toUpperCase()}
                  </button>
                ))}
              </div>
              <p className="text-xs text-slate-500">{m.label}: {m.layers} layers, {m.kvHeads} KV heads, {m.headDim} head_dim</p>
            </div>

            <div className="space-y-2">
              <label className="text-xs font-semibold text-slate-600 dark:text-slate-300">Model Weight Quantization</label>
              <div className="grid grid-cols-3 gap-2">
                {[
                  { label: 'FP16 / BF16 (2B)', val: 2 },
                  { label: 'FP8 / INT8 (1B)', val: 1 },
                  { label: 'INT4 AWQ (0.5B)', val: 0.5 },
                ].map((p) => (
                  <button
                    key={p.label}
                    onClick={() => setWeightPrecisionBytes(p.val)}
                    className={`py-2 px-2 rounded-lg text-xs font-semibold border transition ${
                      weightPrecisionBytes === p.val
                        ? 'bg-indigo-600 text-white border-indigo-600'
                        : 'border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-300'
                    }`}
                  >
                    {p.label}
                  </button>
                ))}
              </div>
            </div>

            <div className="space-y-2">
              <label className="text-xs font-semibold text-slate-600 dark:text-slate-300">
                KV-Cache Precision (AWQ INT4 weights still keep KV in FP16/FP8)
              </label>
              <div className="grid grid-cols-2 gap-2">
                {[
                  { label: 'FP16 / BF16 KV (2B)', val: 2 },
                  { label: 'FP8 KV-Cache (1B)', val: 1 },
                ].map((p) => (
                  <button
                    key={p.label}
                    onClick={() => setKvPrecisionBytes(p.val)}
                    className={`py-2 px-2 rounded-lg text-xs font-semibold border transition ${
                      kvPrecisionBytes === p.val
                        ? 'bg-indigo-600 text-white border-indigo-600'
                        : 'border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-300'
                    }`}
                  >
                    {p.label}
                  </button>
                ))}
              </div>
            </div>

            <div className="space-y-1.5">
              <div className="flex justify-between text-xs font-semibold">
                <span className="text-slate-600 dark:text-slate-300">Context Length (Prompt + Output Tokens)</span>
                <span className="font-mono text-indigo-500">{seqLen.toLocaleString()} tokens</span>
              </div>
              <input
                type="range"
                min={512}
                max={32768}
                step={512}
                value={seqLen}
                onChange={(e) => setSeqLen(Number(e.target.value))}
                className="w-full accent-indigo-600"
              />
            </div>

            <div className="space-y-1.5">
              <div className="flex justify-between text-xs font-semibold">
                <span className="text-slate-600 dark:text-slate-300">Concurrent In-Flight Requests (Batch Size)</span>
                <span className="font-mono text-indigo-500">{batchSize} reqs</span>
              </div>
              <input
                type="range"
                min={1}
                max={256}
                step={1}
                value={batchSize}
                onChange={(e) => setBatchSize(Number(e.target.value))}
                className="w-full accent-indigo-600"
              />
            </div>
          </div>

          <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
            <h2 className="text-base font-bold text-slate-900 dark:text-white">GPU VRAM & Fleet Sizing</h2>
            <div className="grid grid-cols-2 gap-3">
              {[
                { label: 'Model Weights VRAM', val: `${weightsGB.toFixed(1)} GB` },
                { label: 'KV-Cache / Token', val: `${(kvBytesPerToken / 1024).toFixed(1)} KB` },
                { label: 'KV-Cache / Request', val: `${kvPerReqMB.toFixed(1)} MB` },
                { label: 'Total Batch KV-Cache', val: `${totalKvGB.toFixed(1)} GB`, highlight: true },
                { label: 'Total VRAM Required', val: `${totalVramGB.toFixed(1)} GB`, highlight: true },
                { label: 'Min H100 (80GB) TP-Aligned', val: `${h100Count} GPUs (TP=${Math.min(8, h100Count)})`, highlight: true },
                { label: 'Est. Monthly GPU Cost', val: `$${Math.round(monthlyGpuCostUsd).toLocaleString()}/mo` },
                { label: 'PagedAttention Win', val: 'Saves ~60-80% KV waste' },
              ].map((stat) => (
                <div
                  key={stat.label}
                  className={`p-3.5 rounded-xl border ${
                    stat.highlight
                      ? 'border-indigo-500/40 bg-indigo-50/70 dark:bg-indigo-950/30'
                      : 'border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-950/50'
                  }`}
                >
                  <span className="block text-[11px] text-slate-500 dark:text-slate-400">{stat.label}</span>
                  <span className="block text-base font-mono font-bold text-slate-900 dark:text-white mt-0.5">
                    {stat.val}
                  </span>
                </div>
              ))}
            </div>
            <div className="p-3.5 rounded-xl bg-slate-100 dark:bg-slate-950 text-xs font-mono text-slate-600 dark:text-slate-400 space-y-1">
              <p>KV / token = 2 * n_layers * n_kv_heads * head_dim * precision_bytes</p>
              <p>Why GQA matters: Llama-3 70B uses 8 KV heads instead of 64, cutting KV-Cache 8x!</p>
            </div>
          </div>
        </div>
      )}

      {tab === 's3' && (
        <div className="grid lg:grid-cols-2 gap-6">
          <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-5">
            <h2 className="text-base font-bold text-slate-900 dark:text-white">Reed-Solomon Erasure Coding (k + m)</h2>

            <div className="space-y-1.5">
              <div className="flex justify-between text-xs font-semibold">
                <span className="text-slate-600 dark:text-slate-300">Raw Customer Data (Petabytes)</span>
                <span className="font-mono text-indigo-500">{rawDataPB} PB</span>
              </div>
              <input
                type="range"
                min={1}
                max={200}
                value={rawDataPB}
                onChange={(e) => setRawDataPB(Number(e.target.value))}
                className="w-full accent-indigo-600"
              />
            </div>

            <div className="space-y-1.5">
              <div className="flex justify-between text-xs font-semibold">
                <span className="text-slate-600 dark:text-slate-300">Data Shards (k)</span>
                <span className="font-mono text-indigo-500">{dataShardsK}</span>
              </div>
              <input
                type="range"
                min={4}
                max={16}
                value={dataShardsK}
                onChange={(e) => setDataShardsK(Number(e.target.value))}
                className="w-full accent-indigo-600"
              />
            </div>

            <div className="space-y-1.5">
              <div className="flex justify-between text-xs font-semibold">
                <span className="text-slate-600 dark:text-slate-300">Parity Shards (m)</span>
                <span className="font-mono text-indigo-500">{parityShardsM}</span>
              </div>
              <input
                type="range"
                min={2}
                max={8}
                value={parityShardsM}
                onChange={(e) => setParityShardsM(Number(e.target.value))}
                className="w-full accent-indigo-600"
              />
            </div>
          </div>

          <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
            <h2 className="text-base font-bold text-slate-900 dark:text-white">Erasure Coding vs 3x Replication</h2>
            <div className="grid grid-cols-2 gap-3">
              {[
                { label: 'EC Storage Multiplier', val: `${ecMultiplier.toFixed(2)}x`, highlight: true },
                { label: '3x Replication Multiplier', val: '3.00x' },
                { label: 'EC Physical Storage', val: `${ecStoredPB.toFixed(1)} PB`, highlight: true },
                { label: '3x Rep Physical Storage', val: `${rep3StoredPB.toFixed(1)} PB` },
                { label: 'Tolerable Shard Failures', val: `Up to ${parityShardsM} simultaneous`, highlight: true },
                { label: '3x Rep Tolerable Failures', val: 'Up to 2 simultaneous' },
                { label: 'Disk Capacity Saved', val: `${pbSaved.toFixed(1)} PB (${savingsPct.toFixed(0)}%)` },
                { label: 'Est. Annual Infra Savings', val: `$${annualSavingsUsdM.toFixed(2)}M / yr`, highlight: true },
              ].map((stat) => (
                <div
                  key={stat.label}
                  className={`p-3.5 rounded-xl border ${
                    stat.highlight
                      ? 'border-emerald-500/40 bg-emerald-50/70 dark:bg-emerald-950/25'
                      : 'border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-950/50'
                  }`}
                >
                  <span className="block text-[11px] text-slate-500 dark:text-slate-400">{stat.label}</span>
                  <span className="block text-base font-mono font-bold text-slate-900 dark:text-white mt-0.5">
                    {stat.val}
                  </span>
                </div>
              ))}
            </div>
            <div className="p-3.5 rounded-xl bg-slate-100 dark:bg-slate-950 text-xs font-mono text-slate-600 dark:text-slate-400">
              S3 Production Pattern: Land hot PUTs on 3x replicated open extents (~1 GB) for low write latency; seal and background-encode into RS({dataShardsK},{parityShardsM}) across AZs, then reclaim the 3 replicas.
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

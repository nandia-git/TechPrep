import React, { useState, useEffect } from 'react';
import { Play, Pause, RotateCcw, ClipboardCheck, Award } from 'lucide-react';

interface InterviewSimulatorViewProps {
  onSaveRubric: (key: string, scores: Record<string, number>) => void;
  savedRubrics: Record<string, { scores: Record<string, number>; updatedAt: string }>;
}

type Mode = 'hld45' | 'ood45' | 'mc90';

const MODES: Record<
  Mode,
  {
    label: string;
    totalSeconds: number;
    phases: { name: string; endMin: number; hint: string }[];
  }
> = {
  hld45: {
    label: '45-Min HLD Whiteboard',
    totalSeconds: 45 * 60,
    phases: [
      { name: '1. Scope, Verbs/Nouns/Adjectives', endMin: 6, hint: 'Clarify 3 functional verbs, SLAs, consistency, out-of-scope.' },
      { name: '2. Back-of-the-Envelope Math', endMin: 11, hint: 'Avg/Peak QPS, bandwidth, 5-yr storage, hot RAM.' },
      { name: '3. APIs, Schemas & Core HLD', endMin: 26, hint: 'REST/gRPC contracts, shard keys, trace Write & Read paths.' },
      { name: '4. SDE-3 Deep Dive & Failure Modes', endMin: 45, hint: 'Storage engine, hot keys, consensus/leases, partitions, pushback.' },
    ],
  },
  ood45: {
    label: '45-Min LLD Object Design',
    totalSeconds: 45 * 60,
    phases: [
      { name: '1. Scope & Threading Contract', endMin: 6, hint: 'Single-thread confined vs shared concurrent state?' },
      { name: '2. Domain Entities, Enums & Invariants', endMin: 15, hint: 'Nouns -> Entities/Value Objects. State the core invariant.' },
      { name: '3. Interfaces & Patterns', endMin: 28, hint: 'Strategy/State/Factory only where variation is real.' },
      { name: '4. Concurrency, Edge Cases & Mutation', endMin: 45, hint: 'Lock boundaries, defensive copies, requirement twist.' },
    ],
  },
  mc90: {
    label: '90-Min Java Machine Coding',
    totalSeconds: 90 * 60,
    phases: [
      { name: '1. Requirements & Concurrency Model', endMin: 10, hint: 'Read prompt carefully; list core invariants & edge cases.' },
      { name: '2. Package, Interfaces & Domain Models', endMin: 25, hint: 'Clean layering: model / repo / strategy / service.' },
      { name: '3. Core Logic & Thread-Safety', endMin: 65, hint: 'Compile early; protect compound invariants atomically.' },
      { name: '4. Stress Tests & Edge-Case Driver', endMin: 90, hint: 'Happy path, invalid inputs, CountDownLatch concurrency test.' },
    ],
  },
};

const DRAFT_KEY = 'sde3_academy_sim_draft_v1';

interface SimulatorDraft {
  mode: Mode;
  secondsLeft: number;
  running: boolean;
  savedAtMs: number;
  promptTitle: string;
  verbs: string;
  nouns: string;
  adjectives: string;
  invariants: string;
  rubricType: 'HLD' | 'LLD';
  scores: Record<string, number>;
}

function defaultScoresFor(type: 'HLD' | 'LLD'): Record<string, number> {
  return type === 'HLD' ? { S: 3, D: 3, F: 3, T: 3 } : { C: 3, T: 3, S: 3, E: 3 };
}

function loadDraft(): SimulatorDraft | null {
  try {
    const raw = sessionStorage.getItem(DRAFT_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as Partial<SimulatorDraft>;
    const mode: Mode = parsed.mode && MODES[parsed.mode] ? parsed.mode : 'hld45';
    const rubricType: 'HLD' | 'LLD' = parsed.rubricType === 'LLD' ? 'LLD' : 'HLD';
    let secondsLeft = typeof parsed.secondsLeft === 'number' ? parsed.secondsLeft : MODES[mode].totalSeconds;
    const running = Boolean(parsed.running);
    if (running && typeof parsed.savedAtMs === 'number') {
      const elapsedSec = Math.max(0, Math.floor((Date.now() - parsed.savedAtMs) / 1000));
      secondsLeft = Math.max(0, secondsLeft - elapsedSec);
    }
    return {
      mode,
      secondsLeft,
      running: running && secondsLeft > 0,
      savedAtMs: Date.now(),
      promptTitle: parsed.promptTitle ?? '',
      verbs: parsed.verbs ?? '',
      nouns: parsed.nouns ?? '',
      adjectives: parsed.adjectives ?? '',
      invariants: parsed.invariants ?? '',
      rubricType,
      scores: parsed.scores && Object.keys(parsed.scores).length > 0 ? parsed.scores : defaultScoresFor(rubricType),
    };
  } catch {
    return null;
  }
}

export const InterviewSimulatorView: React.FC<InterviewSimulatorViewProps> = ({
  onSaveRubric,
  savedRubrics,
}) => {
  const [initialDraft] = useState<SimulatorDraft | null>(loadDraft);
  const [mode, setMode] = useState<Mode>(initialDraft?.mode ?? 'hld45');
  const [secondsLeft, setSecondsLeft] = useState(initialDraft?.secondsLeft ?? MODES.hld45.totalSeconds);
  const [running, setRunning] = useState(initialDraft?.running ?? false);

  // Blank-page canvas state
  const [promptTitle, setPromptTitle] = useState(initialDraft?.promptTitle ?? '');
  const [verbs, setVerbs] = useState(initialDraft?.verbs ?? '');
  const [nouns, setNouns] = useState(initialDraft?.nouns ?? '');
  const [adjectives, setAdjectives] = useState(initialDraft?.adjectives ?? '');
  const [invariants, setInvariants] = useState(initialDraft?.invariants ?? '');

  // Rubric state (1-4 scale)
  const [rubricType, setRubricType] = useState<'HLD' | 'LLD'>(initialDraft?.rubricType ?? 'HLD');
  const [scores, setScores] = useState<Record<string, number>>(
    initialDraft?.scores ?? defaultScoresFor('HLD')
  );
  const [savedToast, setSavedToast] = useState(false);

  const handleModeChange = (nextMode: Mode) => {
    if (nextMode === mode) return;
    setMode(nextMode);
    setRunning(false);
    setSecondsLeft(MODES[nextMode].totalSeconds);
    const nextRubric: 'HLD' | 'LLD' = nextMode === 'hld45' ? 'HLD' : 'LLD';
    if (nextRubric !== rubricType) {
      setRubricType(nextRubric);
      setScores(defaultScoresFor(nextRubric));
    }
  };

  const handleRubricTypeChange = (nextType: 'HLD' | 'LLD') => {
    if (nextType === rubricType) return;
    setRubricType(nextType);
    setScores(defaultScoresFor(nextType));
  };

  useEffect(() => {
    try {
      const draft: SimulatorDraft = {
        mode,
        secondsLeft,
        running,
        savedAtMs: Date.now(),
        promptTitle,
        verbs,
        nouns,
        adjectives,
        invariants,
        rubricType,
        scores,
      };
      sessionStorage.setItem(DRAFT_KEY, JSON.stringify(draft));
    } catch {
      // ignore storage errors
    }
  }, [mode, secondsLeft, running, promptTitle, verbs, nouns, adjectives, invariants, rubricType, scores]);

  useEffect(() => {
    if (!running) return;
    const id = setInterval(() => {
      setSecondsLeft((s) => (s > 0 ? s - 1 : 0));
    }, 1000);
    return () => clearInterval(id);
  }, [running]);

  const currentMode = MODES[mode];
  const elapsedMin = (currentMode.totalSeconds - secondsLeft) / 60;
  const mins = Math.floor(secondsLeft / 60);
  const secs = secondsLeft % 60;

  const rubricItems =
    rubricType === 'HLD'
      ? [
          { key: 'S', name: 'S — Scale & Capacity Math', desc: 'Realistic peak QPS, bandwidth, storage, and hot working set.' },
          { key: 'D', name: 'D — Data Modeling & Storage', desc: 'Justified B+Tree vs LSM, shard keys, single source of truth.' },
          { key: 'F', name: 'F — Failure Resilience', desc: 'Idempotency, retries+jitter, timeouts, fault domains, recovery.' },
          { key: 'T', name: 'T — Trade-offs & Defense', desc: 'Every box justified by an SLA; clear PACELC & cost defense.' },
        ]
      : [
          { key: 'C', name: 'C — Clean Architecture & SOLID', desc: 'Cohesive classes, pure DI, no God classes or over-engineering.' },
          { key: 'T', name: 'T — Thread-Safety & Concurrency', desc: 'Compound invariants atomic, memory visibility, tested under races.' },
          { key: 'S', name: 'S — State & Error Robustness', desc: 'Valid state transitions, defensive copying, boundary rejections.' },
          { key: 'E', name: 'E — Extensibility & Testability', desc: 'Pluggable strategies survive mid-interview requirement pivots.' },
        ];

  const totalScore = Object.values(scores).reduce((a, b) => a + b, 0);
  const badge =
    totalScore >= 15
      ? 'L6+ / Staff Ready'
      : totalScore >= 12
      ? '1 Cr+ SDE-3 (L5) Ready'
      : totalScore >= 9
      ? 'SDE-2 / Borderline L5'
      : 'Needs Rework';

  const handleSaveScorecard = () => {
    const baseLabel = `${rubricType}: ${promptTitle.trim() || 'Practice Drill'}`;
    let key = baseLabel;
    let attempt = 2;
    while (Object.prototype.hasOwnProperty.call(savedRubrics, key)) {
      key = `${baseLabel} (#${attempt})`;
      attempt += 1;
    }
    onSaveRubric(key, { ...scores });
    setSavedToast(true);
    setTimeout(() => setSavedToast(false), 2000);
  };

  return (
    <div className="max-w-5xl mx-auto space-y-6 pb-16">
      <div>
        <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 dark:text-white">
          Interview Simulator & Blank-Page Canvas
        </h1>
        <p className="text-sm text-slate-600 dark:text-slate-400 mt-1">
          Practice real 45-minute HLD / OOD and 90-minute Java Machine Coding time-boxing with C-T-S-E & S-D-F-T self-grading.
        </p>
      </div>

      {/* Mode Selector + Timer */}
      <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-5">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex flex-wrap gap-2">
            {(Object.keys(MODES) as Mode[]).map((mKey) => (
              <button
                key={mKey}
                onClick={() => handleModeChange(mKey)}
                className={`px-3.5 py-2 rounded-lg text-xs font-semibold border transition ${
                  mode === mKey
                    ? 'bg-indigo-600 text-white border-indigo-600'
                    : 'border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-300'
                }`}
              >
                {MODES[mKey].label}
              </button>
            ))}
          </div>

          <div className="flex items-center gap-3">
            <span className="text-3xl font-mono font-extrabold text-slate-900 dark:text-white tabular-nums">
              {String(mins).padStart(2, '0')}:{String(secs).padStart(2, '0')}
            </span>
            <button
              onClick={() => setRunning((r) => !r)}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg text-xs font-semibold bg-indigo-600 hover:bg-indigo-500 text-white transition"
            >
              {running ? <Pause className="w-4 h-4" /> : <Play className="w-4 h-4" />}
              {running ? 'Pause' : 'Start'}
            </button>
            <button
              onClick={() => {
                setRunning(false);
                setSecondsLeft(currentMode.totalSeconds);
              }}
              className="p-2 rounded-lg border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
              title="Reset Timer"
            >
              <RotateCcw className="w-4 h-4" />
            </button>
          </div>
        </div>

        <div className="grid sm:grid-cols-4 gap-3">
          {currentMode.phases.map((p, idx) => {
            const prevEnd = idx === 0 ? 0 : currentMode.phases[idx - 1].endMin;
            const isCurrent = elapsedMin >= prevEnd && elapsedMin < p.endMin;
            const isPast = elapsedMin >= p.endMin;
            return (
              <div
                key={p.name}
                className={`p-3.5 rounded-xl border transition ${
                  isCurrent
                    ? 'border-indigo-500 bg-indigo-50/70 dark:bg-indigo-950/35 ring-1 ring-indigo-500/40'
                    : isPast
                    ? 'border-emerald-500/30 bg-emerald-50/30 dark:bg-emerald-950/15 opacity-75'
                    : 'border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-950/40'
                }`}
              >
                <div className="flex items-center justify-between text-[11px] font-mono text-slate-500 dark:text-slate-400">
                  <span>{prevEnd}-{p.endMin}m</span>
                  {isCurrent && <span className="text-indigo-500 font-bold">ACTIVE</span>}
                </div>
                <p className="text-xs font-bold text-slate-900 dark:text-slate-100 mt-1">{p.name}</p>
                <p className="text-[11px] text-slate-600 dark:text-slate-400 mt-1 leading-snug">{p.hint}</p>
              </div>
            );
          })}
        </div>
      </div>

      {/* Blank-Page Linguistic Decomposition Canvas */}
      <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="text-base font-bold text-slate-900 dark:text-white">
            Blank-Page Linguistic Decomposition Scratchpad
          </h2>
          <input
            type="text"
            value={promptTitle}
            onChange={(e) => setPromptTitle(e.target.value)}
            placeholder="Problem title (e.g. Design S3 / BookMyShow LLD)..."
            className="px-3 py-1.5 rounded-lg text-xs border border-slate-300 dark:border-slate-700 bg-slate-50 dark:bg-slate-950 text-slate-800 dark:text-slate-200 w-72 focus:outline-none focus:ring-2 focus:ring-indigo-500"
          />
        </div>

        <div className="grid sm:grid-cols-2 gap-4">
          {[
            { label: 'Verbs -> APIs & Use Cases', val: verbs, set: setVerbs, ph: 'e.g., PUT object, GET object, Multipart Upload, Reserve Seat...' },
            { label: 'Nouns -> Entities & Single Source of Truth', val: nouns, set: setNouns, ph: 'e.g., Bucket, ObjectMetadata (Raft), ExtentChunk (Data Plane)...' },
            { label: 'Adjectives -> NFRs & Justified Components', val: adjectives, set: setAdjectives, ph: 'e.g., 11 9s durability -> Erasure Coding; <50ms p99 -> Redis Cache...' },
            { label: 'Non-Negotiable Invariants', val: invariants, set: setInvariants, ph: 'e.g., At most 1 confirmed booking per seat; credits == debits...' },
          ].map((box) => (
            <div key={box.label}>
              <label className="block text-xs font-semibold text-slate-600 dark:text-slate-300 mb-1.5">
                {box.label}
              </label>
              <textarea
                rows={3}
                value={box.val}
                onChange={(e) => box.set(e.target.value)}
                placeholder={box.ph}
                className="w-full rounded-lg border border-slate-300 dark:border-slate-700 bg-slate-50 dark:bg-slate-950 p-3 text-xs font-mono text-slate-800 dark:text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500"
              />
            </div>
          ))}
        </div>
      </div>

      {/* C-T-S-E / S-D-F-T Self-Grading Rubric */}
      <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="text-base font-bold text-slate-900 dark:text-white flex items-center gap-2">
              <ClipboardCheck className="w-4 h-4 text-indigo-500" />
              Self-Grading Scorecard ({rubricType === 'HLD' ? 'S-D-F-T' : 'C-T-S-E'} Rubric)
            </h2>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Rate each dimension 1 (Weak) to 4 (Staff Bar).
            </p>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={() => handleRubricTypeChange('HLD')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold ${
                rubricType === 'HLD' ? 'bg-indigo-600 text-white' : 'bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300'
              }`}
            >
              HLD (S-D-F-T)
            </button>
            <button
              onClick={() => handleRubricTypeChange('LLD')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold ${
                rubricType === 'LLD' ? 'bg-indigo-600 text-white' : 'bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300'
              }`}
            >
              LLD (C-T-S-E)
            </button>
          </div>
        </div>

        <div className="space-y-3">
          {rubricItems.map((item) => (
            <div
              key={item.key}
              className="flex flex-wrap items-center justify-between gap-3 p-3.5 rounded-xl bg-slate-50 dark:bg-slate-950/60 border border-slate-200 dark:border-slate-800"
            >
              <div>
                <p className="text-sm font-semibold text-slate-900 dark:text-slate-100">{item.name}</p>
                <p className="text-xs text-slate-500 dark:text-slate-400">{item.desc}</p>
              </div>
              <div className="flex items-center gap-1.5">
                {[1, 2, 3, 4].map((val) => (
                  <button
                    key={val}
                    onClick={() => setScores((prev) => ({ ...prev, [item.key]: val }))}
                    className={`w-9 h-9 rounded-lg text-xs font-mono font-bold border transition ${
                      scores[item.key] === val
                        ? 'bg-indigo-600 text-white border-indigo-600'
                        : 'border-slate-300 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:border-indigo-400'
                    }`}
                  >
                    {val}
                  </button>
                ))}
              </div>
            </div>
          ))}
        </div>

        <div className="flex flex-wrap items-center justify-between gap-3 pt-2">
          <div className="flex items-center gap-2 text-sm font-bold text-slate-900 dark:text-white">
            <Award className="w-5 h-5 text-emerald-500" />
            Score: {totalScore}/16 — <span className="text-indigo-600 dark:text-indigo-400">{badge}</span>
          </div>
          <button
            onClick={handleSaveScorecard}
            className="px-4 py-2 rounded-lg text-xs font-semibold bg-emerald-600 hover:bg-emerald-500 text-white transition"
          >
            {savedToast ? 'Saved to History!' : 'Save Scorecard'}
          </button>
        </div>

        {Object.keys(savedRubrics).length > 0 && (
          <div className="pt-4 border-t border-slate-200 dark:border-slate-800">
            <p className="text-xs font-bold uppercase tracking-wider text-slate-500 mb-2">Recent Mock Attempts</p>
            <div className="grid sm:grid-cols-2 gap-2">
              {Object.entries(savedRubrics).map(([k, v]) => {
                const sum = Object.values(v.scores).reduce((a, b) => a + b, 0);
                return (
                  <div
                    key={k}
                    className="flex items-center justify-between px-3 py-2 rounded-lg bg-slate-100 dark:bg-slate-800/70 text-xs"
                  >
                    <span className="font-medium text-slate-800 dark:text-slate-200 truncate">{k}</span>
                    <span className="font-mono font-bold text-indigo-600 dark:text-indigo-400">{sum}/16</span>
                  </div>
                );
              })}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

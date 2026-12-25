import React, { useState, useMemo } from 'react';
import type { Lesson, Track, UserProgress } from '../types/curriculum';
import {
  CheckCircle2,
  Clock,
  Sparkles,
  Calculator,
  Timer,
  Wrench,
  ArrowRight,
  RotateCcw,
  Bookmark,
  Trophy,
  Building2,
} from 'lucide-react';

interface DashboardViewProps {
  tracks: Track[];
  lessons: Lesson[];
  progress: UserProgress;
  onSelectLesson: (lessonId: string) => void;
  onNavigateTool: (view: 'calculators' | 'simulator' | 'tooling') => void;
}

const FEATURED_COMPANIES = [
  'All',
  'Google',
  'Uber',
  'Amazon',
  'Stripe',
  'Atlassian',
  'Razorpay',
  'Flipkart',
  'Swiggy',
  'PhonePe',
  'Databricks',
  'Rubrik',
];

export const DashboardView: React.FC<DashboardViewProps> = ({
  tracks,
  lessons,
  progress,
  onSelectLesson,
  onNavigateTool,
}) => {
  const [selectedCompany, setSelectedCompany] = useState('All');

  const completedCount = Object.keys(progress.completedLessons).length;
  const totalCount = lessons.length;
  const pct = totalCount > 0 ? Math.round((completedCount / totalCount) * 100) : 0;

  const avgQuizPct = useMemo(() => {
    const entries = Object.values(progress.quizScores);
    if (entries.length === 0) return null;
    const sum = entries.reduce((acc, e) => acc + e.score / Math.max(1, e.total), 0);
    return Math.round((sum / entries.length) * 100);
  }, [progress.quizScores]);

  // Spaced retrieval due (>= 3 days after completion)
  const retrievalDue = useMemo(() => {
    const now = Date.now();
    return lessons.filter((l) => {
      const doneAt = progress.completedLessons[l.id];
      if (!doneAt) return false;
      const days = (now - new Date(doneAt).getTime()) / (1000 * 60 * 60 * 24);
      return days >= 3;
    });
  }, [lessons, progress.completedLessons]);

  const filteredLessons = useMemo(() => {
    if (selectedCompany === 'All') return [];
    return lessons.filter((l) =>
      l.companies.some((c) => c.toLowerCase().includes(selectedCompany.toLowerCase()))
    );
  }, [lessons, selectedCompany]);

  const nextLesson = useMemo(() => {
    return lessons.find((l) => !progress.completedLessons[l.id]) || lessons[0];
  }, [lessons, progress.completedLessons]);

  return (
    <div className="max-w-6xl mx-auto space-y-8 pb-16">
      {/* Hero Banner */}
      <div className="relative overflow-hidden rounded-3xl border border-indigo-500/30 bg-gradient-to-br from-indigo-950 via-slate-900 to-slate-950 p-7 sm:p-9 text-white shadow-xl">
        <div className="relative z-10 max-w-3xl space-y-4">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/20 border border-indigo-400/30 text-indigo-200 text-xs font-semibold">
            <Sparkles className="w-3.5 h-3.5" />
            1 Cr+ Indian SDE-3 / L5-L6 Mastery Platform · Java 17 + HLD + S3 + AI Systems
          </div>
          <h1 className="text-3xl sm:text-4xl font-extrabold tracking-tight leading-tight">
            Crack Tier-1 SDE-3 HLD & LLD Interviews From a Blank Page
          </h1>
          <p className="text-sm sm:text-base text-slate-300 leading-relaxed">
            {lessons.length} instructor-led tutorials across 7 tracks — complete with live Mermaid diagrams, compiled & concurrency-tested Java 17 machine-coding labs, Bar-Raiser pushback drills, S3/Object Storage internals, and 2026 AI/LLM system design.
          </p>
          <div className="flex flex-wrap items-center gap-3 pt-1">
            {nextLesson && (
              <button
                onClick={() => onSelectLesson(nextLesson.id)}
                className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-indigo-500 hover:bg-indigo-400 text-white text-sm font-bold shadow-lg shadow-indigo-500/25 transition"
              >
                {completedCount === 0 ? 'Start Lesson 01' : `Continue: ${nextLesson.title}`}
                <ArrowRight className="w-4 h-4" />
              </button>
            )}
            <button
              onClick={() => onNavigateTool('simulator')}
              className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-white/10 hover:bg-white/15 border border-white/15 text-white text-sm font-semibold transition"
            >
              <Timer className="w-4 h-4" />
              Launch Mock Timer
            </button>
          </div>
        </div>
      </div>

      {/* Mastery Stats + Quick Tools */}
      <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="p-5 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500 dark:text-slate-400">
            <span>Curriculum Mastery</span>
            <Trophy className="w-4 h-4 text-amber-500" />
          </div>
          <p className="text-2xl font-extrabold font-mono text-slate-900 dark:text-white mt-2">
            {completedCount}/{totalCount} <span className="text-sm text-indigo-500">({pct}%)</span>
          </p>
          <div className="w-full h-2 rounded-full bg-slate-200 dark:bg-slate-800 mt-3 overflow-hidden">
            <div className="h-full bg-indigo-600 rounded-full transition-all" style={{ width: `${pct}%` }} />
          </div>
        </div>

        <div className="p-5 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500 dark:text-slate-400">
            <span>Average Quiz Score</span>
            <CheckCircle2 className="w-4 h-4 text-emerald-500" />
          </div>
          <p className="text-2xl font-extrabold font-mono text-slate-900 dark:text-white mt-2">
            {avgQuizPct !== null ? `${avgQuizPct}%` : '—'}
          </p>
          <p className="text-xs text-slate-500 mt-1">
            {Object.keys(progress.quizScores).length} quizzes graded
          </p>
        </div>

        <button
          onClick={() => onNavigateTool('calculators')}
          className="text-left p-5 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 hover:border-indigo-500 transition group"
        >
          <div className="flex items-center justify-between text-xs font-semibold text-indigo-600 dark:text-indigo-400">
            <span>Interactive Tool</span>
            <Calculator className="w-4 h-4" />
          </div>
          <p className="text-base font-bold text-slate-900 dark:text-white mt-2 group-hover:text-indigo-500 transition">
            Capacity, KV-Cache & S3 Math
          </p>
          <p className="text-xs text-slate-500 mt-1">HLD QPS, GPU VRAM, Erasure Coding</p>
        </button>

        <button
          onClick={() => onNavigateTool('tooling')}
          className="text-left p-5 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 hover:border-indigo-500 transition group"
        >
          <div className="flex items-center justify-between text-xs font-semibold text-indigo-600 dark:text-indigo-400">
            <span>Reference</span>
            <Wrench className="w-4 h-4" />
          </div>
          <p className="text-base font-bold text-slate-900 dark:text-white mt-2 group-hover:text-indigo-500 transition">
            Tooling & Cheatsheets
          </p>
          <p className="text-xs text-slate-500 mt-1">Excalidraw, Latency Numbers, Docker</p>
        </button>
      </div>

      {/* Spaced Retrieval Queue */}
      {retrievalDue.length > 0 && (
        <div className="p-5 rounded-2xl border border-amber-300/60 dark:border-amber-800/60 bg-amber-50/70 dark:bg-amber-950/20 space-y-3">
          <div className="flex items-center gap-2 text-sm font-bold text-amber-800 dark:text-amber-300">
            <RotateCcw className="w-4 h-4" />
            Spaced Retrieval Due ({retrievalDue.length} lessons completed 3+ days ago)
          </div>
          <div className="flex flex-wrap gap-2">
            {retrievalDue.map((l) => (
              <button
                key={l.id}
                onClick={() => onSelectLesson(l.id)}
                className="px-3 py-1.5 rounded-lg text-xs font-semibold bg-white dark:bg-slate-900 border border-amber-300 dark:border-amber-800 text-slate-800 dark:text-slate-200 hover:border-indigo-500"
              >
                #{l.number} {l.title}
              </button>
            ))}
          </div>
        </div>
      )}

      {/* Bookmarks */}
      {progress.bookmarks.length > 0 && (
        <div className="p-5 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-3">
          <div className="flex items-center gap-2 text-sm font-bold text-slate-900 dark:text-white">
            <Bookmark className="w-4 h-4 text-indigo-500" />
            Bookmarked Lessons
          </div>
          <div className="flex flex-wrap gap-2">
            {progress.bookmarks.map((id) => {
              const l = lessons.find((x) => x.id === id);
              if (!l) return null;
              return (
                <button
                  key={id}
                  onClick={() => onSelectLesson(id)}
                  className="px-3 py-1.5 rounded-lg text-xs font-semibold bg-indigo-50 dark:bg-indigo-950/40 border border-indigo-200 dark:border-indigo-800 text-indigo-700 dark:text-indigo-300 hover:bg-indigo-100"
                >
                  #{l.number} {l.title}
                </button>
              );
            })}
          </div>
        </div>
      )}

      {/* Company Filter */}
      <div className="space-y-3">
        <div className="flex items-center gap-2 text-sm font-bold text-slate-900 dark:text-white">
          <Building2 className="w-4 h-4 text-indigo-500" />
          Filter High-Frequency Lessons by Target Company
        </div>
        <div className="flex flex-wrap gap-2">
          {FEATURED_COMPANIES.map((c) => (
            <button
              key={c}
              onClick={() => setSelectedCompany(c)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold border transition ${
                selectedCompany === c
                  ? 'bg-indigo-600 text-white border-indigo-600'
                  : 'border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 text-slate-700 dark:text-slate-300 hover:border-indigo-400'
              }`}
            >
              {c}
            </button>
          ))}
        </div>

        {selectedCompany !== 'All' && (
          <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-3 pt-2">
            {filteredLessons.map((l) => (
              <button
                key={l.id}
                onClick={() => onSelectLesson(l.id)}
                className="text-left p-4 rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 hover:border-indigo-500 transition"
              >
                <div className="flex items-center justify-between text-[11px] font-mono text-indigo-500">
                  <span>LESSON {String(l.number).padStart(2, '0')}</span>
                  <span>{l.difficulty}</span>
                </div>
                <p className="text-sm font-bold text-slate-900 dark:text-white mt-1">{l.title}</p>
                <p className="text-xs text-slate-500 dark:text-slate-400 mt-1 line-clamp-2">{l.subtitle}</p>
              </button>
            ))}
          </div>
        )}
      </div>

      {/* Tracks Grid */}
      <div className="space-y-4">
        <h2 className="text-xl font-extrabold text-slate-900 dark:text-white">
          Complete 7-Track Curriculum
        </h2>
        <div className="grid md:grid-cols-2 gap-5">
          {tracks.map((track) => {
            const trackLessons = lessons.filter((l) => l.trackId === track.id);
            const done = trackLessons.filter((l) => progress.completedLessons[l.id]).length;
            const tPct = trackLessons.length > 0 ? Math.round((done / trackLessons.length) * 100) : 0;

            return (
              <div
                key={track.id}
                className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 p-5 flex flex-col justify-between shadow-sm"
              >
                <div>
                  <div className="flex items-center justify-between gap-2 mb-2">
                    <span className="text-[11px] font-mono font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-indigo-500/15 text-indigo-600 dark:text-indigo-300">
                      {track.badge}
                    </span>
                    <span className="text-xs font-mono text-slate-500">
                      {done}/{trackLessons.length} done ({tPct}%)
                    </span>
                  </div>
                  <h3 className="text-lg font-bold text-slate-900 dark:text-white">{track.title}</h3>
                  <p className="text-xs text-slate-600 dark:text-slate-400 mt-1 leading-relaxed">
                    {track.description}
                  </p>

                  <div className="mt-4 space-y-1.5">
                    {trackLessons.map((l) => {
                      const isDone = !!progress.completedLessons[l.id];
                      return (
                        <button
                          key={l.id}
                          onClick={() => onSelectLesson(l.id)}
                          className="w-full flex items-center justify-between gap-2 px-3 py-2 rounded-lg text-left text-xs hover:bg-slate-100 dark:hover:bg-slate-800/80 transition group"
                        >
                          <div className="flex items-center gap-2 min-w-0">
                            <CheckCircle2
                              className={`w-3.5 h-3.5 shrink-0 ${
                                isDone ? 'text-emerald-500' : 'text-slate-300 dark:text-slate-700'
                              }`}
                            />
                            <span className="font-mono text-slate-400">
                              {String(l.number).padStart(2, '0')}
                            </span>
                            <span className="font-medium text-slate-800 dark:text-slate-200 group-hover:text-indigo-500 truncate">
                              {l.title}
                            </span>
                          </div>
                          <span className="inline-flex items-center gap-1 text-[10px] text-slate-400 shrink-0">
                            <Clock className="w-3 h-3" />
                            {l.estimatedMinutes}m
                          </span>
                        </button>
                      );
                    })}
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};

import React, { useState, useEffect } from 'react';
import type { Lesson, Callout } from '../types/curriculum';
import { MermaidDiagram } from './MermaidDiagram';
import { CodeBlock, MultiFileCodeViewer } from './CodeBlock';
import { QuizEngine } from './QuizEngine';
import { PushbackDrill } from './PushbackDrill';
import { RichText } from './RichText';
import {
  CheckCircle2,
  Circle,
  Bookmark,
  Clock,
  Building2,
  BookOpen,
  GitBranch,
  Layers,
  Terminal,
  HelpCircle,
  Flame,
  ChevronLeft,
  ChevronRight,
  Lightbulb,
  AlertOctagon,
  ShieldCheck,
  Calculator,
  StickyNote,
  Copy,
  Check,
} from 'lucide-react';

interface LessonViewProps {
  lesson: Lesson;
  trackTitle: string;
  darkMode: boolean;
  isCompleted: boolean;
  isBookmarked: boolean;
  quizScore?: { score: number; total: number };
  note: string;
  onToggleComplete: () => void;
  onToggleBookmark: () => void;
  onQuizComplete: (score: number, total: number) => void;
  onUpdateNote: (text: string) => void;
  onPrev?: () => void;
  onNext?: () => void;
  prevTitle?: string;
  nextTitle?: string;
}

type TabKey = 'walkthrough' | 'diagrams' | 'ladder' | 'lab' | 'quiz' | 'pushback';

const CalloutBox: React.FC<{ callout: Callout }> = ({ callout }) => {
  const styles: Record<Callout['type'], { wrap: string; title: string; icon: React.ReactNode }> = {
    tip: {
      wrap: 'bg-indigo-50 dark:bg-indigo-950/30 border-indigo-200 dark:border-indigo-900/60',
      title: 'text-indigo-700 dark:text-indigo-300',
      icon: <Lightbulb className="w-4 h-4 shrink-0" />,
    },
    redflag: {
      wrap: 'bg-rose-50 dark:bg-rose-950/30 border-rose-200 dark:border-rose-900/60',
      title: 'text-rose-700 dark:text-rose-300',
      icon: <AlertOctagon className="w-4 h-4 shrink-0" />,
    },
    invariant: {
      wrap: 'bg-emerald-50 dark:bg-emerald-950/30 border-emerald-200 dark:border-emerald-900/60',
      title: 'text-emerald-700 dark:text-emerald-300',
      icon: <ShieldCheck className="w-4 h-4 shrink-0" />,
    },
    math: {
      wrap: 'bg-amber-50 dark:bg-amber-950/30 border-amber-200 dark:border-amber-900/60',
      title: 'text-amber-700 dark:text-amber-300',
      icon: <Calculator className="w-4 h-4 shrink-0" />,
    },
    company: {
      wrap: 'bg-sky-50 dark:bg-sky-950/30 border-sky-200 dark:border-sky-900/60',
      title: 'text-sky-700 dark:text-sky-300',
      icon: <Building2 className="w-4 h-4 shrink-0" />,
    },
  };
  const s = styles[callout.type];
  return (
    <div className={`p-4 rounded-xl border ${s.wrap}`}>
      <div className={`flex items-center gap-2 text-xs font-bold uppercase tracking-wider mb-1.5 ${s.title}`}>
        {s.icon}
        {callout.title}
      </div>
      <p className="text-sm text-slate-700 dark:text-slate-300 leading-relaxed whitespace-pre-line">
        <RichText text={callout.body} />
      </p>
    </div>
  );
};

export const LessonView: React.FC<LessonViewProps> = ({
  lesson,
  trackTitle,
  darkMode,
  isCompleted,
  isBookmarked,
  quizScore,
  note,
  onToggleComplete,
  onToggleBookmark,
  onQuizComplete,
  onUpdateNote,
  onPrev,
  onNext,
  prevTitle,
  nextTitle,
}) => {
  const [activeTab, setActiveTab] = useState<TabKey>('walkthrough');
  const [checkedLabItems, setCheckedLabItems] = useState<Record<number, boolean>>({});
  const [showNotes, setShowNotes] = useState(false);
  const [copiedCmd, setCopiedCmd] = useState(false);

  useEffect(() => {
    setActiveTab('walkthrough');
    setCheckedLabItems({});
  }, [lesson.id]);

  const diffBadge =
    lesson.difficulty === 'Staff / L6+'
      ? 'bg-purple-500/15 text-purple-600 dark:text-purple-300 border-purple-500/30'
      : lesson.difficulty === 'SDE-3 Core'
      ? 'bg-indigo-500/15 text-indigo-600 dark:text-indigo-300 border-indigo-500/30'
      : 'bg-emerald-500/15 text-emerald-600 dark:text-emerald-300 border-emerald-500/30';

  const tabs: { key: TabKey; label: string; icon: React.ReactNode; count?: number }[] = [
    { key: 'walkthrough', label: 'Walkthrough', icon: <BookOpen className="w-4 h-4" />, count: lesson.steps.length },
    { key: 'diagrams', label: 'Diagrams', icon: <GitBranch className="w-4 h-4" />, count: lesson.diagrams.length },
    { key: 'ladder', label: 'L4 / L5 / L6+', icon: <Layers className="w-4 h-4" /> },
    { key: 'lab', label: 'Hands-On Lab', icon: <Terminal className="w-4 h-4" />, count: lesson.handsOnLab.files.length > 0 ? lesson.handsOnLab.files.length : undefined },
    { key: 'quiz', label: 'Quiz', icon: <HelpCircle className="w-4 h-4" />, count: lesson.quiz.length },
    { key: 'pushback', label: 'Pushback Drill', icon: <Flame className="w-4 h-4" />, count: lesson.pushbacks.length },
  ];

  const copyRunCommand = () => {
    if (!lesson.handsOnLab.runCommand) return;
    navigator.clipboard.writeText(lesson.handsOnLab.runCommand);
    setCopiedCmd(true);
    setTimeout(() => setCopiedCmd(false), 1800);
  };

  return (
    <div className="max-w-5xl mx-auto pb-16">
      {/* Header Card */}
      <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/80 p-6 mb-6 shadow-sm">
        <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
          <div className="flex flex-wrap items-center gap-2">
            <span className="text-xs font-mono font-semibold text-indigo-600 dark:text-indigo-400">
              LESSON {String(lesson.number).padStart(2, '0')} · {trackTitle.toUpperCase()}
            </span>
            <span className={`text-[11px] font-semibold px-2.5 py-0.5 rounded-full border ${diffBadge}`}>
              {lesson.difficulty}
            </span>
            <span className="inline-flex items-center gap-1 text-xs text-slate-500 dark:text-slate-400">
              <Clock className="w-3.5 h-3.5" />
              {lesson.estimatedMinutes} min
            </span>
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={() => setShowNotes((v) => !v)}
              className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-medium border transition ${
                showNotes || note
                  ? 'border-amber-400/50 bg-amber-500/10 text-amber-600 dark:text-amber-300'
                  : 'border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
            >
              <StickyNote className="w-3.5 h-3.5" />
              Notes
            </button>
            <button
              onClick={onToggleBookmark}
              className={`p-2 rounded-lg border transition ${
                isBookmarked
                  ? 'border-indigo-500 bg-indigo-500/15 text-indigo-500'
                  : 'border-slate-200 dark:border-slate-700 text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
              title="Bookmark lesson"
            >
              <Bookmark className={`w-4 h-4 ${isBookmarked ? 'fill-current' : ''}`} />
            </button>
            <button
              onClick={onToggleComplete}
              className={`inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-lg text-xs font-semibold transition ${
                isCompleted
                  ? 'bg-emerald-600 hover:bg-emerald-500 text-white'
                  : 'bg-slate-900 dark:bg-indigo-600 hover:bg-slate-800 dark:hover:bg-indigo-500 text-white'
              }`}
            >
              {isCompleted ? <CheckCircle2 className="w-4 h-4" /> : <Circle className="w-4 h-4" />}
              {isCompleted ? 'Completed' : 'Mark Complete'}
            </button>
          </div>
        </div>

        <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight text-slate-900 dark:text-white">
          {lesson.title}
        </h1>
        <p className="text-sm sm:text-base text-slate-600 dark:text-slate-300 mt-1.5">
          {lesson.subtitle}
        </p>

        <div className="mt-4 p-3.5 rounded-xl bg-indigo-50/70 dark:bg-indigo-950/30 border border-indigo-200/80 dark:border-indigo-900/60">
          <span className="text-[11px] font-bold uppercase tracking-wider text-indigo-600 dark:text-indigo-400">
            One-Line SDE-3 Takeaway:{' '}
          </span>
          <span className="text-sm font-medium text-slate-800 dark:text-slate-200">
            <RichText text={lesson.oneLineTakeaway} />
          </span>
        </div>

        <div className="flex flex-wrap items-center gap-1.5 mt-4">
          <span className="text-[11px] font-semibold text-slate-500 dark:text-slate-400 mr-1">
            Asked at:
          </span>
          {lesson.companies.map((c) => (
            <span
              key={c}
              className="text-[11px] font-medium px-2 py-0.5 rounded-md bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 border border-slate-200 dark:border-slate-700"
            >
              {c}
            </span>
          ))}
        </div>

        {showNotes && (
          <div className="mt-4 pt-4 border-t border-slate-200 dark:border-slate-800">
            <label className="block text-xs font-semibold text-slate-600 dark:text-slate-300 mb-1.5">
              Personal Study Notes (auto-saved to browser storage)
            </label>
            <textarea
              value={note}
              onChange={(e) => onUpdateNote(e.target.value)}
              rows={3}
              placeholder="Write your key takeaways, mistakes from blank-page attempt, or questions to revisit..."
              className="w-full rounded-lg border border-slate-300 dark:border-slate-700 bg-slate-50 dark:bg-slate-950 p-3 text-sm text-slate-800 dark:text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500"
            />
          </div>
        )}
      </div>

      {/* Navigation Tabs */}
      <div className="flex flex-wrap gap-1.5 mb-6 p-1.5 rounded-xl bg-slate-100 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 sticky top-3 z-20 backdrop-blur">
        {tabs.map((tab) => {
          const active = activeTab === tab.key;
          return (
            <button
              key={tab.key}
              onClick={() => setActiveTab(tab.key)}
              className={`flex-1 min-w-[110px] inline-flex items-center justify-center gap-1.5 px-3 py-2 rounded-lg text-xs font-semibold transition ${
                active
                  ? 'bg-white dark:bg-indigo-600 text-indigo-600 dark:text-white shadow-sm'
                  : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-slate-200'
              }`}
            >
              {tab.icon}
              <span>{tab.label}</span>
              {tab.count !== undefined && (
                <span
                  className={`text-[10px] px-1.5 py-0.5 rounded-full ${
                    active
                      ? 'bg-indigo-100 dark:bg-indigo-500/40 text-indigo-700 dark:text-white'
                      : 'bg-slate-200 dark:bg-slate-800 text-slate-600 dark:text-slate-400'
                  }`}
                >
                  {tab.count}
                </span>
              )}
            </button>
          );
        })}
      </div>

      {/* Tab Content */}
      {activeTab === 'walkthrough' && (
        <div className="space-y-6">
          <div className="p-5 rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/60">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400 mb-3">
              What You Will Master in This Lesson
            </h3>
            <ul className="grid sm:grid-cols-2 gap-2.5">
              {lesson.learningObjectives.map((obj, idx) => (
                <li key={idx} className="flex items-start gap-2 text-sm text-slate-700 dark:text-slate-300">
                  <CheckCircle2 className="w-4 h-4 text-emerald-500 shrink-0 mt-0.5" />
                  <RichText text={obj} />
                </li>
              ))}
            </ul>
          </div>

          {lesson.steps.map((step) => (
            <section
              key={step.stepNumber}
              className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 p-6 space-y-4 shadow-sm"
            >
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-3">
                  <span className="w-8 h-8 rounded-lg bg-indigo-600 text-white font-mono text-sm font-bold flex items-center justify-center shrink-0">
                    {step.stepNumber}
                  </span>
                  <h2 className="text-lg font-bold text-slate-900 dark:text-white">
                    {step.title}
                  </h2>
                </div>
                {step.durationHint && (
                  <span className="text-xs font-mono px-2.5 py-1 rounded-md bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-400">
                    {step.durationHint}
                  </span>
                )}
              </div>

              <div className="space-y-3 text-sm sm:text-[15px] leading-relaxed text-slate-700 dark:text-slate-300">
                {step.instructorNarrative.map((para, i) => (
                  <p key={i}><RichText text={para} /></p>
                ))}
              </div>

              {step.bulletPoints && step.bulletPoints.length > 0 && (
                <ul className="space-y-2 pl-1">
                  {step.bulletPoints.map((bp, i) => (
                    <li key={i} className="flex items-start gap-2.5 text-sm text-slate-700 dark:text-slate-300">
                      <span className="w-1.5 h-1.5 rounded-full bg-indigo-500 mt-2 shrink-0" />
                      <RichText text={bp} />
                    </li>
                  ))}
                </ul>
              )}

              {step.table && (
                <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
                  <table className="w-full text-left text-xs sm:text-sm border-collapse">
                    <thead>
                      <tr className="bg-slate-100 dark:bg-slate-800/80 text-slate-700 dark:text-slate-200">
                        {step.table.headers.map((h, i) => (
                          <th key={i} className="px-4 py-2.5 font-semibold border-b border-slate-200 dark:border-slate-700">
                            {h}
                          </th>
                        ))}
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-200 dark:divide-slate-800">
                      {step.table.rows.map((row, rIdx) => (
                        <tr key={rIdx} className="hover:bg-slate-50 dark:hover:bg-slate-800/40">
                          {row.map((cell, cIdx) => (
                            <td
                              key={cIdx}
                              className={`px-4 py-2.5 text-slate-700 dark:text-slate-300 ${
                                cIdx === 0 ? 'font-semibold text-slate-900 dark:text-slate-100' : ''
                              }`}
                            >
                              <RichText text={cell} />
                            </td>
                          ))}
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {step.codeSnippet && (
                <CodeBlock
                  code={step.codeSnippet.code}
                  language={step.codeSnippet.language}
                  title={step.codeSnippet.title}
                />
              )}

              {step.callout && <CalloutBox callout={step.callout} />}
            </section>
          ))}
        </div>
      )}

      {activeTab === 'diagrams' && (
        <div className="space-y-6">
          {lesson.diagrams.map((d) => (
            <MermaidDiagram
              key={d.id}
              title={d.title}
              caption={d.caption}
              code={d.mermaid}
              darkMode={darkMode}
            />
          ))}
        </div>
      )}

      {activeTab === 'ladder' && (
        <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 overflow-hidden shadow-sm">
          <div className="p-5 border-b border-slate-200 dark:border-slate-800">
            <h3 className="text-base font-bold text-slate-900 dark:text-white">
              Seniority Depth Ladder: What Separates L4 vs 1 Cr+ SDE-3 (L5) vs Staff (L6+)
            </h3>
            <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
              Use this table to self-audit your whiteboard/code. Aim to hit every L5 cell cleanly and pull 1–2 L6+ insights during the deep dive.
            </p>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs sm:text-sm border-collapse">
              <thead>
                <tr className="bg-slate-100 dark:bg-slate-800/80">
                  <th className="px-4 py-3 font-bold text-slate-700 dark:text-slate-200 w-36">Dimension</th>
                  <th className="px-4 py-3 font-bold text-amber-700 dark:text-amber-300">L4 / SDE-2 (Down-Level Risk)</th>
                  <th className="px-4 py-3 font-bold text-emerald-700 dark:text-emerald-300">L5 / 1 Cr+ SDE-3 (Target Bar)</th>
                  <th className="px-4 py-3 font-bold text-purple-700 dark:text-purple-300">L6+ / Staff Extension</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 dark:divide-slate-800">
                {lesson.depthLadder.map((row, idx) => (
                  <tr key={idx} className="align-top hover:bg-slate-50 dark:hover:bg-slate-800/30">
                    <td className="px-4 py-3.5 font-semibold text-slate-900 dark:text-slate-100">
                      {row.dimension}
                    </td>
                    <td className="px-4 py-3.5 text-slate-600 dark:text-slate-400"><RichText text={row.l4} /></td>
                    <td className="px-4 py-3.5 text-slate-800 dark:text-slate-200 font-medium bg-emerald-50/30 dark:bg-emerald-950/10">
                      <RichText text={row.l5} />
                    </td>
                    <td className="px-4 py-3.5 text-slate-700 dark:text-slate-300 bg-purple-50/20 dark:bg-purple-950/10">
                      <RichText text={row.l6} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {activeTab === 'lab' && (
        <div className="space-y-6">
          <div className="p-6 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 space-y-4">
            <div className="flex flex-wrap items-start justify-between gap-3">
              <div>
                <span className="text-[11px] font-mono font-bold uppercase tracking-wider text-indigo-600 dark:text-indigo-400">
                  Hands-On Practice Lab
                </span>
                <h3 className="text-xl font-bold text-slate-900 dark:text-white mt-0.5">
                  {lesson.handsOnLab.title}
                </h3>
                <p className="text-sm text-slate-600 dark:text-slate-300 mt-1">
                  {lesson.handsOnLab.objective}
                </p>
              </div>
              {lesson.handsOnLab.repoPath && (
                <span className="text-xs font-mono px-3 py-1.5 rounded-lg bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 border border-slate-200 dark:border-slate-700">
                  {lesson.handsOnLab.repoPath}
                </span>
              )}
            </div>

            <div className="p-4 rounded-xl bg-slate-50 dark:bg-slate-950/60 border border-slate-200 dark:border-slate-800">
              <p className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400 mb-1.5">
                Blank-Page Prompt (Try Before Reading Reference Code)
              </p>
              <p className="text-sm text-slate-700 dark:text-slate-300 leading-relaxed">
                <RichText text={lesson.handsOnLab.starterPrompt} />
              </p>
            </div>

            {lesson.handsOnLab.runCommand && (
              <div className="flex items-center justify-between gap-3 p-3.5 rounded-xl bg-slate-950 border border-slate-800">
                <div className="overflow-x-auto">
                  <span className="text-[10px] uppercase font-bold text-emerald-400 block mb-0.5">
                    Compile & Run Locally (Java 17 Verified)
                  </span>
                  <code className="text-xs font-mono text-slate-200 whitespace-nowrap">
                    {lesson.handsOnLab.runCommand}
                  </code>
                </div>
                <button
                  onClick={copyRunCommand}
                  className="shrink-0 inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-slate-800 hover:bg-slate-700 text-slate-200 transition"
                >
                  {copiedCmd ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
                  {copiedCmd ? 'Copied' : 'Copy'}
                </button>
              </div>
            )}

            <div>
              <h4 className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400 mb-2.5">
                Self-Verification Checklist
              </h4>
              <div className="space-y-2">
                {lesson.handsOnLab.verificationChecklist.map((item, idx) => (
                  <label
                    key={idx}
                    className="flex items-start gap-2.5 text-sm text-slate-700 dark:text-slate-300 cursor-pointer"
                  >
                    <input
                      type="checkbox"
                      checked={!!checkedLabItems[idx]}
                      onChange={() =>
                        setCheckedLabItems((prev) => ({ ...prev, [idx]: !prev[idx] }))
                      }
                      className="mt-1 rounded border-slate-300 dark:border-slate-700 text-indigo-600 focus:ring-indigo-500"
                    />
                    <span className={checkedLabItems[idx] ? 'line-through text-slate-400' : ''}>
                      {item}
                    </span>
                  </label>
                ))}
              </div>
            </div>
          </div>

          <MultiFileCodeViewer files={lesson.handsOnLab.files} />
        </div>
      )}

      {activeTab === 'quiz' && (
        <QuizEngine
          lessonId={lesson.id}
          questions={lesson.quiz}
          savedScore={quizScore}
          onComplete={onQuizComplete}
        />
      )}

      {activeTab === 'pushback' && <PushbackDrill cards={lesson.pushbacks} />}

      {/* Bottom Prev / Next Navigation */}
      <div className="mt-10 pt-6 border-t border-slate-200 dark:border-slate-800 flex items-center justify-between gap-4">
        {onPrev ? (
          <button
            onClick={onPrev}
            className="flex items-center gap-2 px-4 py-3 rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 hover:border-indigo-400 transition text-left max-w-[46%]"
          >
            <ChevronLeft className="w-4 h-4 text-slate-400 shrink-0" />
            <div className="truncate">
              <span className="block text-[10px] uppercase tracking-wider text-slate-400">Previous</span>
              <span className="text-xs sm:text-sm font-semibold text-slate-800 dark:text-slate-200 truncate block">
                {prevTitle}
              </span>
            </div>
          </button>
        ) : (
          <div />
        )}

        {onNext && (
          <button
            onClick={onNext}
            className="flex items-center gap-2 px-4 py-3 rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 hover:border-indigo-400 transition text-right max-w-[46%]"
          >
            <div className="truncate">
              <span className="block text-[10px] uppercase tracking-wider text-slate-400">Next Lesson</span>
              <span className="text-xs sm:text-sm font-semibold text-slate-800 dark:text-slate-200 truncate block">
                {nextTitle}
              </span>
            </div>
            <ChevronRight className="w-4 h-4 text-slate-400 shrink-0" />
          </button>
        )}
      </div>
    </div>
  );
};

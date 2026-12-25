import { useState, useEffect, useMemo } from 'react';
import { TRACKS } from './data/tracks';
import { ALL_LESSONS } from './data/lessons';
import { useProgress } from './hooks/useProgress';
import { DashboardView } from './components/DashboardView';
import { LessonView } from './components/LessonView';
import { CalculatorsView } from './components/CalculatorsView';
import { InterviewSimulatorView } from './components/InterviewSimulatorView';
import { ToolingCheatsheetsView } from './components/ToolingCheatsheetsView';
import { CommandSearch } from './components/CommandSearch';
import {
  Search,
  Sun,
  Moon,
  LayoutDashboard,
  Calculator,
  Timer,
  Wrench,
  CheckCircle2,
  ChevronDown,
  ChevronRight,
  Menu,
  X,
  GraduationCap,
} from 'lucide-react';

type ActiveView =
  | { kind: 'dashboard' }
  | { kind: 'lesson'; lessonId: string }
  | { kind: 'calculators' }
  | { kind: 'simulator' }
  | { kind: 'tooling' };

export default function App() {
  const {
    progress,
    darkMode,
    setDarkMode,
    toggleComplete,
    recordQuizScore,
    toggleBookmark,
    updateNote,
    saveRubricScore,
  } = useProgress();

  const [view, setView] = useState<ActiveView>({ kind: 'dashboard' });
  const [searchOpen, setSearchOpen] = useState(false);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [expandedTracks, setExpandedTracks] = useState<Record<string, boolean>>(() =>
    Object.fromEntries(TRACKS.map((t) => [t.id, true]))
  );

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 'k') {
        e.preventDefault();
        setSearchOpen((v) => !v);
      } else if (e.key === 'Escape') {
        setSearchOpen(false);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

  const openLesson = (lessonId: string) => {
    setView({ kind: 'lesson', lessonId });
    setSidebarOpen(false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const openTool = (kind: 'dashboard' | 'calculators' | 'simulator' | 'tooling') => {
    setView({ kind });
    setSidebarOpen(false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const activeLessonIndex = useMemo(() => {
    if (view.kind !== 'lesson') return -1;
    return ALL_LESSONS.findIndex((l) => l.id === view.lessonId);
  }, [view]);

  const activeLesson = activeLessonIndex >= 0 ? ALL_LESSONS[activeLessonIndex] : null;
  const prevLesson = activeLessonIndex > 0 ? ALL_LESSONS[activeLessonIndex - 1] : null;
  const nextLesson =
    activeLessonIndex >= 0 && activeLessonIndex < ALL_LESSONS.length - 1
      ? ALL_LESSONS[activeLessonIndex + 1]
      : null;

  const completedCount = Object.keys(progress.completedLessons).length;
  const pct = ALL_LESSONS.length > 0 ? Math.round((completedCount / ALL_LESSONS.length) * 100) : 0;

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-950 text-slate-900 dark:text-slate-100 flex flex-col">
      {/* Top Navbar */}
      <header className="sticky top-0 z-30 h-14 border-b border-slate-200 dark:border-slate-800 bg-white/90 dark:bg-slate-950/90 backdrop-blur px-4 flex items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <button
            onClick={() => setSidebarOpen((v) => !v)}
            className="lg:hidden p-2 rounded-lg text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
            aria-label="Toggle menu"
          >
            {sidebarOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>
          <button
            onClick={() => openTool('dashboard')}
            className="flex items-center gap-2.5 text-left"
          >
            <div className="w-8 h-8 rounded-lg bg-indigo-600 flex items-center justify-center text-white shadow-sm">
              <GraduationCap className="w-5 h-5" />
            </div>
            <div className="leading-tight">
              <span className="font-extrabold text-sm tracking-tight block text-slate-900 dark:text-white">
                SDE-3 Design Academy
              </span>
              <span className="text-[10px] font-mono text-indigo-600 dark:text-indigo-400">
                1 Cr+ HLD · Java LLD · S3 · AI
              </span>
            </div>
          </button>
        </div>

        <div className="flex items-center gap-2">
          <button
            onClick={() => setSearchOpen(true)}
            className="inline-flex items-center gap-2 px-3 py-1.5 rounded-lg border border-slate-200 dark:border-slate-800 bg-slate-100/80 dark:bg-slate-900 text-xs text-slate-500 dark:text-slate-400 hover:border-indigo-400 transition"
          >
            <Search className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">Search lessons, S3, vLLM, Razorpay...</span>
            <kbd className="hidden md:inline px-1.5 py-0.5 text-[10px] font-mono rounded bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700">
              Ctrl+K
            </kbd>
          </button>

          <button
            onClick={() => setDarkMode((d) => !d)}
            className="p-2 rounded-lg border border-slate-200 dark:border-slate-800 text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
            title="Toggle Dark / Light theme"
          >
            {darkMode ? <Sun className="w-4 h-4 text-amber-400" /> : <Moon className="w-4 h-4" />}
          </button>
        </div>
      </header>

      <div className="flex flex-1 min-h-0">
        {/* Sidebar */}
        <aside
          className={`fixed lg:sticky top-14 z-20 h-[calc(100vh-3.5rem)] w-72 shrink-0 border-r border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-950 overflow-y-auto transition-transform lg:translate-x-0 ${
            sidebarOpen ? 'translate-x-0' : '-translate-x-full'
          }`}
        >
          <div className="p-3 space-y-4">
            {/* Primary Nav */}
            <div className="space-y-1">
              {[
                { key: 'dashboard' as const, label: 'Dashboard & Roadmap', icon: <LayoutDashboard className="w-4 h-4" /> },
                { key: 'simulator' as const, label: 'Interview Timer & Canvas', icon: <Timer className="w-4 h-4" /> },
                { key: 'calculators' as const, label: 'Capacity & KV-Cache Math', icon: <Calculator className="w-4 h-4" /> },
                { key: 'tooling' as const, label: 'Tooling & Cheatsheets', icon: <Wrench className="w-4 h-4" /> },
              ].map((item) => {
                const active = view.kind === item.key;
                return (
                  <button
                    key={item.key}
                    onClick={() => openTool(item.key)}
                    className={`w-full flex items-center gap-2.5 px-3 py-2 rounded-lg text-xs font-semibold transition ${
                      active
                        ? 'bg-indigo-600 text-white shadow-sm'
                        : 'text-slate-700 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-900'
                    }`}
                  >
                    {item.icon}
                    {item.label}
                  </button>
                );
              })}
            </div>

            {/* Progress bar */}
            <div className="px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slate-900 border border-slate-200 dark:border-slate-800">
              <div className="flex items-center justify-between text-[11px] font-semibold">
                <span className="text-slate-600 dark:text-slate-400">Overall Mastery</span>
                <span className="font-mono text-indigo-600 dark:text-indigo-400">{pct}%</span>
              </div>
              <div className="w-full h-1.5 rounded-full bg-slate-200 dark:bg-slate-800 mt-1.5 overflow-hidden">
                <div className="h-full bg-indigo-600 rounded-full transition-all" style={{ width: `${pct}%` }} />
              </div>
            </div>

            {/* Track Accordion */}
            <div className="space-y-2">
              {TRACKS.map((track) => {
                const trackLessons = ALL_LESSONS.filter((l) => l.trackId === track.id);
                const isOpen = !!expandedTracks[track.id];
                const doneCount = trackLessons.filter((l) => progress.completedLessons[l.id]).length;

                return (
                  <div key={track.id}>
                    <button
                      onClick={() =>
                        setExpandedTracks((prev) => ({ ...prev, [track.id]: !prev[track.id] }))
                      }
                      className="w-full flex items-center justify-between px-2.5 py-1.5 rounded-lg text-left hover:bg-slate-100 dark:hover:bg-slate-900 transition"
                    >
                      <div className="flex items-center gap-1.5 min-w-0">
                        {isOpen ? (
                          <ChevronDown className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                        ) : (
                          <ChevronRight className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                        )}
                        <span className="text-[11px] font-bold uppercase tracking-wider text-slate-600 dark:text-slate-300 truncate">
                          {track.shortTitle}
                        </span>
                      </div>
                      <span className="text-[10px] font-mono text-slate-400 shrink-0">
                        {doneCount}/{trackLessons.length}
                      </span>
                    </button>

                    {isOpen && (
                      <div className="mt-1 ml-2 pl-2 border-l border-slate-200 dark:border-slate-800 space-y-0.5">
                        {trackLessons.map((lesson) => {
                          const isActive = view.kind === 'lesson' && view.lessonId === lesson.id;
                          const isDone = !!progress.completedLessons[lesson.id];
                          return (
                            <button
                              key={lesson.id}
                              onClick={() => openLesson(lesson.id)}
                              className={`w-full flex items-center gap-2 px-2.5 py-1.5 rounded-lg text-left text-xs transition ${
                                isActive
                                  ? 'bg-indigo-50 dark:bg-indigo-950/60 text-indigo-700 dark:text-indigo-300 font-semibold'
                                  : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-900 hover:text-slate-900 dark:hover:text-slate-200'
                              }`}
                            >
                              <CheckCircle2
                                className={`w-3.5 h-3.5 shrink-0 ${
                                  isDone ? 'text-emerald-500' : 'text-slate-300 dark:text-slate-700'
                                }`}
                              />
                              <span className="font-mono text-[10px] text-slate-400 shrink-0">
                                {String(lesson.number).padStart(2, '0')}
                              </span>
                              <span className="truncate">{lesson.title}</span>
                            </button>
                          );
                        })}
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        </aside>

        {/* Main Content */}
        <main className="flex-1 min-w-0 px-4 sm:px-8 py-6 overflow-y-auto">
          {view.kind === 'dashboard' && (
            <DashboardView
              tracks={TRACKS}
              lessons={ALL_LESSONS}
              progress={progress}
              onSelectLesson={openLesson}
              onNavigateTool={(t) => openTool(t)}
            />
          )}

          {view.kind === 'calculators' && <CalculatorsView />}

          {view.kind === 'simulator' && (
            <InterviewSimulatorView
              onSaveRubric={saveRubricScore}
              savedRubrics={progress.rubricScores}
            />
          )}

          {view.kind === 'tooling' && <ToolingCheatsheetsView />}

          {view.kind === 'lesson' && activeLesson && (
            <LessonView
              lesson={activeLesson}
              trackTitle={
                TRACKS.find((t) => t.id === activeLesson.trackId)?.shortTitle || ''
              }
              darkMode={darkMode}
              isCompleted={!!progress.completedLessons[activeLesson.id]}
              isBookmarked={progress.bookmarks.includes(activeLesson.id)}
              quizScore={progress.quizScores[activeLesson.id]}
              note={progress.notes[activeLesson.id] || ''}
              onToggleComplete={() => toggleComplete(activeLesson.id)}
              onToggleBookmark={() => toggleBookmark(activeLesson.id)}
              onQuizComplete={(s, t) => recordQuizScore(activeLesson.id, s, t)}
              onUpdateNote={(txt) => updateNote(activeLesson.id, txt)}
              onPrev={prevLesson ? () => openLesson(prevLesson.id) : undefined}
              onNext={nextLesson ? () => openLesson(nextLesson.id) : undefined}
              prevTitle={prevLesson?.title}
              nextTitle={nextLesson?.title}
            />
          )}
        </main>
      </div>

      <CommandSearch
        open={searchOpen}
        onClose={() => setSearchOpen(false)}
        lessons={ALL_LESSONS}
        onSelectLesson={openLesson}
      />
    </div>
  );
}

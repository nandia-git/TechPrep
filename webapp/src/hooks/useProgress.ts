import { useState, useEffect, useCallback, useRef } from 'react';
import type { UserProgress } from '../types/curriculum';

const STORAGE_KEY = 'sde3_academy_progress_v1';
const THEME_KEY = 'sde3_academy_theme_v1';

const defaultProgress: UserProgress = {
  completedLessons: {},
  quizScores: {},
  bookmarks: [],
  notes: {},
  rubricScores: {},
};

function readStoredProgress(fallback: UserProgress = defaultProgress): UserProgress {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      return { ...defaultProgress, ...JSON.parse(raw) };
    }
  } catch {
    // ignore storage errors
  }
  return fallback;
}

function writeStoredProgress(next: UserProgress) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
  } catch {
    // ignore storage errors
  }
}

export function useProgress() {
  const [progress, setProgress] = useState<UserProgress>(() => readStoredProgress());
  const progressRef = useRef<UserProgress>(progress);
  progressRef.current = progress;

  const [darkMode, setDarkMode] = useState<boolean>(() => {
    try {
      const saved = localStorage.getItem(THEME_KEY);
      return saved ? saved === 'dark' : true;
    } catch {
      return true;
    }
  });

  useEffect(() => {
    const onStorage = (e: StorageEvent) => {
      if (e.key === STORAGE_KEY) {
        setProgress(readStoredProgress());
      } else if (e.key === THEME_KEY && e.newValue) {
        setDarkMode(e.newValue === 'dark');
      }
    };
    window.addEventListener('storage', onStorage);
    return () => window.removeEventListener('storage', onStorage);
  }, []);

  useEffect(() => {
    const root = document.documentElement;
    if (darkMode) {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
    try {
      localStorage.setItem(THEME_KEY, darkMode ? 'dark' : 'light');
    } catch {
      // ignore
    }
  }, [darkMode]);

  const mutateProgress = useCallback((updater: (latest: UserProgress) => UserProgress) => {
    const base = readStoredProgress(progressRef.current);
    const next = updater(base);
    progressRef.current = next;
    writeStoredProgress(next);
    setProgress(next);
  }, []);

  const toggleComplete = useCallback(
    (lessonId: string) => {
      mutateProgress((prev) => {
        const next = { ...prev.completedLessons };
        if (next[lessonId]) {
          delete next[lessonId];
        } else {
          next[lessonId] = new Date().toISOString();
        }
        return { ...prev, completedLessons: next };
      });
    },
    [mutateProgress]
  );

  const recordQuizScore = useCallback(
    (lessonId: string, score: number, total: number) => {
      mutateProgress((prev) => ({
        ...prev,
        quizScores: {
          ...prev.quizScores,
          [lessonId]: { score, total },
        },
      }));
    },
    [mutateProgress]
  );

  const toggleBookmark = useCallback(
    (lessonId: string) => {
      mutateProgress((prev) => {
        const exists = prev.bookmarks.includes(lessonId);
        return {
          ...prev,
          bookmarks: exists
            ? prev.bookmarks.filter((id) => id !== lessonId)
            : [...prev.bookmarks, lessonId],
        };
      });
    },
    [mutateProgress]
  );

  const updateNote = useCallback(
    (lessonId: string, text: string) => {
      mutateProgress((prev) => ({
        ...prev,
        notes: { ...prev.notes, [lessonId]: text },
      }));
    },
    [mutateProgress]
  );

  const saveRubricScore = useCallback(
    (key: string, scores: Record<string, number>) => {
      mutateProgress((prev) => ({
        ...prev,
        rubricScores: {
          ...prev.rubricScores,
          [key]: { scores, updatedAt: new Date().toISOString() },
        },
      }));
    },
    [mutateProgress]
  );

  const resetProgress = useCallback(() => {
    progressRef.current = defaultProgress;
    writeStoredProgress(defaultProgress);
    setProgress(defaultProgress);
  }, []);

  return {
    progress,
    darkMode,
    setDarkMode,
    toggleComplete,
    recordQuizScore,
    toggleBookmark,
    updateNote,
    saveRubricScore,
    resetProgress,
  };
}

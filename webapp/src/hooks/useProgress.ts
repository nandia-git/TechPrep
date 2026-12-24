import { useState, useEffect, useCallback } from 'react';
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

export function useProgress() {
  const [progress, setProgress] = useState<UserProgress>(() => {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        return { ...defaultProgress, ...JSON.parse(raw) };
      }
    } catch {
      // ignore storage errors
    }
    return defaultProgress;
  });

  const [darkMode, setDarkMode] = useState<boolean>(() => {
    try {
      const saved = localStorage.getItem(THEME_KEY);
      return saved ? saved === 'dark' : true;
    } catch {
      return true;
    }
  });

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(progress));
    } catch {
      // ignore
    }
  }, [progress]);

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

  const toggleComplete = useCallback((lessonId: string) => {
    setProgress((prev) => {
      const next = { ...prev.completedLessons };
      if (next[lessonId]) {
        delete next[lessonId];
      } else {
        next[lessonId] = new Date().toISOString();
      }
      return { ...prev, completedLessons: next };
    });
  }, []);

  const recordQuizScore = useCallback((lessonId: string, score: number, total: number) => {
    setProgress((prev) => ({
      ...prev,
      quizScores: {
        ...prev.quizScores,
        [lessonId]: { score, total },
      },
    }));
  }, []);

  const toggleBookmark = useCallback((lessonId: string) => {
    setProgress((prev) => {
      const exists = prev.bookmarks.includes(lessonId);
      return {
        ...prev,
        bookmarks: exists
          ? prev.bookmarks.filter((id) => id !== lessonId)
          : [...prev.bookmarks, lessonId],
      };
    });
  }, []);

  const updateNote = useCallback((lessonId: string, text: string) => {
    setProgress((prev) => ({
      ...prev,
      notes: { ...prev.notes, [lessonId]: text },
    }));
  }, []);

  const saveRubricScore = useCallback((key: string, scores: Record<string, number>) => {
    setProgress((prev) => ({
      ...prev,
      rubricScores: {
        ...prev.rubricScores,
        [key]: { scores, updatedAt: new Date().toISOString() },
      },
    }));
  }, []);

  const resetProgress = useCallback(() => {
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

import React, { useState, useEffect } from 'react';
import type { QuizQuestion } from '../types/curriculum';
import { CheckCircle2, XCircle, RotateCcw, Award } from 'lucide-react';
import { RichText } from './RichText';

interface QuizEngineProps {
  lessonId: string;
  questions: QuizQuestion[];
  savedScore?: { score: number; total: number };
  onComplete: (score: number, total: number) => void;
}

export const QuizEngine: React.FC<QuizEngineProps> = ({
  lessonId,
  questions,
  savedScore,
  onComplete,
}) => {
  const [answers, setAnswers] = useState<Record<string, number>>({});
  const [submitted, setSubmitted] = useState(false);

  useEffect(() => {
    setAnswers({});
    setSubmitted(false);
  }, [lessonId]);

  const handleSelect = (qId: string, idx: number) => {
    if (submitted) return;
    setAnswers((prev) => ({ ...prev, [qId]: idx }));
  };

  const answeredCount = Object.keys(answers).length;
  const allAnswered = answeredCount === questions.length && questions.length > 0;

  const handleSubmit = () => {
    let score = 0;
    for (const q of questions) {
      if (answers[q.id] === q.correctIndex) score++;
    }
    setSubmitted(true);
    onComplete(score, questions.length);
  };

  const handleReset = () => {
    setAnswers({});
    setSubmitted(false);
  };

  const currentScore = questions.reduce(
    (acc, q) => acc + (answers[q.id] === q.correctIndex ? 1 : 0),
    0
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3 p-4 rounded-xl bg-slate-100 dark:bg-slate-900 border border-slate-200 dark:border-slate-800">
        <div>
          <h3 className="text-base font-semibold text-slate-900 dark:text-slate-100">
            SDE-3 Mastery Check ({questions.length} Scenario Questions)
          </h3>
          <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
            Every question tests an invariant, trade-off, or failure mode commonly grilled in 1 Cr+ loops.
          </p>
        </div>
        {savedScore && (
          <div className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-semibold bg-indigo-500/15 text-indigo-600 dark:text-indigo-300 border border-indigo-500/30">
            <Award className="w-4 h-4" />
            Best Score: {savedScore.score}/{savedScore.total}
          </div>
        )}
      </div>

      {questions.map((q, qIdx) => {
        const chosen = answers[q.id];
        return (
          <div
            key={q.id}
            className="p-5 rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/60 space-y-3"
          >
            <p className="text-sm font-semibold text-slate-900 dark:text-slate-100 leading-relaxed">
              <span className="text-indigo-500 font-mono mr-2">Q{qIdx + 1}.</span>
              <RichText text={q.question} />
            </p>
            <div className="space-y-2">
              {q.options.map((opt, optIdx) => {
                const isChosen = chosen === optIdx;
                const isCorrect = optIdx === q.correctIndex;
                let style =
                  'border-slate-200 dark:border-slate-800 hover:border-indigo-400 dark:hover:border-indigo-500/60 bg-slate-50/50 dark:bg-slate-950/40';
                if (!submitted && isChosen) {
                  style =
                    'border-indigo-500 bg-indigo-50 dark:bg-indigo-950/40 ring-1 ring-indigo-500/40';
                } else if (submitted && isCorrect) {
                  style =
                    'border-emerald-500 bg-emerald-50 dark:bg-emerald-950/30 text-emerald-900 dark:text-emerald-200';
                } else if (submitted && isChosen && !isCorrect) {
                  style =
                    'border-rose-500 bg-rose-50 dark:bg-rose-950/30 text-rose-900 dark:text-rose-200';
                }

                return (
                  <button
                    key={optIdx}
                    onClick={() => handleSelect(q.id, optIdx)}
                    disabled={submitted}
                    className={`w-full text-left px-4 py-3 rounded-lg border text-sm transition flex items-start gap-3 ${style}`}
                  >
                    <span className="font-mono text-xs font-bold mt-0.5 px-1.5 py-0.5 rounded bg-slate-200/70 dark:bg-slate-800 text-slate-700 dark:text-slate-300">
                      {String.fromCharCode(65 + optIdx)}
                    </span>
                    <span className="flex-1 text-slate-800 dark:text-slate-200"><RichText text={opt} /></span>
                    {submitted && isCorrect && (
                      <CheckCircle2 className="w-4 h-4 text-emerald-500 shrink-0 mt-0.5" />
                    )}
                    {submitted && isChosen && !isCorrect && (
                      <XCircle className="w-4 h-4 text-rose-500 shrink-0 mt-0.5" />
                    )}
                  </button>
                );
              })}
            </div>

            {submitted && (
              <div className="mt-3 p-3.5 rounded-lg bg-indigo-50/70 dark:bg-indigo-950/25 border border-indigo-200 dark:border-indigo-900/60 text-xs leading-relaxed text-slate-700 dark:text-slate-300">
                <span className="font-semibold text-indigo-700 dark:text-indigo-300">
                  Instructor Explanation:{' '}
                </span>
                <RichText text={q.explanation} />
              </div>
            )}
          </div>
        );
      })}

      <div className="flex items-center justify-between pt-2">
        {submitted ? (
          <div className="flex items-center gap-4 w-full justify-between p-4 rounded-xl bg-slate-100 dark:bg-slate-900 border border-slate-200 dark:border-slate-800">
            <div>
              <p className="text-sm font-bold text-slate-900 dark:text-slate-100">
                You scored {currentScore} / {questions.length} (
                {Math.round((currentScore / Math.max(1, questions.length)) * 100)}%)
              </p>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                {currentScore === questions.length
                  ? 'Strong SDE-3 bar cleared on this topic.'
                  : 'Review the instructor explanations above before moving to the Pushback drill.'}
              </p>
            </div>
            <button
              onClick={handleReset}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg text-xs font-semibold bg-slate-200 dark:bg-slate-800 hover:bg-slate-300 dark:hover:bg-slate-700 text-slate-800 dark:text-slate-200 transition"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              Retake Quiz
            </button>
          </div>
        ) : (
          <button
            onClick={handleSubmit}
            disabled={!allAnswered}
            className="px-6 py-2.5 rounded-lg text-sm font-semibold bg-indigo-600 hover:bg-indigo-500 disabled:opacity-40 disabled:cursor-not-allowed text-white shadow-sm transition"
          >
            Grade Answers ({answeredCount}/{questions.length} answered)
          </button>
        )}
      </div>
    </div>
  );
};

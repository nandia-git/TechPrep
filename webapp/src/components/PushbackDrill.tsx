import React, { useState } from 'react';
import type { PushbackCard } from '../types/curriculum';
import { Flame, Eye, EyeOff, AlertTriangle, Sparkles, Shuffle } from 'lucide-react';
import { RichText } from './RichText';

interface PushbackDrillProps {
  cards: PushbackCard[];
}

export const PushbackDrill: React.FC<PushbackDrillProps> = ({ cards }) => {
  const [revealed, setRevealed] = useState<Record<string, boolean>>({});

  const toggle = (id: string) => {
    setRevealed((prev) => ({ ...prev, [id]: !prev[id] }));
  };

  return (
    <div className="space-y-4">
      <div className="p-4 rounded-xl bg-amber-50 dark:bg-amber-950/25 border border-amber-200 dark:border-amber-900/50">
        <div className="flex items-center gap-2 text-amber-800 dark:text-amber-300 font-semibold text-sm">
          <Flame className="w-4 h-4" />
          Bar-Raiser Interrogation & Requirement Mutation Simulator
        </div>
        <p className="text-xs text-amber-700/90 dark:text-amber-200/75 mt-1">
          Read each interruption aloud, formulate your 60-second defense from a blank mental slate, then reveal the 1 Cr+ SDE-3 model answer.
        </p>
      </div>

      {cards.map((card, idx) => {
        const isOpen = !!revealed[card.id];
        return (
          <div
            key={card.id}
            className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 overflow-hidden shadow-sm"
          >
            <div className="p-5">
              <div className="flex items-start justify-between gap-4">
                <div className="space-y-1.5">
                  <span className="inline-block text-[11px] font-mono font-semibold uppercase tracking-wider px-2 py-0.5 rounded bg-rose-500/15 text-rose-600 dark:text-rose-400">
                    Pushback #{idx + 1}
                  </span>
                  <h4 className="text-base font-semibold text-slate-900 dark:text-slate-100 leading-snug">
                    "<RichText text={card.interviewerQuestion} />"
                  </h4>
                </div>
                <button
                  onClick={() => toggle(card.id)}
                  className="shrink-0 inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-indigo-600 hover:bg-indigo-500 text-white transition"
                >
                  {isOpen ? <EyeOff className="w-3.5 h-3.5" /> : <Eye className="w-3.5 h-3.5" />}
                  {isOpen ? 'Hide Answer' : 'Reveal Defense'}
                </button>
              </div>

              {isOpen && (
                <div className="mt-4 pt-4 border-t border-slate-200 dark:border-slate-800 space-y-3">
                  <div className="p-3.5 rounded-lg bg-rose-50 dark:bg-rose-950/25 border border-rose-200 dark:border-rose-900/50">
                    <div className="flex items-center gap-1.5 text-xs font-semibold text-rose-700 dark:text-rose-300 mb-1">
                      <AlertTriangle className="w-3.5 h-3.5" />
                      What Trips Up SDE-2 Candidates (Down-Level Signal)
                    </div>
                    <p className="text-xs text-slate-700 dark:text-slate-300 leading-relaxed">
                      <RichText text={card.whatTripsSde2} />
                    </p>
                  </div>

                  <div className="p-3.5 rounded-lg bg-emerald-50 dark:bg-emerald-950/25 border border-emerald-200 dark:border-emerald-900/50">
                    <div className="flex items-center gap-1.5 text-xs font-semibold text-emerald-700 dark:text-emerald-300 mb-1">
                      <Sparkles className="w-3.5 h-3.5" />
                      1 Cr+ SDE-3 / Staff Model Answer
                    </div>
                    <p className="text-xs text-slate-700 dark:text-slate-300 leading-relaxed whitespace-pre-line">
                      <RichText text={card.sde3ModelAnswer} />
                    </p>
                  </div>

                  {card.mutationTwist && (
                    <div className="p-3.5 rounded-lg bg-violet-50 dark:bg-violet-950/25 border border-violet-200 dark:border-violet-900/50">
                      <div className="flex items-center gap-1.5 text-xs font-semibold text-violet-700 dark:text-violet-300 mb-1">
                        <Shuffle className="w-3.5 h-3.5" />
                        Self-Practice Mutation Twist
                      </div>
                      <p className="text-xs text-slate-700 dark:text-slate-300 leading-relaxed">
                        <RichText text={card.mutationTwist} />
                      </p>
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
};

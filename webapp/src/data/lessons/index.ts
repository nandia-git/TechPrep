import type { Lesson } from '../../types/curriculum';
import { TRACK0_LESSONS } from './track0_playbook';
import { TRACK1_LESSONS } from './track1_lld_foundations';
import { TRACK2_LESSONS } from './track2_lld_cases';
import { TRACK3_LESSONS } from './track3_hld_foundations';
import { TRACK4A_LESSONS } from './track4_hld_cases_a';
import { TRACK4B_LESSONS } from './track4_hld_cases_b';
import { TRACK5_LESSONS } from './track5_cloud_storage';
import { TRACK6_LESSONS } from './track6_ai_systems';
import { LLD_ENRICHMENTS, type LessonEnrichment } from './enrich_lld';
import { HLD_ENRICHMENTS } from './enrich_hld';
import { STORAGE_AI_ENRICHMENTS } from './enrich_storage_ai';

const ALL_ENRICHMENTS: Record<string, LessonEnrichment> = {
  ...LLD_ENRICHMENTS,
  ...HLD_ENRICHMENTS,
  ...STORAGE_AI_ENRICHMENTS,
};

function applyEnrichment(lesson: Lesson): Lesson {
  const e = ALL_ENRICHMENTS[lesson.id];
  if (!e) return lesson;
  return {
    ...lesson,
    steps: e.extraSteps ? [...lesson.steps, ...e.extraSteps] : lesson.steps,
    diagrams: e.extraDiagrams ? [...lesson.diagrams, ...e.extraDiagrams] : lesson.diagrams,
    depthLadder: e.extraDepthRows ? [...lesson.depthLadder, ...e.extraDepthRows] : lesson.depthLadder,
    handsOnLab: e.extraLabFiles
      ? { ...lesson.handsOnLab, files: [...lesson.handsOnLab.files, ...e.extraLabFiles] }
      : lesson.handsOnLab,
    quiz: e.extraQuiz ? [...lesson.quiz, ...e.extraQuiz] : lesson.quiz,
    pushbacks: e.extraPushbacks ? [...lesson.pushbacks, ...e.extraPushbacks] : lesson.pushbacks,
  };
}

export const ALL_LESSONS: Lesson[] = [
  ...TRACK0_LESSONS,
  ...TRACK1_LESSONS,
  ...TRACK2_LESSONS,
  ...TRACK3_LESSONS,
  ...TRACK4A_LESSONS,
  ...TRACK4B_LESSONS,
  ...TRACK5_LESSONS,
  ...TRACK6_LESSONS,
].map(applyEnrichment);

import type { Lesson } from '../../types/curriculum';
import { TRACK0_LESSONS } from './track0_playbook';
import { TRACK1_LESSONS } from './track1_lld_foundations';
import { TRACK2_LESSONS } from './track2_lld_cases';
import { TRACK3_LESSONS } from './track3_hld_foundations';
import { TRACK4A_LESSONS } from './track4_hld_cases_a';
import { TRACK4B_LESSONS } from './track4_hld_cases_b';
import { TRACK5_LESSONS } from './track5_cloud_storage';
import { TRACK6_LESSONS } from './track6_ai_systems';

export const ALL_LESSONS: Lesson[] = [
  ...TRACK0_LESSONS,
  ...TRACK1_LESSONS,
  ...TRACK2_LESSONS,
  ...TRACK3_LESSONS,
  ...TRACK4A_LESSONS,
  ...TRACK4B_LESSONS,
  ...TRACK5_LESSONS,
  ...TRACK6_LESSONS,
];

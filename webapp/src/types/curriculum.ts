export type TrackId =
  | 'playbook'
  | 'lld-foundations'
  | 'lld-cases'
  | 'hld-foundations'
  | 'hld-cases'
  | 'storage-edge'
  | 'ai-systems';

export type Difficulty = 'Foundation' | 'SDE-3 Core' | 'Staff / L6+';

export interface Callout {
  type: 'tip' | 'redflag' | 'invariant' | 'math' | 'company';
  title: string;
  body: string;
}

export interface LessonStep {
  stepNumber: number;
  title: string;
  durationHint?: string;
  instructorNarrative: string[];
  bulletPoints?: string[];
  callout?: Callout;
  codeSnippet?: {
    language: 'java' | 'sql' | 'http' | 'text' | 'bash' | 'json';
    title: string;
    code: string;
  };
  table?: {
    headers: string[];
    rows: string[][];
  };
}

export interface DiagramSpec {
  id: string;
  title: string;
  caption: string;
  mermaid: string;
}

export interface DepthLadderRow {
  dimension: string;
  l4: string;
  l5: string;
  l6: string;
}

export interface CodeFile {
  filename: string;
  language: 'java' | 'sql' | 'bash' | 'json' | 'yaml' | 'typescript' | 'lua' | 'nginx' | 'protobuf' | 'text';
  description: string;
  code: string;
}

export interface HandsOnLab {
  title: string;
  objective: string;
  repoPath?: string;
  runCommand?: string;
  starterPrompt: string;
  verificationChecklist: string[];
  files: CodeFile[];
}

export interface QuizQuestion {
  id: string;
  question: string;
  options: string[];
  correctIndex: number;
  explanation: string;
}

export interface PushbackCard {
  id: string;
  interviewerQuestion: string;
  whatTripsSde2: string;
  sde3ModelAnswer: string;
  mutationTwist?: string;
}

export interface Lesson {
  id: string;
  number: number;
  trackId: TrackId;
  title: string;
  subtitle: string;
  difficulty: Difficulty;
  estimatedMinutes: number;
  companies: string[];
  tags: string[];
  oneLineTakeaway: string;
  learningObjectives: string[];
  steps: LessonStep[];
  diagrams: DiagramSpec[];
  depthLadder: DepthLadderRow[];
  handsOnLab: HandsOnLab;
  quiz: QuizQuestion[];
  pushbacks: PushbackCard[];
}

export interface Track {
  id: TrackId;
  title: string;
  shortTitle: string;
  description: string;
  badge: string;
  color: string; // tailwind accent key
}

export interface UserProgress {
  completedLessons: Record<string, string>; // lessonId -> ISO date completed
  quizScores: Record<string, { score: number; total: number }>;
  bookmarks: string[];
  notes: Record<string, string>;
  rubricScores: Record<string, { scores: Record<string, number>; updatedAt: string }>;
}

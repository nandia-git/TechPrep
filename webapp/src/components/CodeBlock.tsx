import React, { useMemo, useState } from 'react';
import Prism from 'prismjs';
import 'prismjs/components/prism-java';
import 'prismjs/components/prism-sql';
import 'prismjs/components/prism-bash';
import 'prismjs/components/prism-json';
import 'prismjs/components/prism-http';
import 'prismjs/components/prism-yaml';
import 'prismjs/components/prism-typescript';
import 'prismjs/components/prism-lua';
import 'prismjs/components/prism-nginx';
import 'prismjs/components/prism-protobuf';
import { Copy, Check, FileCode } from 'lucide-react';
import type { CodeFile } from '../types/curriculum';

interface SingleCodeBlockProps {
  code: string;
  language: string;
  title?: string;
}

export const CodeBlock: React.FC<SingleCodeBlockProps> = ({ code, language, title }) => {
  const [copied, setCopied] = useState(false);

  const highlighted = useMemo(() => {
    const lang = language === 'text' ? 'plain' : language;
    const grammar = Prism.languages[lang];
    if (!grammar) {
      return code
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;');
    }
    return Prism.highlight(code, grammar, lang);
  }, [code, language]);

  const handleCopy = () => {
    navigator.clipboard.writeText(code);
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  return (
    <div className="rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-950 overflow-hidden shadow-sm">
      <div className="flex items-center justify-between px-4 py-2.5 bg-slate-900 border-b border-slate-800">
        <div className="flex items-center gap-2">
          <FileCode className="w-4 h-4 text-indigo-400" />
          <span className="text-xs font-mono font-medium text-slate-200">
            {title || language.toUpperCase()}
          </span>
          <span className="text-[10px] uppercase tracking-wider px-1.5 py-0.5 rounded bg-slate-800 text-slate-400">
            {language}
          </span>
        </div>
        <button
          onClick={handleCopy}
          className="inline-flex items-center gap-1.5 px-2.5 py-1 text-xs font-medium rounded-md bg-slate-800 hover:bg-slate-700 text-slate-200 transition"
        >
          {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
          {copied ? 'Copied' : 'Copy'}
        </button>
      </div>
      <div className="p-4 overflow-x-auto max-h-[560px]">
        <pre className="text-[13px] leading-relaxed font-mono text-slate-200 m-0">
          <code dangerouslySetInnerHTML={{ __html: highlighted }} />
        </pre>
      </div>
    </div>
  );
};

interface MultiFileCodeViewerProps {
  files: CodeFile[];
}

export const MultiFileCodeViewer: React.FC<MultiFileCodeViewerProps> = ({ files }) => {
  const [activeIdx, setActiveIdx] = useState(0);
  const current = files[activeIdx] || files[0];

  if (!current) return null;

  return (
    <div className="space-y-3">
      {files.length > 1 && (
        <div className="flex flex-wrap gap-1.5 border-b border-slate-200 dark:border-slate-800 pb-2">
          {files.map((file, idx) => (
            <button
              key={file.filename}
              onClick={() => setActiveIdx(idx)}
              className={`px-3 py-1.5 rounded-lg text-xs font-mono font-medium transition ${
                idx === activeIdx
                  ? 'bg-indigo-600 text-white shadow-sm'
                  : 'bg-slate-100 dark:bg-slate-800/80 text-slate-700 dark:text-slate-300 hover:bg-slate-200 dark:hover:bg-slate-800'
              }`}
            >
              {file.filename}
            </button>
          ))}
        </div>
      )}
      <p className="text-xs text-slate-600 dark:text-slate-400">{current.description}</p>
      <CodeBlock code={current.code} language={current.language} title={current.filename} />
    </div>
  );
};

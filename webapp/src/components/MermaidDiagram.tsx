import React, { useEffect, useId, useState } from 'react';
import mermaid from 'mermaid';
import { Copy, Check, Maximize2, X, Code2 } from 'lucide-react';

interface MermaidDiagramProps {
  title: string;
  caption: string;
  code: string;
  darkMode: boolean;
}

export const MermaidDiagram: React.FC<MermaidDiagramProps> = ({
  title,
  caption,
  code,
  darkMode,
}) => {
  const reactId = useId().replace(/:/g, '');
  const [svg, setSvg] = useState<string>('');
  const [error, setError] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);
  const [showSource, setShowSource] = useState(false);
  const [expanded, setExpanded] = useState(false);

  useEffect(() => {
    let cancelled = false;
    const renderDiagram = async () => {
      try {
        mermaid.initialize({
          startOnLoad: false,
          theme: darkMode ? 'dark' : 'default',
          securityLevel: 'loose',
          fontFamily: 'Inter, sans-serif',
          flowchart: { curve: 'basis', padding: 14 },
          sequence: { mirrorActors: false, messageMargin: 32 },
        });
        const uniqueId = `mmd-${reactId}-${Date.now()}`;
        const { svg: renderedSvg } = await mermaid.render(uniqueId, code);
        if (!cancelled) {
          setSvg(renderedSvg);
          setError(null);
        }
      } catch (err) {
        if (!cancelled) {
          setError(err instanceof Error ? err.message : 'Diagram render error');
        }
      }
    };
    renderDiagram();
    return () => {
      cancelled = true;
    };
  }, [code, darkMode, reactId]);

  const handleCopy = () => {
    navigator.clipboard.writeText(code);
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  return (
    <>
      <div className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900/70 overflow-hidden shadow-sm">
        <div className="flex items-center justify-between px-4 py-3 border-b border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-900">
          <div>
            <h4 className="text-sm font-semibold text-slate-900 dark:text-slate-100">{title}</h4>
            <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">{caption}</p>
          </div>
          <div className="flex items-center gap-1.5">
            <button
              onClick={() => setShowSource((v) => !v)}
              className="inline-flex items-center gap-1 px-2.5 py-1.5 text-xs font-medium rounded-lg border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
              title="Toggle Mermaid source"
            >
              <Code2 className="w-3.5 h-3.5" />
              {showSource ? 'Diagram' : 'Source'}
            </button>
            <button
              onClick={handleCopy}
              className="inline-flex items-center gap-1 px-2.5 py-1.5 text-xs font-medium rounded-lg border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
              title="Copy Mermaid syntax"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-emerald-500" /> : <Copy className="w-3.5 h-3.5" />}
              {copied ? 'Copied' : 'Copy'}
            </button>
            <button
              onClick={() => setExpanded(true)}
              className="p-1.5 rounded-lg border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
              title="Expand full screen"
            >
              <Maximize2 className="w-3.5 h-3.5" />
            </button>
          </div>
        </div>

        <div className="p-5 overflow-x-auto">
          {showSource ? (
            <pre className="text-xs font-mono text-slate-700 dark:text-slate-300 bg-slate-100 dark:bg-slate-950 p-4 rounded-lg overflow-x-auto whitespace-pre">
              {code}
            </pre>
          ) : error ? (
            <div className="text-xs text-amber-600 dark:text-amber-400 bg-amber-50 dark:bg-amber-950/30 p-4 rounded-lg">
              <p className="font-semibold mb-1">Mermaid render fallback:</p>
              <pre className="font-mono whitespace-pre-wrap text-slate-700 dark:text-slate-300">{code}</pre>
            </div>
          ) : (
            <div
              className="mermaid-container min-h-[120px] flex items-center justify-center"
              dangerouslySetInnerHTML={{ __html: svg }}
            />
          )}
        </div>
      </div>

      {expanded && (
        <div
          className="fixed inset-0 z-50 bg-slate-950/85 backdrop-blur-sm flex items-center justify-center p-6"
          onClick={() => setExpanded(false)}
        >
          <div
            className="w-full max-w-6xl max-h-[90vh] bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-700 overflow-hidden flex flex-col shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between px-5 py-3.5 border-b border-slate-200 dark:border-slate-800">
              <div>
                <h4 className="font-semibold text-slate-900 dark:text-slate-100">{title}</h4>
                <p className="text-xs text-slate-500 dark:text-slate-400">{caption}</p>
              </div>
              <button
                onClick={() => setExpanded(false)}
                className="p-2 rounded-lg text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                <X className="w-5 h-5" />
              </button>
            </div>
            <div className="p-6 overflow-auto flex-1 flex items-center justify-center">
              <div
                className="mermaid-container w-full"
                dangerouslySetInnerHTML={{ __html: svg }}
              />
            </div>
          </div>
        </div>
      )}
    </>
  );
};

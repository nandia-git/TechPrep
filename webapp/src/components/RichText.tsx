import React from 'react';

interface RichTextProps {
  text: string;
  className?: string;
}

const renderInlineCode = (segment: string, keyPrefix: string) => {
  const parts = segment.split(/(`[^`]+`)/g);
  return parts.map((part, idx) => {
    if (part.startsWith('`') && part.endsWith('`') && part.length > 2) {
      return (
        <code
          key={`${keyPrefix}-c-${idx}`}
          className="px-1.5 py-0.5 mx-0.5 rounded bg-slate-100 dark:bg-slate-800 text-indigo-700 dark:text-indigo-300 font-mono text-[0.86em] border border-slate-200/80 dark:border-slate-700/80"
        >
          {part.slice(1, -1)}
        </code>
      );
    }
    return <React.Fragment key={`${keyPrefix}-t-${idx}`}>{part}</React.Fragment>;
  });
};

export const RichText: React.FC<RichTextProps> = ({ text, className }) => {
  const tokens = text.split(/(\*\*[^*]+\*\*)/g);
  return (
    <span className={className}>
      {tokens.map((token, idx) => {
        if (token.startsWith('**') && token.endsWith('**') && token.length > 4) {
          return (
            <strong key={`b-${idx}`} className="font-semibold text-slate-900 dark:text-white">
              {renderInlineCode(token.slice(2, -2), `b-${idx}`)}
            </strong>
          );
        }
        return <React.Fragment key={`p-${idx}`}>{renderInlineCode(token, `p-${idx}`)}</React.Fragment>;
      })}
    </span>
  );
};

import React from 'react';

/** Renders a comma-separated skills string as small chips. */
const SkillChips = ({ skills, className = '' }) => {
  const list = (skills || '').split(/[,;\n|]+/).map((s) => s.trim()).filter(Boolean);
  if (list.length === 0) return null;
  return (
    <div className={`flex flex-wrap gap-1.5 ${className}`}>
      {list.map((s) => (
        <span key={s} className="px-2 py-0.5 text-[11px] font-semibold rounded-md bg-slate-100 text-slate-700 border border-slate-200">
          {s}
        </span>
      ))}
    </div>
  );
};

export default SkillChips;

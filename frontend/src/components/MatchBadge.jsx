import React from 'react';
import { Target } from 'lucide-react';

/** Small "78% match" pill, coloured by score. Renders nothing without a score. */
const MatchBadge = ({ score }) => {
  if (score === null || score === undefined) return null;
  const tone =
    score >= 70 ? 'bg-green-100 text-green-800 border-green-200'
    : score >= 40 ? 'bg-yellow-100 text-yellow-800 border-yellow-200'
    : 'bg-gray-100 text-gray-600 border-gray-200';
  return (
    <span className={`inline-flex items-center space-x-1 px-2.5 py-1 rounded-full text-xs font-bold border ${tone}`}>
      <Target className="w-3 h-3" />
      <span>{score}% match</span>
    </span>
  );
};

export default MatchBadge;

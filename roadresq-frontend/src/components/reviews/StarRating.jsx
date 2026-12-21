import { Star } from 'lucide-react';

// Shows stars for a rating:  <StarRating value={4.6} count={23} />   ->  ★★★★★ 4.6 (23)
// value = null means "no reviews yet".
export default function StarRating({ value, count, size = 16, showNumber = true }) {
  if (value === null || value === undefined) {
    return <span className="rating-none">New · no reviews yet</span>;
  }
  const filled = Math.round(value);
  return (
    <span className="stars" title={`${value} out of 5`}>
      {[1, 2, 3, 4, 5].map((n) => (
        <Star key={n} size={size} className={n <= filled ? 'star star-on' : 'star'} />
      ))}
      {showNumber && (
        <span className="stars-text">
          <strong>{Number(value).toFixed(1)}</strong>
          {count !== undefined && <span className="muted"> ({count})</span>}
        </span>
      )}
    </span>
  );
}

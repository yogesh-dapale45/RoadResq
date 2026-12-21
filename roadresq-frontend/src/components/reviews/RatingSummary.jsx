import StarRating from './StarRating';

// Big average + a bar for each star level.   distribution = { 1: 0, 2: 1, 3: 4, 4: 9, 5: 20 }
export default function RatingSummary({ average, count, distribution }) {
  const total = count || 0;
  return (
    <div className="rating-summary">
      <div className="rating-big">
        <div className="rating-number">{average !== null && average !== undefined ? Number(average).toFixed(1) : '—'}</div>
        <StarRating value={average} showNumber={false} size={18} />
        <div className="muted">{total} review{total === 1 ? '' : 's'}</div>
      </div>
      <div className="rating-bars">
        {[5, 4, 3, 2, 1].map((star) => {
          const n = (distribution && distribution[star]) || 0;
          const percent = total ? Math.round((n / total) * 100) : 0;
          return (
            <div key={star} className="rating-bar-row">
              <span>{star}★</span>
              <div className="rating-bar"><div style={{ width: `${percent}%` }} /></div>
              <span className="muted">{n}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

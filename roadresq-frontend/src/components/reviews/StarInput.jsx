import { useState } from 'react';
import { Star } from 'lucide-react';

const LABELS = ['', 'Poor', 'Fair', 'Good', 'Very good', 'Excellent'];

// Five tappable stars. value = 0 means nothing chosen yet.
export default function StarInput({ value, onChange, disabled = false }) {
  const [hover, setHover] = useState(0);
  const shown = hover || value;

  return (
    <div className="star-input" onMouseLeave={() => setHover(0)}>
      <div role="radiogroup" aria-label="Rating" className="star-input-row">
        {[1, 2, 3, 4, 5].map((n) => (
          <button
            key={n}
            type="button"
            role="radio"
            aria-checked={value === n}
            aria-label={`${n} star${n > 1 ? 's' : ''}`}
            className={`star-btn ${n <= shown ? 'on' : ''}`}
            onMouseEnter={() => setHover(n)}
            onClick={() => onChange(n)}
            disabled={disabled}
          >
            <Star size={36} />
          </button>
        ))}
      </div>
      <span className="star-label">{LABELS[shown] || 'Tap a star to rate'}</span>
    </div>
  );
}

import { useEffect, useState } from 'react';

// The value, but only after it has stopped changing for `delayMs` (used so we do not search on every key press).
export default function useDebounce(value, delayMs = 400) {
  const [debounced, setDebounced] = useState(value);
  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delayMs);
    return () => clearTimeout(timer);
  }, [value, delayMs]);
  return debounced;
}

import { useEffect, useRef, useState } from 'react';
import { Loader2, MapPin, Search, X } from 'lucide-react';
import useDebounce from '@/hooks/useDebounce';
import { searchPlaces } from '@/api/geocodeApi';

/**
 * A text box that suggests places while you type.
 *  text / onTextChange : the text in the box (owned by the parent)
 *  onSelect(place)     : the user picked a suggestion
 *  bias                : { latitude, longitude } to rank nearby places first (optional)
 */
export default function AddressSearchInput({ text, onTextChange, onSelect, bias, placeholder = 'Search a place, area or landmark' }) {
  const [suggestions, setSuggestions] = useState([]);
  const [open, setOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const typedByUser = useRef(''); // the last text the user typed (text we fill in ourselves must not trigger a search)
  const boxRef = useRef(null);
  const debouncedText = useDebounce(text, 450);

  useEffect(() => {
    if (debouncedText !== typedByUser.current) return undefined;
    const query = debouncedText.trim();
    if (query.length < 3) {
      setSuggestions([]);
      setMessage('');
      return undefined;
    }

    const controller = new AbortController();
    setLoading(true);
    setMessage('');
    searchPlaces(query, bias, controller.signal)
      .then((places) => {
        setSuggestions(places);
        setMessage(places.length === 0 ? 'No places found. Try another spelling, or tap the map.' : '');
        setOpen(true);
      })
      .catch((error) => {
        if (error.name === 'AbortError') return;
        setSuggestions([]);
        setMessage('Place search is unavailable right now. You can still tap the map.');
        setOpen(true);
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [debouncedText]);

  // close the list when clicking elsewhere
  useEffect(() => {
    const onDocumentClick = (event) => {
      if (boxRef.current && !boxRef.current.contains(event.target)) setOpen(false);
    };
    document.addEventListener('mousedown', onDocumentClick);
    return () => document.removeEventListener('mousedown', onDocumentClick);
  }, []);

  const handleChange = (event) => {
    typedByUser.current = event.target.value;
    onTextChange(event.target.value);
  };

  const handleSelect = (place) => {
    typedByUser.current = '';
    setSuggestions([]);
    setMessage('');
    setOpen(false);
    onSelect(place);
  };

  const handleClear = () => {
    typedByUser.current = '';
    setSuggestions([]);
    setMessage('');
    onTextChange('');
  };

  return (
    <div className="search-box" ref={boxRef}>
      <Search size={18} className="search-icon" />
      <input
        type="text"
        value={text}
        onChange={handleChange}
        onFocus={() => (suggestions.length > 0 || message) && setOpen(true)}
        placeholder={placeholder}
        autoComplete="off"
        aria-label="Search a place"
      />
      {loading && <Loader2 size={18} className="search-spinner" />}
      {!loading && text && (
        <button type="button" className="search-clear" onClick={handleClear} aria-label="Clear">
          <X size={16} />
        </button>
      )}

      {open && (suggestions.length > 0 || message) && (
        <ul className="suggestions">
          {suggestions.map((place) => (
            <li key={place.id}>
              <button type="button" onClick={() => handleSelect(place)}>
                <MapPin size={16} />
                <span>
                  <strong>{place.shortLabel}</strong>
                  <small>{place.label}</small>
                </span>
              </button>
            </li>
          ))}
          {message && <li className="suggestions-message">{message}</li>}
        </ul>
      )}
    </div>
  );
}

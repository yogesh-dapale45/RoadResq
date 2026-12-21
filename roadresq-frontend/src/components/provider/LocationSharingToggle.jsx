import { useEffect, useState } from 'react';
import { Radio } from 'lucide-react';
import { shareLocation } from '@/api/providerApi';
import useGeolocation from '@/hooks/useGeolocation';
import { getErrorMessage } from '@/utils/errors';
import { useToast } from '@/context/ToastContext';

// While you work on a job the customer follows you live, so your position is sent every 5 seconds.
// Otherwise one update a minute is enough to keep you "recently seen" for matching.
const JOB_INTERVAL_MS = 5 * 1000;
const IDLE_INTERVAL_MS = 60 * 1000;

export default function LocationSharingToggle({ enabled, onChange, hasActiveJob }) {
  const toast = useToast();
  const { getPosition } = useGeolocation();
  const [lastSent, setLastSent] = useState(null);
  const [customerCanSee, setCustomerCanSee] = useState(false);

  useEffect(() => {
    if (!enabled) return undefined;
    let stopped = false;

    const send = async () => {
      try {
        const { latitude, longitude } = await getPosition();
        const result = await shareLocation(latitude, longitude);
        if (!stopped) {
          setLastSent(new Date());
          setCustomerCanSee(Boolean(result.tracking));
        }
      } catch (err) {
        if (!stopped) toast.error(err?.response ? getErrorMessage(err) : 'Could not read your location');
      }
    };

    send();
    const timer = setInterval(send, hasActiveJob ? JOB_INTERVAL_MS : IDLE_INTERVAL_MS);
    return () => {
      stopped = true;
      clearInterval(timer);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [enabled, hasActiveJob]);

  return (
    <div className={`share-box ${enabled ? 'share-on' : ''}`}>
      <label className="checkbox-row">
        <input type="checkbox" checked={enabled} onChange={(e) => onChange(e.target.checked)} />
        <span>
          <strong>Share my live location</strong>
          <small className="muted block">
            {hasActiveJob
              ? 'Your customer follows you on the map while this is on.'
              : 'Keeps you visible to nearby customers while you wait for jobs.'}
          </small>
        </span>
      </label>
      {enabled && (
        <span className="share-status">
          <Radio size={14} />
          {lastSent ? `Sent ${lastSent.toLocaleTimeString()}${customerCanSee ? ' · customer can see you' : ''}` : 'Starting...'}
        </span>
      )}
    </div>
  );
}

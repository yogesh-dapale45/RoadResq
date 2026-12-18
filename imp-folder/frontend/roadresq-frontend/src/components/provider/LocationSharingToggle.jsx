import { useEffect, useState } from 'react';
import { updateProviderLocation } from '@/api/providerApi';
import useGeolocation from '@/hooks/useGeolocation';
import { getErrorMessage } from '@/utils/errors';
import { useToast } from '@/context/ToastContext';

const SHARE_EVERY_MS = 2 * 60 * 1000; // the backend ignores a provider whose location is older than 30 minutes

// While ticked (and this page is open), sends the phone's location to the server every 2 minutes.
export default function LocationSharingToggle() {
  const toast = useToast();
  const { getPosition } = useGeolocation();
  const [enabled, setEnabled] = useState(false);
  const [lastSent, setLastSent] = useState(null);

  useEffect(() => {
    if (!enabled) return undefined;
    let stopped = false;

    const send = async () => {
      try {
        const { latitude, longitude } = await getPosition();
        await updateProviderLocation(latitude, longitude);
        if (!stopped) setLastSent(new Date());
      } catch (err) {
        if (!stopped) toast.error(err?.response ? getErrorMessage(err) : 'Could not share your location');
      }
    };

    send();
    const timer = setInterval(send, SHARE_EVERY_MS);
    return () => {
      stopped = true;
      clearInterval(timer);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [enabled]);

  return (
    <div className="share-box">
      <label className="checkbox-row">
        <input type="checkbox" checked={enabled} onChange={(e) => setEnabled(e.target.checked)} />
        <span>Share my location automatically (every 2 minutes)</span>
      </label>
      {enabled && lastSent && <span className="muted">Last sent {lastSent.toLocaleTimeString()}</span>}
    </div>
  );
}

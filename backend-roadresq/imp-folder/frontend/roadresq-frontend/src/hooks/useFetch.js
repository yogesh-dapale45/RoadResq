import { useCallback, useEffect, useRef, useState } from 'react';
import { getErrorMessage } from '@/utils/errors';

/**
 * Loads data when the page opens (and again when `deps` change).
 *
 *   const { data, loading, error, reload } = useFetch(() => getMyRequests(status), [status]);
 *
 * reload()       -> fetch again and show the spinner
 * silentReload() -> fetch again without the spinner (used for auto-refresh)
 * setData(x)     -> replace the data yourself (e.g. with the response of an update call)
 */
export default function useFetch(fetcher, deps = []) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const latestCall = useRef(0);

  const load = useCallback(async (silent) => {
    const callId = ++latestCall.current; // ignore answers that arrive after a newer call started
    if (!silent) {
      setLoading(true);
      setError('');
    }
    try {
      const result = await fetcher();
      if (callId === latestCall.current) {
        setData(result);
        setError('');
      }
    } catch (err) {
      if (callId === latestCall.current) setError(getErrorMessage(err));
    } finally {
      if (callId === latestCall.current) setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps);

  useEffect(() => {
    load(false);
  }, [load]);

  const reload = useCallback(() => load(false), [load]);
  const silentReload = useCallback(() => load(true), [load]);

  return { data, setData, loading, error, reload, silentReload };
}

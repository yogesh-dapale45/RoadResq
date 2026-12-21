import { useEffect } from 'react';
import { popKeepAlive, pushKeepAlive } from '@/utils/session';

// Call inside a page that watches for the user (live tracking, waiting for jobs):
// while it is open the user is not logged out for inactivity.
export default function useKeepSessionAlive(active = true) {
  useEffect(() => {
    if (!active) return undefined;
    pushKeepAlive();
    return () => popKeepAlive();
  }, [active]);
}

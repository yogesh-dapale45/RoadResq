import { useState } from 'react';

/**
 * Asks the browser for the current position (works on localhost and https).
 *
 *   const { getPosition, loading, error } = useGeolocation();
 *   getPosition().then(({ latitude, longitude }) => ...).catch(() => {});
 */
export default function useGeolocation() {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const getPosition = () => {
    setError('');
    if (!navigator.geolocation) {
      const message = 'Your browser does not support location.';
      setError(message);
      return Promise.reject(new Error(message));
    }
    setLoading(true);
    return new Promise((resolve, reject) => {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          setLoading(false);
          resolve({
            latitude: Number(position.coords.latitude.toFixed(6)),
            longitude: Number(position.coords.longitude.toFixed(6)),
          });
        },
        () => {
          setLoading(false);
          const message = 'Could not get your location. Allow location access, or type it in.';
          setError(message);
          reject(new Error(message));
        },
        { enableHighAccuracy: true, timeout: 10000 }
      );
    });
  };

  return { getPosition, loading, error };
}

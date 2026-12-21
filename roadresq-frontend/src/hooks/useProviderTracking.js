import { useEffect, useRef, useState } from 'react';
import { Client } from '@stomp/stompjs';
import { getProviderLocation } from '@/api/trackingApi';
import { getFreshAccessToken, wsUrl } from '@/api/axiosClient';
import { getErrorMessage } from '@/utils/errors';

const POLL_WHEN_DISCONNECTED_MS = 10000;

/**
 * Follows the provider of a request.
 *  - one REST call gives the provider's name/phone and the last known position
 *  - a WebSocket (STOMP) then pushes every new position while the provider shares their location
 *  - if the WebSocket is down, the REST call is repeated every 10 s so the map still moves
 *
 * returns { info, position: {latitude, longitude, updatedAt, live} | null, connected, error }
 */
export default function useProviderTracking(requestId, enabled) {
  const [info, setInfo] = useState(null);
  const [position, setPosition] = useState(null);
  const [connected, setConnected] = useState(false);
  const [error, setError] = useState('');
  const connectedRef = useRef(false);

  // keep the newest position only (points can arrive from both REST and WebSocket)
  const acceptPosition = (point) =>
    setPosition((current) => (current && current.updatedAt > point.updatedAt ? current : point));

  // 1) REST
  useEffect(() => {
    if (!enabled) return undefined;
    let cancelled = false;

    const load = async () => {
      try {
        const result = await getProviderLocation(requestId);
        if (cancelled) return;
        setInfo(result);
        setError('');
        if (result.latitude !== null && result.latitude !== undefined) {
          acceptPosition({
            latitude: result.latitude,
            longitude: result.longitude,
            updatedAt: result.updatedAt,
            live: result.live,
          });
        }
      } catch (err) {
        if (!cancelled) setError(getErrorMessage(err));
      }
    };

    load();
    const timer = setInterval(() => {
      if (!connectedRef.current) load();
    }, POLL_WHEN_DISCONNECTED_MS);
    return () => {
      cancelled = true;
      clearInterval(timer);
    };
  }, [requestId, enabled]);

  // 2) WebSocket
  useEffect(() => {
    if (!enabled) return undefined;

    const client = new Client({
      brokerURL: wsUrl,
      reconnectDelay: 5000,
      heartbeatIncoming: 0,
      heartbeatOutgoing: 0,
      // a fresh token on every (re)connect: the access token lives only 15 minutes
      beforeConnect: async () => {
        try {
          const token = await getFreshAccessToken();
          client.connectHeaders = token ? { Authorization: `Bearer ${token}` } : {};
        } catch {
          client.connectHeaders = {}; // session expired: the connection will be refused
        }
      },
      onConnect: () => {
        connectedRef.current = true;
        setConnected(true);
        client.subscribe(`/topic/request/${requestId}/location`, (message) => {
          const point = JSON.parse(message.body);
          acceptPosition({
            latitude: point.latitude,
            longitude: point.longitude,
            updatedAt: point.updatedAt,
            live: true,
          });
        });
      },
      onWebSocketClose: () => {
        connectedRef.current = false;
        setConnected(false);
      },
      onStompError: () => {
        connectedRef.current = false;
        setConnected(false);
      },
    });
    client.activate();

    return () => {
      connectedRef.current = false;
      client.deactivate();
    };
  }, [requestId, enabled]);

  return { info, position, connected, error };
}

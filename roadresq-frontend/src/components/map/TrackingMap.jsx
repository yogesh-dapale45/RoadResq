import { useEffect, useRef } from 'react';
import { MapContainer, Marker, Polyline, Popup, TileLayer, useMap } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { customerIcon, liveProviderIcon } from './leafletIcons';
import { TILE_ATTRIBUTION, TILE_URL } from './mapConfig';

// Fits both points on screen the first time the provider appears; afterwards only follows if they leave the view.
function AutoView({ customer, provider }) {
  const map = useMap();
  const fitted = useRef(false);
  const providerLat = provider ? provider[0] : null;
  const providerLng = provider ? provider[1] : null;

  useEffect(() => {
    if (providerLat === null) {
      if (!fitted.current) map.setView(customer, 15);
      return;
    }
    if (!fitted.current) {
      map.fitBounds([customer, [providerLat, providerLng]], { padding: [60, 60], maxZoom: 16 });
      fitted.current = true;
    } else if (!map.getBounds().contains([providerLat, providerLng])) {
      map.panTo([providerLat, providerLng]);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [providerLat, providerLng]);

  return null;
}

/**
 * customer : [lat, lng]          where the vehicle is (always shown)
 * provider : [lat, lng] or null  the provider's live position (the car glides as new points arrive)
 */
export default function TrackingMap({ customer, provider = null, providerName = 'Your provider', height = 340 }) {
  return (
    <div className="map-box" style={{ height }}>
      <MapContainer center={customer} zoom={15} scrollWheelZoom style={{ height: '100%', width: '100%' }}>
        <TileLayer url={TILE_URL} attribution={TILE_ATTRIBUTION} />
        <AutoView customer={customer} provider={provider} />
        <Marker position={customer} icon={customerIcon}>
          <Popup>Breakdown location</Popup>
        </Marker>
        {provider && (
          <>
            <Polyline positions={[provider, customer]} pathOptions={{ color: '#4f46e5', weight: 3, dashArray: '6 10' }} />
            <Marker position={provider} icon={liveProviderIcon}>
              <Popup>{providerName}</Popup>
            </Marker>
          </>
        )}
      </MapContainer>
    </div>
  );
}

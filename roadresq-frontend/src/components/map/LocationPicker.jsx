import { useEffect, useRef, useState } from 'react';
import { Circle, MapContainer, Marker, Popup, TileLayer, useMap, useMapEvents } from 'react-leaflet';
import { Crosshair, Loader2 } from 'lucide-react';
import 'leaflet/dist/leaflet.css';
import useGeolocation from '@/hooks/useGeolocation';
import { reverseGeocode } from '@/api/geocodeApi';
import { formatDistance, isValidCoordinate } from '@/utils/geo';
import Alert from '@/components/common/Alert';
import AddressSearchInput from './AddressSearchInput';
import { customerIcon, providerIcon } from './leafletIcons';
import { DEFAULT_CENTER, DEFAULT_ZOOM, POINT_ZOOM, TILE_ATTRIBUTION, TILE_URL } from './mapConfig';

// tapping the map picks that point
function ClickToPick({ onPick }) {
  useMapEvents({ click: (event) => onPick(event.latlng.lat, event.latlng.lng) });
  return null;
}

// moves the map when the chosen point changes
function FlyToPoint({ position }) {
  const map = useMap();
  const lat = position ? position[0] : null;
  const lng = position ? position[1] : null;
  useEffect(() => {
    if (lat !== null && lng !== null) {
      map.flyTo([lat, lng], Math.max(map.getZoom(), POINT_ZOOM), { duration: 0.7 });
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [lat, lng]);
  return null;
}

/**
 * Choose a place three ways: type to search, tap the map, or drag the pin ("📍 My location" too).
 *
 *   value     : { latitude, longitude, address }
 *   onChange  : called with a complete new value each time
 *   providers : optional list of available providers to show as markers
 *   radiusKm  : optional, draws a circle of this radius around the chosen point (coverage area)
 */
export default function LocationPicker({ value, onChange, providers = [], radiusKm = null, height = 360 }) {
  const { getPosition, loading: locating, error: locationError } = useGeolocation();
  const [text, setText] = useState(value.address || '');
  const [resolving, setResolving] = useState(false);
  const latestPoint = useRef(null); // guards against a slow address lookup overwriting a newer choice

  const hasPoint = isValidCoordinate(value.latitude, value.longitude);
  const position = hasPoint ? [Number(value.latitude), Number(value.longitude)] : null;

  // when the parent changes the address (e.g. after a lookup), show it in the box
  useEffect(() => {
    setText(value.address || '');
  }, [value.address]);

  // choose a point, then look up its address in the background
  const pick = (lat, lng) => {
    const latitude = Number(lat.toFixed(6));
    const longitude = Number(lng.toFixed(6));
    latestPoint.current = `${latitude},${longitude}`;
    onChange({ latitude, longitude, address: '' });

    setResolving(true);
    reverseGeocode(latitude, longitude)
      .then((label) => {
        if (label && latestPoint.current === `${latitude},${longitude}`) {
          onChange({ latitude, longitude, address: label });
        }
      })
      .catch(() => {}) // no address is fine; the coordinates are what count
      .finally(() => setResolving(false));
  };

  const handleSelectPlace = (place) => {
    latestPoint.current = `${place.latitude},${place.longitude}`;
    setText(place.label);
    onChange({ latitude: place.latitude, longitude: place.longitude, address: place.label });
  };

  const handleTextChange = (newText) => {
    setText(newText);
    onChange({ ...value, address: newText }); // typed text is kept as the address even if no suggestion is picked
  };

  const useMyLocation = () => {
    getPosition()
      .then(({ latitude, longitude }) => pick(latitude, longitude))
      .catch(() => {}); // the hook keeps the message
  };

  return (
    <div className="location-picker">
      <div className="picker-toolbar">
        <AddressSearchInput
          text={text}
          onTextChange={handleTextChange}
          onSelect={handleSelectPlace}
          bias={position ? { latitude: position[0], longitude: position[1] } : null}
        />
        <button type="button" className="btn btn-secondary picker-locate" onClick={useMyLocation} disabled={locating}>
          {locating ? <Loader2 size={16} className="spin" /> : <Crosshair size={16} />}
          <span>My location</span>
        </button>
      </div>
      <Alert>{locationError}</Alert>

      <div className="map-box" style={{ height }}>
        <MapContainer center={position || DEFAULT_CENTER} zoom={position ? POINT_ZOOM : DEFAULT_ZOOM} scrollWheelZoom style={{ height: '100%', width: '100%' }}>
          <TileLayer url={TILE_URL} attribution={TILE_ATTRIBUTION} />
          <ClickToPick onPick={pick} />
          <FlyToPoint position={position} />

          {position && (
            <Marker
              position={position}
              icon={customerIcon}
              draggable
              eventHandlers={{
                dragend: (event) => {
                  const point = event.target.getLatLng();
                  pick(point.lat, point.lng);
                },
              }}
            />
          )}
          {position && radiusKm && (
            <Circle center={position} radius={radiusKm * 1000} pathOptions={{ color: '#4f46e5', weight: 1.5, fillOpacity: 0.08 }} />
          )}

          {providers.map((provider) => (
            <Marker key={provider.providerId} position={[provider.latitude, provider.longitude]} icon={providerIcon}>
              <Popup>
                <strong>{provider.name}</strong>
                <br />
                {formatDistance(provider.distanceKm)} from this spot
                <br />
                <small>Travels up to {provider.serviceRadiusKm} km</small>
                <br />
                <small>{provider.averageRating !== null && provider.averageRating !== undefined ? `★ ${Number(provider.averageRating).toFixed(1)} (${provider.ratingCount})` : 'New provider'}</small>
              </Popup>
            </Marker>
          ))}
        </MapContainer>
      </div>

      <p className="picker-hint">
        {resolving ? 'Finding the address...' : hasPoint ? `📍 ${position[0].toFixed(5)}, ${position[1].toFixed(5)}` : 'Search above, tap the map, or use “My location”. You can drag the pin to fine-tune.'}
      </p>
    </div>
  );
}

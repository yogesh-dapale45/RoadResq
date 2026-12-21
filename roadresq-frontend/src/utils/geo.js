const EARTH_RADIUS_KM = 6371;

// Straight-line distance between two points in km (Haversine formula).
export function distanceKm(lat1, lng1, lat2, lng2) {
  const toRad = (deg) => (deg * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLng = toRad(lng2 - lng1);
  const a = Math.sin(dLat / 2) ** 2 + Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
  return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

// Rough arrival time for a straight-line distance, assuming ~25 km/h in traffic. Only an estimate.
export const estimateEtaMinutes = (km, speedKmh = 25) => Math.max(1, Math.round((km / speedKmh) * 60));

export const isValidCoordinate = (lat, lng) =>
  lat !== '' && lng !== '' && lat !== null && lng !== null && lat !== undefined && lng !== undefined &&
  !Number.isNaN(Number(lat)) && !Number.isNaN(Number(lng)) &&
  Math.abs(Number(lat)) <= 90 && Math.abs(Number(lng)) <= 180;

export const formatDistance = (km) => (km < 1 ? `${Math.round(km * 1000)} m` : `${km.toFixed(1)} km`);

export function formatAge(seconds) {
  if (seconds < 5) return 'just now';
  if (seconds < 60) return `${seconds} s ago`;
  return `${Math.floor(seconds / 60)} min ago`;
}

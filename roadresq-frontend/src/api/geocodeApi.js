// Address search and "what is at this point?" using Photon (https://photon.komoot.io),
// a free search service built on OpenStreetMap data. No API key.
//
// It is called with plain fetch (NOT our axios client): we must never send our login token to a third party.
//
// Fair use: the public server is meant for light use. Search only starts after 3 letters and a short pause
// (see AddressSearchInput). For heavy production traffic, run your own Photon or use a paid geocoder.

const PHOTON_URL = 'https://photon.komoot.io';

// One GeoJSON "feature" from Photon -> { id, label, shortLabel, latitude, longitude }
export function featureToPlace(feature) {
  const props = feature.properties || {};
  const [longitude, latitude] = feature.geometry.coordinates;
  const street = [props.street, props.housenumber].filter(Boolean).join(' ');

  const parts = [props.name, street, props.district || props.locality, props.city || props.county, props.state, props.postcode, props.country];
  const unique = [];
  parts.filter(Boolean).forEach((part) => {
    if (!unique.includes(part)) unique.push(part);
  });

  return {
    id: `${props.osm_type || ''}${props.osm_id || ''}:${latitude},${longitude}`,
    label: unique.join(', '),
    shortLabel: props.name || street || props.city || unique[0] || 'Selected place',
    latitude,
    longitude,
  };
}

// Text -> up to 6 places. `near` ({latitude, longitude}) makes closer results rank higher.
export async function searchPlaces(query, near, signal) {
  const params = new URLSearchParams({ q: query, limit: '6', lang: 'en' });
  if (near) {
    params.set('lat', String(near.latitude));
    params.set('lon', String(near.longitude));
  }
  const response = await fetch(`${PHOTON_URL}/api/?${params.toString()}`, { signal });
  if (!response.ok) throw new Error(`Search failed (${response.status})`);
  const json = await response.json();
  return (json.features || []).map(featureToPlace).filter((place) => place.label);
}

// Point -> the address there ('' when nothing is found).
export async function reverseGeocode(latitude, longitude, signal) {
  const response = await fetch(`${PHOTON_URL}/reverse?lon=${longitude}&lat=${latitude}&lang=en`, { signal });
  if (!response.ok) throw new Error(`Lookup failed (${response.status})`);
  const json = await response.json();
  const feature = (json.features || [])[0];
  return feature ? featureToPlace(feature).label : '';
}

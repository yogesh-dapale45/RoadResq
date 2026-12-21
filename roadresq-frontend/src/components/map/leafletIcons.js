import L from 'leaflet';

// Marker icons built from HTML (no image files, so nothing breaks when the app is bundled).
// The look is in styles/global.css (.pin, .pin-customer, .pin-provider ...).

export const customerIcon = L.divIcon({
  html: '<div class="pin pin-customer"><span>📍</span></div>',
  className: 'pin-wrapper',
  iconSize: [40, 48],
  iconAnchor: [20, 48],
  popupAnchor: [0, -44],
});

export const providerIcon = L.divIcon({
  html: '<div class="pin pin-provider"><span>🚗</span></div>',
  className: 'pin-wrapper',
  iconSize: [38, 38],
  iconAnchor: [19, 19],
  popupAnchor: [0, -18],
});

// The provider being followed live: pulses, and glides between points (CSS transition on .provider-live-marker)
export const liveProviderIcon = L.divIcon({
  html: '<div class="pin pin-provider pin-live"><span>🚗</span></div>',
  className: 'pin-wrapper provider-live-marker',
  iconSize: [44, 44],
  iconAnchor: [22, 22],
  popupAnchor: [0, -20],
});

// OpenStreetMap's own tile server: free, no key. Fine for development and light use.
// For heavy production traffic switch to a hosted tile provider (MapTiler, Stadia, ...) or host tiles yourself.
export const TILE_URL = 'https://tile.openstreetmap.org/{z}/{x}/{y}.png';
export const TILE_ATTRIBUTION = '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors';

export const DEFAULT_CENTER = [20.5937, 78.9629]; // India, shown before a point is chosen
export const DEFAULT_ZOOM = 5;
export const POINT_ZOOM = 15;

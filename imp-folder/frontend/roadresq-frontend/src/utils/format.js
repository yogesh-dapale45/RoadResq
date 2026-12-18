export const formatPrice = (value) =>
  value === null || value === undefined ? '-' : `₹${Number(value).toFixed(2)}`;

export const formatDateTime = (iso) => (iso ? new Date(iso).toLocaleString() : '-');

export const formatStatus = (status) => String(status).replace(/_/g, ' ');

export const mapsLink = (latitude, longitude) =>
  `https://www.google.com/maps?q=${latitude},${longitude}`;

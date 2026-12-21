// Reads the (not secret) payload of our access token: { sub: id, role, email, exp }.
// This is only for showing the right screens. The server still checks the token on every call.
export function decodeJwt(token) {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(base64));
  } catch {
    return null;
  }
}

export function getUserFromToken(token) {
  const payload = token ? decodeJwt(token) : null;
  if (!payload || !payload.role) return null;
  return { id: Number(payload.sub), email: payload.email, role: payload.role };
}

// When does this access token expire? (milliseconds since 1970, or null)
export function getTokenExpiryMs(token) {
  const payload = token ? decodeJwt(token) : null;
  return payload && payload.exp ? payload.exp * 1000 : null;
}

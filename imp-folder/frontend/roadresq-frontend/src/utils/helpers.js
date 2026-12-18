// Removes '', null and undefined values, so optional fields are simply left out of the payload.
export function removeEmpty(object) {
  return Object.fromEntries(
    Object.entries(object).filter(([, value]) => value !== '' && value !== null && value !== undefined)
  );
}

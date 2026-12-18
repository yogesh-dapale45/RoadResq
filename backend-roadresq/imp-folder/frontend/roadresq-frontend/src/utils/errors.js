// Turns any axios error into one readable sentence.
// Backend errors look like: { message, status, statusCode, success:false, data: {field: "problem"} | null }
export function getErrorMessage(error) {
  if (error?.response) {
    const body = error.response.data;
    if (body && typeof body === 'object' && body.message) {
      const fieldErrors =
        body.data && typeof body.data === 'object' && !Array.isArray(body.data)
          ? Object.entries(body.data).map(([field, problem]) => `${field}: ${problem}`).join(', ')
          : '';
      return fieldErrors ? `${body.message} (${fieldErrors})` : body.message;
    }
    return `Request failed (${error.response.status})`;
  }
  if (error?.request) {
    return 'Cannot reach the server. Check that the gateway is running.';
  }
  return error?.message || 'Something went wrong';
}

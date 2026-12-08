const API_ROOT = import.meta.env.VITE_API_ROOT || '/api';

async function request(path, { token, method = 'GET', body, signal } = {}) {
  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(`${API_ROOT}${path}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
      signal,
    });
  } catch (error) {
    if (error.name === 'AbortError') throw error;
    throw new Error('Cannot reach the backend. Make sure Spring Boot is running on port 8080.');
  }

  if (response.status === 204) return null;

  const contentType = response.headers.get('content-type') || '';
  const payload = contentType.includes('application/json')
    ? await response.json().catch(() => null)
    : null;

  if (!response.ok) {
    const error = new Error(payload?.message || `Request failed (${response.status})`);
    error.status = response.status;
    error.payload = payload;
    throw error;
  }
  return payload;
}

export const api = {
  login: (employeeId, password) => request('/auth/login', {
    method: 'POST',
    body: { employeeId, password },
  }),
  exchangeOAuthCode: (code) => request('/auth/oauth/exchange', {
    method: 'POST',
    body: { code },
  }),
  me: (token) => request('/auth/me', { token }),
  adminSummary: (token) => request('/admin/summary', { token }),
  logout: (token) => request('/auth/logout', { token, method: 'POST' }),
  courses: (token) => request('/faculty/courses', { token }),
  students: (token, courseId, signal) => request(`/faculty/courses/${courseId}/students`, { token, signal }),
  gradeStudent: (token, courseId, studentId, marks) => request(
    `/faculty/courses/${courseId}/students/${studentId}/grade`,
    { token, method: 'PUT', body: { marks } },
  ),
  gradeGroup: (token, courseId, grades) => request(
    `/faculty/courses/${courseId}/grades/bulk`,
    { token, method: 'PUT', body: { grades } },
  ),
};

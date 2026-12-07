const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

async function request(path, options = {}) {
  const token = localStorage.getItem('skillconnect_token');
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers
  });

  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('application/json')
    ? await response.json()
    : null;

  if (!response.ok) {
    const error = new Error(data?.message || `Request failed (${response.status})`);
    error.status = response.status;
    error.fieldErrors = data?.fieldErrors || {};
    throw error;
  }

  return data;
}

export const authApi = {
  register: (payload) =>
    request('/api/auth/register', { method: 'POST', body: JSON.stringify(payload) }),
  login: (payload) =>
    request('/api/auth/login', { method: 'POST', body: JSON.stringify(payload) }),
  me: () => request('/api/auth/me')
};

export const courseApi = {
  getAll: ({ search = '', category = '' } = {}) => {
    const params = new URLSearchParams();
    if (search.trim()) params.set('search', search.trim());
    if (category && category !== 'All') params.set('category', category);
    const qs = params.toString();
    return request(`/api/courses${qs ? `?${qs}` : ''}`);
  },
  getCategories: () => request('/api/courses/categories'),
  getById: (id) => request(`/api/courses/${id}`),
  create: (payload) =>
    request('/api/courses', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id, payload) =>
    request(`/api/courses/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  remove: (id) =>
    request(`/api/courses/${id}`, { method: 'DELETE' })
};

export const enrollmentApi = {
  enroll: (payload) =>
    request('/api/enrollments', { method: 'POST', body: JSON.stringify(payload) }),
  getByStudent: (studentId) =>
    request(`/api/enrollments/student/${studentId}`),
  check: (studentId, courseId) =>
    request(`/api/enrollments/check?studentId=${studentId}&courseId=${courseId}`)
};

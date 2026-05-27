import axios from 'axios';

const API = axios.create({
  baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
});

// Attach JWT to every request
API.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Handle 401 globally
API.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// ── Auth ──────────────────────────────────────────────────
export const authAPI = {
  register: (data) => API.post('/auth/register', data),
  login: (data) => API.post('/auth/login', data),
};

// ── Repositories ──────────────────────────────────────────
export const repoAPI = {
  add: (data) => API.post('/repository/add', data),
  getAll: () => API.get('/repository/all'),
  getById: (id) => API.get(`/repository/${id}`),
  delete: (id) => API.delete(`/repository/${id}`),
};

// ── Analysis ──────────────────────────────────────────────
export const analysisAPI = {
  trigger: (repoId) => API.post(`/analysis/trigger/${repoId}`),
  getReports: (repoId) => API.get(`/analysis/reports/${repoId}`),
  getLatest: (repoId) => API.get(`/analysis/latest/${repoId}`),
  getHealthScore: (repoId) => API.get(`/analysis/health/${repoId}`),
  getPullRequests: (owner, repo) => API.get(`/analysis/github/pulls/${owner}/${repo}`),
  getCommits: (owner, repo) => API.get(`/analysis/github/commits/${owner}/${repo}`),
};

// ── Analytics ─────────────────────────────────────────────
export const analyticsAPI = {
  getDashboard: () => API.get('/analytics/dashboard'),
  getTrend: (weeks = 8) => API.get(`/analytics/trend?weeks=${weeks}`),
  getProductivity: () => API.get('/analytics/productivity'),
};

// ── Reports ───────────────────────────────────────────────
export const reportAPI = {
  downloadPdf: async (repoId, repoName) => {
    const response = await API.get(`/reports/pdf/${repoId}`, { responseType: 'blob' });
    const url = URL.createObjectURL(new Blob([response.data], { type: 'application/pdf' }));
    const a = document.createElement('a');
    a.href = url;
    a.download = `report-${repoName}.pdf`;
    a.click();
    URL.revokeObjectURL(url);
  },
};

export default API;

// src/services/apiClient.js
import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api/v1';
const API_ORIGIN = API_BASE_URL.replace(/\/api\/v1\/?$/, '');

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to all requests
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Handle response errors
apiClient.interceptors.response.use(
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

// Franchise API calls
export const franchiseAPI = {
  getAllFranchises: (page = 0, size = 10) =>
    apiClient.get(`/franchises?page=${page}&size=${size}`),

  getFranchiseById: (id) =>
    apiClient.get(`/franchises/${id}`),

  searchFranchises: (filters, page = 0, size = 10) =>
    apiClient.get('/franchises/search', {
      params: {
        ...Object.fromEntries(
          Object.entries(filters).filter(([, value]) => value !== undefined && value !== null && value !== '')
        ),
        page,
        size,
      },
    }),

  createFranchise: (franchiseData) =>
    apiClient.post('/franchises', franchiseData),

  createFranchiseWithImage: (franchiseData, image) => {
    const formData = new FormData();
    formData.append(
      'franchise',
      new Blob([JSON.stringify(franchiseData)], { type: 'application/json' })
    );
    formData.append('image', image);
    return apiClient.post('/franchises', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  updateFranchise: (id, franchiseData) =>
    apiClient.put(`/franchises/${id}`, franchiseData),

  updateFranchiseWithImage: (id, franchiseData, image) => {
    const formData = new FormData();
    formData.append(
      'franchise',
      new Blob([JSON.stringify(franchiseData)], { type: 'application/json' })
    );
    if (image) {
      formData.append('image', image);
    }
    return apiClient.put(`/franchises/${id}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  deleteFranchise: (id) =>
    apiClient.delete(`/franchises/${id}`),

  getVendorFranchises: (page = 0, size = 10) =>
    apiClient.get(`/franchises/vendor/my-franchises?page=${page}&size=${size}`),

  uploadFranchiseImage: (franchiseId, file) => {
    const formData = new FormData();
    formData.append('image', file);
    return apiClient.post(`/franchises/${franchiseId}/images`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },

  uploadImage: (file) => {
    const formData = new FormData();
    formData.append('image', file);
    return apiClient.post('/franchises/upload-image', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },

  addFranchiseImage: (franchiseId, imageData) =>
    apiClient.post(`/franchises/${franchiseId}/images`, imageData),
};

// Application API calls
export const applicationAPI = {
  applyForFranchise: (franchiseId, applicationData) =>
    apiClient.post(`/applications/franchise/${franchiseId}`, applicationData),

  getApplicationById: (id) =>
    apiClient.get(`/applications/${id}`),

  getMyApplications: (page = 0, size = 10) =>
    apiClient.get(`/applications/my-applications?page=${page}&size=${size}`),

  getVendorApplications: (page = 0, size = 10) =>
    apiClient.get(`/applications/vendor/received?page=${page}&size=${size}`),

  getFranchiseApplications: (franchiseId, page = 0, size = 10) =>
    apiClient.get(`/applications/franchise/${franchiseId}?page=${page}&size=${size}`),

  approveApplication: (applicationId) =>
    apiClient.post(`/applications/${applicationId}/approve`),

  rejectApplication: (applicationId, comment) =>
    apiClient.post(`/applications/${applicationId}/reject`, null, {
      params: { comment },
    }),

  updateStatus: (applicationId, status, vendorComment = '') =>
    apiClient.put(`/applications/${applicationId}/status`, { status, vendorComment }),
};

export const favoriteAPI = {
  addFavorite: (franchiseId) =>
    apiClient.post(`/favorites/${franchiseId}`),

  removeFavorite: (franchiseId) =>
    apiClient.delete(`/favorites/${franchiseId}`),

  getFavorites: (page = 0, size = 20) =>
    apiClient.get(`/favorites?page=${page}&size=${size}`),
};

export const notificationAPI = {
  getNotifications: (page = 0, size = 10) =>
    apiClient.get(`/notifications?page=${page}&size=${size}`),

  getUnreadCount: () =>
    apiClient.get('/notifications/unread-count'),

  markAsRead: (id) =>
    apiClient.put(`/notifications/${id}/read`),

  markAllAsRead: () =>
    apiClient.put('/notifications/read-all'),
};

export const reviewAPI = {
  createReview: (reviewData) =>
    apiClient.post('/reviews', reviewData),

  getReviews: (franchiseId, page = 0, size = 10) =>
    apiClient.get(`/reviews/${franchiseId}?page=${page}&size=${size}`),

  deleteReview: (id) =>
    apiClient.delete(`/reviews/${id}`),
};

// Admin API calls
export const adminAPI = {
  addCity: (city) =>
    apiClient.post('/admin/fields/city', { value: city }),

  addState: (state) =>
    apiClient.post('/admin/fields/state', { value: state }),

  addCategory: (category) =>
    apiClient.post('/admin/fields/category', { value: category }),

  getFieldOptions: (fieldType) =>
    apiClient.get(`/admin/fields/${fieldType}`),

  deleteFieldOption: (id) =>
    apiClient.delete(`/admin/fields/${id}`),
};

export const getAssetUrl = (url) => {
  if (!url) {
    return '';
  }

  if (/^https?:\/\//i.test(url)) {
    return url;
  }

  return `${API_ORIGIN}${url.startsWith('/') ? url : `/${url}`}`;
};

export default apiClient;

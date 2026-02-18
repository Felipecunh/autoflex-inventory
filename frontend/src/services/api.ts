import axios from 'axios';
import { Product, RawMaterial, ProductRawMaterial, ProductionSuggestion } from '../types';

const api = axios.create({
  baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// --- Products ---
export const productApi = {
  getAll: () => api.get<Product[]>('/products'),
  getById: (id: number) => api.get<Product>(`/products/${id}`),
  create: (data: Product) => api.post<Product>('/products', data),
  update: (id: number, data: Product) => api.put<Product>(`/products/${id}`, data),
  delete: (id: number) => api.delete(`/products/${id}`),
};

// --- Raw Materials ---
export const rawMaterialApi = {
  getAll: () => api.get<RawMaterial[]>('/raw-materials'),
  getById: (id: number) => api.get<RawMaterial>(`/raw-materials/${id}`),
  create: (data: RawMaterial) => api.post<RawMaterial>('/raw-materials', data),
  update: (id: number, data: RawMaterial) => api.put<RawMaterial>(`/raw-materials/${id}`, data),
  delete: (id: number) => api.delete(`/raw-materials/${id}`),
};

// --- Product Raw Materials (Association) ---
export const productRawMaterialApi = {
  getByProductId: (productId: number) =>
    api.get<ProductRawMaterial[]>(`/products/${productId}/raw-materials`),
  add: (productId: number, data: ProductRawMaterial) =>
    api.post<ProductRawMaterial>(`/products/${productId}/raw-materials`, data),
  update: (productId: number, id: number, data: ProductRawMaterial) =>
    api.put<ProductRawMaterial>(`/products/${productId}/raw-materials/${id}`, data),
  remove: (productId: number, id: number) =>
    api.delete(`/products/${productId}/raw-materials/${id}`),
};

// --- Production Suggestion ---
export const productionApi = {
  getSuggestion: () => api.get<ProductionSuggestion>('/production/suggestion'),
};

export default api;

import { apiRequest } from './api';
import { Product, Category, InventoryMovement, InventoryMovementType, PaginatedResponse } from '../types';

export const inventoryService = {
  getProducts: async (
    page: number = 0,
    size: number = 10,
    search: string = '',
    categoryId?: number,
    lowStock?: boolean
  ): Promise<PaginatedResponse<Product>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    params.append('paged', 'true');
    if (search) params.append('search', search);
    if (categoryId) params.append('categoryId', categoryId.toString());
    if (lowStock) params.append('lowStock', 'true');

    return apiRequest<PaginatedResponse<Product>>(`/api/products?${params.toString()}`);
  },

  getProductById: async (id: number): Promise<Product> => {
    return apiRequest<Product>(`/api/products/${id}`);
  },

  createProduct: async (data: {
    name: string;
    description?: string;
    sku: string;
    price: number;
    stock: number;
    minimumStock: number;
    categoryId?: number;
  }): Promise<Product> => {
    return apiRequest<Product>('/api/products', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  updateProduct: async (id: number, data: Partial<Product>): Promise<Product> => {
    return apiRequest<Product>(`/api/products/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    });
  },

  deleteProduct: async (id: number): Promise<void> => {
    return apiRequest<void>(`/api/products/${id}`, {
      method: 'DELETE',
    });
  },

  getCategories: async (): Promise<Category[]> => {
    const res = await apiRequest<Category[] | PaginatedResponse<Category>>('/api/categories');
    return Array.isArray(res) ? res : res?.content || [];
  },

  createCategory: async (data: { name: string; description?: string }): Promise<Category> => {
    return apiRequest<Category>('/api/categories', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  getMovements: async (
    page: number = 0,
    size: number = 10,
    productId?: number,
    type?: InventoryMovementType
  ): Promise<PaginatedResponse<InventoryMovement>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    if (productId) params.append('productId', productId.toString());
    if (type) params.append('type', type);

    return apiRequest<PaginatedResponse<InventoryMovement>>(`/api/inventory/movements?${params.toString()}`);
  },

  registerMovement: async (
    type: 'in' | 'out' | 'adjustment',
    data: {
      productId: number;
      quantity: number;
      projectId?: number;
      reason?: string;
    }
  ): Promise<InventoryMovement> => {
    return apiRequest<InventoryMovement>(`/api/inventory/${type}`, {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },
};

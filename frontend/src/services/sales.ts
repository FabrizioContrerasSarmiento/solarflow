import { apiRequest } from './api';
import { Sale, SaleStatus, PaginatedResponse } from '../types';

export const salesService = {
  getSales: async (
    page: number = 0,
    size: number = 10,
    search: string = '',
    status?: SaleStatus,
    customerId?: number
  ): Promise<PaginatedResponse<Sale>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    if (search) params.append('search', search);
    if (status) params.append('status', status);
    if (customerId) params.append('customerId', customerId.toString());

    return apiRequest<PaginatedResponse<Sale>>(`/api/sales?${params.toString()}`);
  },

  getSaleById: async (id: number): Promise<Sale> => {
    return apiRequest<Sale>(`/api/sales/${id}`);
  },

  createSale: async (data: {
    customerId: number;
    projectId?: number | null;
    amount: number;
    status?: SaleStatus;
    saleDate?: string;
  }): Promise<Sale> => {
    return apiRequest<Sale>('/api/sales', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  updateSale: async (
    id: number,
    data: {
      customerId: number;
      projectId?: number | null;
      amount: number;
      status: SaleStatus;
      saleDate?: string;
    }
  ): Promise<Sale> => {
    return apiRequest<Sale>(`/api/sales/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    });
  },

  deleteSale: async (id: number): Promise<void> => {
    return apiRequest<void>(`/api/sales/${id}`, {
      method: 'DELETE',
    });
  },
};

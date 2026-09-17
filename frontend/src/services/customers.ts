import { apiRequest } from './api';
import { Customer, PaginatedResponse, Project, Sale } from '../types';

export const customerService = {
  getCustomers: async (
    page: number = 0,
    size: number = 10,
    search: string = '',
    active?: boolean
  ): Promise<PaginatedResponse<Customer>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    if (search) params.append('search', search);
    if (active !== undefined) params.append('active', active.toString());

    return apiRequest<PaginatedResponse<Customer>>(`/api/customers?${params.toString()}`);
  },

  getCustomerById: async (id: number): Promise<Customer> => {
    return apiRequest<Customer>(`/api/customers/${id}`);
  },

  createCustomer: async (data: Partial<Customer>): Promise<Customer> => {
    return apiRequest<Customer>('/api/customers', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  updateCustomer: async (id: number, data: Partial<Customer>): Promise<Customer> => {
    return apiRequest<Customer>(`/api/customers/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    });
  },

  deleteCustomer: async (id: number): Promise<void> => {
    return apiRequest<void>(`/api/customers/${id}`, {
      method: 'DELETE',
    });
  },

  getCustomerProjects: async (id: number): Promise<Project[]> => {
    return apiRequest<Project[]>(`/api/customers/${id}/projects`);
  },

  getCustomerSales: async (id: number): Promise<Sale[]> => {
    return apiRequest<Sale[]>(`/api/customers/${id}/sales`);
  },
};

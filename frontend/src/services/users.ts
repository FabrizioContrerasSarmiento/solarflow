import { apiRequest } from './api';
import { User, UserRole, PaginatedResponse } from '../types';

export const userService = {
  getUsers: async (
    page: number = 0,
    size: number = 10,
    search: string = '',
    role?: UserRole,
    active?: boolean
  ): Promise<PaginatedResponse<User>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    if (search) params.append('search', search);
    if (role) params.append('role', role);
    if (active !== undefined) params.append('active', active.toString());

    return apiRequest<PaginatedResponse<User>>(`/api/users?${params.toString()}`);
  },

  getUserById: async (id: number): Promise<User> => {
    return apiRequest<User>(`/api/users/${id}`);
  },

  createUser: async (data: {
    name: string;
    email: string;
    password: string;
    role: UserRole;
  }): Promise<User> => {
    return apiRequest<User>('/api/users', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  updateUser: async (id: number, data: Partial<User>): Promise<User> => {
    return apiRequest<User>(`/api/users/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    });
  },

  deleteUser: async (id: number): Promise<void> => {
    return apiRequest<void>(`/api/users/${id}`, {
      method: 'DELETE',
    });
  },
};

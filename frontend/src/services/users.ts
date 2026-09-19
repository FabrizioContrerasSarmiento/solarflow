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

    const res = await apiRequest<User[] | PaginatedResponse<User>>(`/api/users?${params.toString()}`);
    if (Array.isArray(res)) {
      let filtered = res;
      if (search) {
        const lower = search.toLowerCase();
        filtered = filtered.filter(
          (u) => u.name?.toLowerCase().includes(lower) || u.email?.toLowerCase().includes(lower)
        );
      }
      if (role) {
        filtered = filtered.filter((u) => u.role === role);
      }
      if (active !== undefined) {
        filtered = filtered.filter((u) => u.active === active);
      }
      return {
        content: filtered,
        totalElements: filtered.length,
        totalPages: 1,
        size: filtered.length || size,
        number: 0,
      };
    }
    return res || { content: [], totalElements: 0, totalPages: 0, size, number: 0 };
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

  updateUser: async (
    id: number,
    data: { name?: string; email?: string; password?: string; role?: UserRole; active?: boolean }
  ): Promise<User> => {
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

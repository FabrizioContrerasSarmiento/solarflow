import { apiRequest } from './api';
import { Project, ProjectStatus, PaginatedResponse } from '../types';

export const projectService = {
  getProjects: async (
    page: number = 0,
    size: number = 10,
    search: string = '',
    status?: ProjectStatus,
    customerId?: number
  ): Promise<PaginatedResponse<Project>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    if (search) params.append('search', search);
    if (status) params.append('status', status);
    if (customerId) params.append('customerId', customerId.toString());

    return apiRequest<PaginatedResponse<Project>>(`/api/projects?${params.toString()}`);
  },

  getProjectById: async (id: number): Promise<Project> => {
    return apiRequest<Project>(`/api/projects/${id}`);
  },

  createProject: async (data: {
    name: string;
    description?: string;
    status?: ProjectStatus;
    startDate?: string;
    endDate?: string;
    customerId: number;
    responsibleUserId?: number;
  }): Promise<Project> => {
    return apiRequest<Project>('/api/projects', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  updateProject: async (id: number, data: Partial<Project>): Promise<Project> => {
    return apiRequest<Project>(`/api/projects/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    });
  },

  updateProjectStatus: async (id: number, status: ProjectStatus): Promise<Project> => {
    return apiRequest<Project>(`/api/projects/${id}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    });
  },

  deleteProject: async (id: number): Promise<void> => {
    return apiRequest<void>(`/api/projects/${id}`, {
      method: 'DELETE',
    });
  },
};

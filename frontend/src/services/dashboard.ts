import { apiRequest } from './api';
import { DashboardResponse, DashboardSummary, RecentSale, ProjectStatusSummary, SalesPeriodSummary } from '../types';

export const dashboardService = {
  getDashboard: async (startDate?: string, endDate?: string, limit: number = 5): Promise<DashboardResponse> => {
    const params = new URLSearchParams();
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);
    if (limit) params.append('limit', limit.toString());
    const query = params.toString() ? `?${params.toString()}` : '';
    return apiRequest<DashboardResponse>(`/api/dashboard${query}`);
  },

  getSummary: async (startDate?: string, endDate?: string): Promise<DashboardSummary> => {
    const params = new URLSearchParams();
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);
    const query = params.toString() ? `?${params.toString()}` : '';
    return apiRequest<DashboardSummary>(`/api/dashboard/summary${query}`);
  },

  getRecentSales: async (limit: number = 5): Promise<RecentSale[]> => {
    return apiRequest<RecentSale[]>(`/api/dashboard/recent-sales?limit=${limit}`);
  },

  getProjectsByStatus: async (): Promise<ProjectStatusSummary[]> => {
    return apiRequest<ProjectStatusSummary[]>('/api/dashboard/projects-by-status');
  },

  getSalesSummary: async (period: string = 'MONTH'): Promise<SalesPeriodSummary[]> => {
    return apiRequest<SalesPeriodSummary[]>(`/api/dashboard/sales-summary?period=${period}`);
  },
};

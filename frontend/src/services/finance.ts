import { apiRequest } from './api';
import { Invoice, Payment, Expense, Quote, PaginatedResponse, PaymentMethod, PaymentStatus, InvoiceStatus } from '../types';

export const financeService = {
  getInvoices: async (
    page: number = 0,
    size: number = 10,
    customerId?: number,
    status?: InvoiceStatus
  ): Promise<PaginatedResponse<Invoice>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    if (customerId) params.append('customerId', customerId.toString());
    if (status) params.append('status', status);

    return apiRequest<PaginatedResponse<Invoice>>(`/api/invoices?${params.toString()}`);
  },

  createInvoice: async (data: {
    number: string;
    customerId: number;
    projectId?: number;
    saleId?: number;
    amount: number;
    issueDate: string;
    dueDate?: string;
  }): Promise<Invoice> => {
    return apiRequest<Invoice>('/api/invoices', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  getPayments: async (invoiceId?: number): Promise<Payment[]> => {
    const url = invoiceId ? `/api/invoices/${invoiceId}/payments` : '/api/invoices/payments';
    return apiRequest<Payment[]>(url);
  },

  createPayment: async (data: {
    invoiceId: number;
    amount: number;
    paymentDate?: string;
    method: PaymentMethod;
    status?: PaymentStatus;
  }): Promise<Payment> => {
    return apiRequest<Payment>(`/api/invoices/${data.invoiceId}/payments`, {
      method: 'POST',
      body: JSON.stringify({
        amount: data.amount,
        method: data.method,
        paymentDate: data.paymentDate,
      }),
    });
  },

  getExpenses: async (
    page: number = 0,
    size: number = 10,
    search: string = '',
    categoryId?: number
  ): Promise<PaginatedResponse<Expense>> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());
    if (search) params.append('search', search);
    if (categoryId) params.append('categoryId', categoryId.toString());

    return apiRequest<PaginatedResponse<Expense>>(`/api/expenses?${params.toString()}`);
  },

  createExpense: async (data: {
    description: string;
    amount: number;
    categoryId?: number;
    expenseDate?: string;
  }): Promise<Expense> => {
    return apiRequest<Expense>('/api/expenses', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  getQuotes: async (page: number = 0, size: number = 10): Promise<PaginatedResponse<Quote>> => {
    return apiRequest<PaginatedResponse<Quote>>(`/api/quotes?page=${page}&size=${size}`);
  },

  createQuote: async (data: {
    customerId: number;
    projectId?: number;
    validUntil?: string;
    items: { productId: number; quantity: number; unitPrice: number }[];
  }): Promise<Quote> => {
    return apiRequest<Quote>('/api/quotes', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },
};

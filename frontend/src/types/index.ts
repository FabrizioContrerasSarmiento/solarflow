export type UserRole = 'ADMIN' | 'MANAGER' | 'EMPLOYEE';

export interface User {
  id: number;
  name: string;
  email: string;
  role: UserRole;
  active: boolean;
  createdAt?: string;
}

export interface Customer {
  id: number;
  name: string;
  email: string;
  phone?: string;
  taxId?: string;
  address?: string;
  active: boolean;
  createdAt?: string;
}

export type ProjectStatus = 'PLANNED' | 'IN_PROGRESS' | 'PAUSED' | 'COMPLETED' | 'CANCELLED';

export interface Project {
  id: number;
  name: string;
  description?: string;
  status: ProjectStatus;
  startDate?: string;
  endDate?: string;
  customerId?: number;
  customerName?: string;
  customer?: Customer;
  responsibleUserId?: number;
  responsibleUserName?: string;
  responsibleUser?: User;
  createdAt?: string;
}

export type SaleStatus = 'DRAFT' | 'CONFIRMED' | 'CANCELLED';

export interface Sale {
  id: number;
  customerId?: number;
  customerName?: string;
  customer?: Customer | { id: number; name: string };
  projectId?: number;
  projectName?: string;
  project?: Project | { id: number; name: string };
  amount: number;
  status: SaleStatus;
  saleDate: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface Category {
  id: number;
  name: string;
  description?: string;
  active?: boolean;
}

export interface Product {
  id: number;
  name: string;
  description?: string;
  sku: string;
  price: number;
  stock: number;
  minimumStock: number;
  category?: Category;
  active: boolean;
}

export type InventoryMovementType = 'IN' | 'OUT' | 'ADJUSTMENT';

export interface InventoryMovement {
  id: number;
  product: Product;
  quantity: number;
  type: InventoryMovementType;
  movementDate: string;
  user?: User;
  project?: Project;
  reason?: string;
  previousStock: number;
  newStock: number;
  createdAt?: string;
}

export type InvoiceStatus = 'ISSUED' | 'PAID' | 'PARTIALLY_PAID' | 'CANCELLED';

export interface Invoice {
  id: number;
  number: string;
  customer: Customer;
  project?: Project;
  sale?: Sale;
  amount: number;
  status: InvoiceStatus;
  issueDate: string;
  dueDate?: string;
  createdAt?: string;
}

export type PaymentMethod = 'CASH' | 'BANK_TRANSFER' | 'CREDIT_CARD' | 'DEBIT_CARD' | 'CHECK';
export type PaymentStatus = 'PENDING' | 'COMPLETED' | 'FAILED' | 'REFUNDED';

export interface Payment {
  id: number;
  invoice: Invoice;
  amount: number;
  paymentDate: string;
  method: PaymentMethod;
  status: PaymentStatus;
  createdAt?: string;
}

export interface Expense {
  id: number;
  description: string;
  amount: number;
  category?: Category;
  expenseDate: string;
  active: boolean;
  createdAt?: string;
}

export interface Quote {
  id: number;
  customer: Customer;
  project?: Project;
  totalAmount: number;
  status: string;
  issueDate: string;
  validUntil?: string;
  createdAt?: string;
}

export interface DashboardSummary {
  totalIncome: number;
  totalExpenses: number;
  balance: number;
  totalCustomers: number;
  activeProjects: number;
  completedProjects: number;
  pendingPayments: number;
  lowStockProducts: number;
}

export interface RecentSale {
  saleId: number;
  customerName: string;
  projectName?: string;
  amount: number;
  status: SaleStatus;
  saleDate: string;
}

export interface ProjectStatusSummary {
  status: ProjectStatus;
  count: number;
}

export interface SalesPeriodSummary {
  period: string;
  total: number;
  count: number;
}

export interface DashboardResponse {
  summary: DashboardSummary;
  recentSales: RecentSale[];
  projectsByStatus: ProjectStatusSummary[];
  salesSummary: SalesPeriodSummary[];
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

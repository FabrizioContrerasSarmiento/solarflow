'use client';

import React, { useEffect, useState, useCallback } from 'react';
import { AppShell } from '../../../components/layout/AppShell';
import { PageHeader } from '../../../components/ui/PageHeader';
import { Button } from '../../../components/ui/Button';
import { Table } from '../../../components/ui/Table';
import { Badge } from '../../../components/ui/Badge';
import { Pagination } from '../../../components/ui/Pagination';
import { Modal } from '../../../components/ui/Modal';
import { Input } from '../../../components/ui/Input';
import { Select } from '../../../components/ui/Select';
import { Loading } from '../../../components/ui/Loading';
import { ErrorState } from '../../../components/ui/ErrorState';
import { financeService } from '../../../services/finance';
import { customerService } from '../../../services/customers';
import { salesService } from '../../../services/sales';
import { Invoice, Payment, Expense, Quote, Customer, Sale, PaginatedResponse, PaymentMethod } from '../../../types';
import { FileText, DollarSign, TrendingDown } from 'lucide-react';

export default function FinancePage() {
  const [activeTab, setActiveTab] = useState<'invoices' | 'payments' | 'expenses' | 'quotes'>('invoices');

  const [invoicesData, setInvoicesData] = useState<PaginatedResponse<Invoice> | null>(null);
  const [paymentsData, setPaymentsData] = useState<Payment[]>([]);
  const [expensesData, setExpensesData] = useState<PaginatedResponse<Expense> | null>(null);
  const [quotesData, setQuotesData] = useState<PaginatedResponse<Quote> | null>(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);

  // Modals state
  const [isInvoiceModalOpen, setIsInvoiceModalOpen] = useState(false);
  const [isPaymentModalOpen, setIsPaymentModalOpen] = useState(false);
  const [isExpenseModalOpen, setIsExpenseModalOpen] = useState(false);

  const [customers, setCustomers] = useState<Customer[]>([]);
  const [sales, setSales] = useState<Sale[]>([]);

  // Forms
  const [invoiceForm, setInvoiceForm] = useState({ number: '', customerId: '', saleId: '', amount: '', issueDate: '' });
  const [paymentForm, setPaymentForm] = useState({ invoiceId: '', amount: '', method: 'BANK_TRANSFER' as PaymentMethod });
  const [expenseForm, setExpenseForm] = useState({ description: '', amount: '', expenseDate: '' });

  const [formError, setFormError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const fetchData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      if (activeTab === 'invoices') {
        const res = await financeService.getInvoices(page, 10);
        setInvoicesData(res);
      } else if (activeTab === 'payments') {
        const res = await financeService.getPayments();
        setPaymentsData(res);
      } else if (activeTab === 'expenses') {
        const res = await financeService.getExpenses(page, 10);
        setExpensesData(res);
      } else if (activeTab === 'quotes') {
        const res = await financeService.getQuotes(page, 10);
        setQuotesData(res);
      }
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setError((err as { message: string }).message);
      } else {
        setError('Error al cargar datos financieros.');
      }
    } finally {
      setLoading(false);
    }
  }, [activeTab, page]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  useEffect(() => {
    customerService.getCustomers(0, 100).then((res) => setCustomers(res.content)).catch(() => {});
    salesService.getSales(0, 100).then((res) => setSales(res.content)).catch(() => {});
  }, []);

  const handleInvoiceSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!invoiceForm.number || !invoiceForm.customerId || !invoiceForm.amount) {
      setFormError('Complete los campos obligatorios.');
      return;
    }
    setFormError('');
    setIsSubmitting(true);
    try {
      await financeService.createInvoice({
        number: invoiceForm.number,
        customerId: parseInt(invoiceForm.customerId),
        saleId: invoiceForm.saleId ? parseInt(invoiceForm.saleId) : undefined,
        amount: parseFloat(invoiceForm.amount),
        issueDate: invoiceForm.issueDate || new Date().toISOString().split('T')[0],
      });
      setIsInvoiceModalOpen(false);
      fetchData();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setFormError((err as { message: string }).message);
      } else {
        setFormError('Error al crear factura.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handlePaymentSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!paymentForm.invoiceId || !paymentForm.amount) {
      setFormError('Complete los campos obligatorios.');
      return;
    }
    setFormError('');
    setIsSubmitting(true);
    try {
      await financeService.createPayment({
        invoiceId: parseInt(paymentForm.invoiceId),
        amount: parseFloat(paymentForm.amount),
        method: paymentForm.method,
      });
      setIsPaymentModalOpen(false);
      fetchData();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setFormError((err as { message: string }).message);
      } else {
        setFormError('Error al registrar pago.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleExpenseSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!expenseForm.description || !expenseForm.amount) {
      setFormError('Complete los campos obligatorios.');
      return;
    }
    setFormError('');
    setIsSubmitting(true);
    try {
      await financeService.createExpense({
        description: expenseForm.description,
        amount: parseFloat(expenseForm.amount),
        expenseDate: expenseForm.expenseDate || new Date().toISOString().split('T')[0],
      });
      setIsExpenseModalOpen(false);
      fetchData();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setFormError((err as { message: string }).message);
      } else {
        setFormError('Error al registrar gasto.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const formatCurrency = (amount: number) => {
    return `$${(amount || 0).toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
  };

  const invoiceColumns = [
    { header: 'Número', accessorKey: 'number' as keyof Invoice, cell: (r: Invoice) => <span className="font-semibold">{r.number}</span> },
    { header: 'Cliente', cell: (r: Invoice) => r.customer ? r.customer.name : '—' },
    { header: 'Monto', cell: (r: Invoice) => <span className="font-bold">{formatCurrency(r.amount)}</span> },
    {
      header: 'Estado',
      cell: (r: Invoice) => (
        <Badge variant={r.status === 'PAID' ? 'success' : r.status === 'CANCELLED' ? 'danger' : 'warning'}>
          {r.status}
        </Badge>
      ),
    },
    { header: 'Fecha Emisión', cell: (r: Invoice) => new Date(r.issueDate).toLocaleDateString('es-AR') },
  ];

  const paymentColumns = [
    { header: 'ID Pago', accessorKey: 'id' as keyof Payment, cell: (r: Payment) => `#${r.id}` },
    { header: 'Factura', cell: (r: Payment) => r.invoice ? r.invoice.number : '—' },
    { header: 'Monto', cell: (r: Payment) => <span className="font-bold text-emerald-700">{formatCurrency(r.amount)}</span> },
    { header: 'Método', accessorKey: 'method' as keyof Payment },
    { header: 'Estado', cell: (r: Payment) => <Badge variant={r.status === 'COMPLETED' ? 'success' : 'neutral'}>{r.status}</Badge> },
    { header: 'Fecha', cell: (r: Payment) => new Date(r.paymentDate).toLocaleDateString('es-AR') },
  ];

  const expenseColumns = [
    { header: 'ID', accessorKey: 'id' as keyof Expense, cell: (r: Expense) => `#${r.id}` },
    { header: 'Descripción', accessorKey: 'description' as keyof Expense, cell: (r: Expense) => <span className="font-medium">{r.description}</span> },
    { header: 'Monto Gasto', cell: (r: Expense) => <span className="font-bold text-rose-600">{formatCurrency(r.amount)}</span> },
    { header: 'Fecha', cell: (r: Expense) => new Date(r.expenseDate).toLocaleDateString('es-AR') },
  ];

  const quoteColumns = [
    { header: 'ID Presupuesto', accessorKey: 'id' as keyof Quote, cell: (r: Quote) => `#${r.id}` },
    { header: 'Cliente', cell: (r: Quote) => r.customer ? r.customer.name : '—' },
    { header: 'Monto Total', cell: (r: Quote) => <span className="font-bold">{formatCurrency(r.totalAmount)}</span> },
    { header: 'Estado', cell: (r: Quote) => <Badge variant="info">{r.status}</Badge> },
    { header: 'Fecha Emisión', cell: (r: Quote) => new Date(r.issueDate).toLocaleDateString('es-AR') },
  ];

  return (
    <AppShell title="Finanzas y Facturación">
      <PageHeader
        title="Módulo Financiero"
        description="Gestión integral de facturas, cobranzas de pagos, egresos y presupuestos."
        action={
          <div className="flex gap-2">
            {activeTab === 'invoices' && (
              <Button onClick={() => {
                setInvoiceForm({ number: `INV-${Date.now().toString().slice(-4)}`, customerId: customers[0]?.id.toString() || '', saleId: '', amount: '', issueDate: new Date().toISOString().split('T')[0] });
                setIsInvoiceModalOpen(true);
              }}>
                <FileText className="w-4 h-4 mr-1.5" />
                Nueva Factura
              </Button>
            )}
            {activeTab === 'payments' && (
              <Button onClick={() => {
                setPaymentForm({ invoiceId: invoicesData?.content[0]?.id.toString() || '', amount: '', method: 'BANK_TRANSFER' });
                setIsPaymentModalOpen(true);
              }}>
                <DollarSign className="w-4 h-4 mr-1.5" />
                Registrar Pago
              </Button>
            )}
            {activeTab === 'expenses' && (
              <Button variant="danger" onClick={() => {
                setExpenseForm({ description: '', amount: '', expenseDate: new Date().toISOString().split('T')[0] });
                setIsExpenseModalOpen(true);
              }}>
                <TrendingDown className="w-4 h-4 mr-1.5" />
                Registrar Gasto
              </Button>
            )}
          </div>
        }
      />

      {/* Tabs */}
      <div className="flex border-b border-slate-200 mb-6">
        {[
          { key: 'invoices', label: 'Facturas Emitidas' },
          { key: 'payments', label: 'Historial de Pagos' },
          { key: 'expenses', label: 'Gastos y Egresos' },
          { key: 'quotes', label: 'Presupuestos' },
        ].map((tab) => (
          <button
            key={tab.key}
            onClick={() => {
              setActiveTab(tab.key as 'invoices' | 'payments' | 'expenses' | 'quotes');
              setPage(0);
            }}
            className={`px-4 py-2 text-sm font-semibold border-b-2 transition-colors ${
              activeTab === tab.key
                ? 'border-emerald-600 text-emerald-600'
                : 'border-transparent text-slate-500 hover:text-slate-700'
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {loading && <Loading message="Cargando información financiera..." />}
      {error && <ErrorState message={error} onRetry={fetchData} />}

      {!loading && !error && (
        <>
          {activeTab === 'invoices' && invoicesData && (
            <>
              <Table columns={invoiceColumns} data={invoicesData.content} keyExtractor={(r) => r.id} />
              <Pagination
                currentPage={invoicesData.number}
                totalPages={invoicesData.totalPages}
                totalElements={invoicesData.totalElements}
                pageSize={invoicesData.size}
                onPageChange={(p) => setPage(p)}
              />
            </>
          )}

          {activeTab === 'payments' && (
            <Table columns={paymentColumns} data={paymentsData} keyExtractor={(r) => r.id} />
          )}

          {activeTab === 'expenses' && expensesData && (
            <>
              <Table columns={expenseColumns} data={expensesData.content} keyExtractor={(r) => r.id} />
              <Pagination
                currentPage={expensesData.number}
                totalPages={expensesData.totalPages}
                totalElements={expensesData.totalElements}
                pageSize={expensesData.size}
                onPageChange={(p) => setPage(p)}
              />
            </>
          )}

          {activeTab === 'quotes' && quotesData && (
            <>
              <Table columns={quoteColumns} data={quotesData.content} keyExtractor={(r) => r.id} />
              <Pagination
                currentPage={quotesData.number}
                totalPages={quotesData.totalPages}
                totalElements={quotesData.totalElements}
                pageSize={quotesData.size}
                onPageChange={(p) => setPage(p)}
              />
            </>
          )}
        </>
      )}

      {/* Invoice Modal */}
      <Modal
        isOpen={isInvoiceModalOpen}
        onClose={() => setIsInvoiceModalOpen(false)}
        title="Crear Nueva Factura"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsInvoiceModalOpen(false)}>Cancelar</Button>
            <Button variant="primary" size="sm" onClick={handleInvoiceSubmit} isLoading={isSubmitting}>Emitir Factura</Button>
          </>
        }
      >
        <form onSubmit={handleInvoiceSubmit} className="space-y-4">
          {formError && <p className="text-xs text-rose-600 bg-rose-50 p-2 rounded">{formError}</p>}
          <Input label="Número de Factura *" required value={invoiceForm.number} onChange={(e) => setInvoiceForm({ ...invoiceForm, number: e.target.value })} />
          <Select label="Cliente *" value={invoiceForm.customerId} onChange={(e) => setInvoiceForm({ ...invoiceForm, customerId: e.target.value })} options={customers.map((c) => ({ value: c.id, label: c.name }))} />
          <Select label="Venta Vinculada (Opcional)" value={invoiceForm.saleId} onChange={(e) => setInvoiceForm({ ...invoiceForm, saleId: e.target.value })} options={[{ value: '', label: 'Sin venta' }, ...sales.map((s) => ({ value: s.id, label: `Venta #${s.id} - $${s.amount}` }))]} />
          <div className="grid grid-cols-2 gap-4">
            <Input label="Monto Total *" type="number" required value={invoiceForm.amount} onChange={(e) => setInvoiceForm({ ...invoiceForm, amount: e.target.value })} />
            <Input label="Fecha Emisión *" type="date" required value={invoiceForm.issueDate} onChange={(e) => setInvoiceForm({ ...invoiceForm, issueDate: e.target.value })} />
          </div>
        </form>
      </Modal>

      {/* Payment Modal */}
      <Modal
        isOpen={isPaymentModalOpen}
        onClose={() => setIsPaymentModalOpen(false)}
        title="Registrar Cobro / Pago"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsPaymentModalOpen(false)}>Cancelar</Button>
            <Button variant="primary" size="sm" onClick={handlePaymentSubmit} isLoading={isSubmitting}>Registrar Pago</Button>
          </>
        }
      >
        <form onSubmit={handlePaymentSubmit} className="space-y-4">
          {formError && <p className="text-xs text-rose-600 bg-rose-50 p-2 rounded">{formError}</p>}
          <Select label="Factura a Cobrar *" value={paymentForm.invoiceId} onChange={(e) => setPaymentForm({ ...paymentForm, invoiceId: e.target.value })} options={invoicesData?.content.map((i) => ({ value: i.id, label: `${i.number} - Total: $${i.amount}` })) || []} />
          <Input label="Monto de Pago *" type="number" required value={paymentForm.amount} onChange={(e) => setPaymentForm({ ...paymentForm, amount: e.target.value })} />
          <Select label="Método de Pago" value={paymentForm.method} onChange={(e) => setPaymentForm({ ...paymentForm, method: e.target.value as PaymentMethod })} options={[
            { value: 'BANK_TRANSFER', label: 'Transferencia Bancaria' },
            { value: 'CASH', label: 'Efectivo' },
            { value: 'CREDIT_CARD', label: 'Tarjeta de Crédito' },
            { value: 'CHECK', label: 'Cheque' },
          ]} />
        </form>
      </Modal>

      {/* Expense Modal */}
      <Modal
        isOpen={isExpenseModalOpen}
        onClose={() => setIsExpenseModalOpen(false)}
        title="Registrar Gasto u Operación"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsExpenseModalOpen(false)}>Cancelar</Button>
            <Button variant="danger" size="sm" onClick={handleExpenseSubmit} isLoading={isSubmitting}>Guardar Gasto</Button>
          </>
        }
      >
        <form onSubmit={handleExpenseSubmit} className="space-y-4">
          {formError && <p className="text-xs text-rose-600 bg-rose-50 p-2 rounded">{formError}</p>}
          <Input label="Descripción del Gasto *" required value={expenseForm.description} onChange={(e) => setExpenseForm({ ...expenseForm, description: e.target.value })} placeholder="Ej. Compra de conectores y cableado" />
          <div className="grid grid-cols-2 gap-4">
            <Input label="Monto Gasto *" type="number" required value={expenseForm.amount} onChange={(e) => setExpenseForm({ ...expenseForm, amount: e.target.value })} />
            <Input label="Fecha Gasto *" type="date" required value={expenseForm.expenseDate} onChange={(e) => setExpenseForm({ ...expenseForm, expenseDate: e.target.value })} />
          </div>
        </form>
      </Modal>
    </AppShell>
  );
}

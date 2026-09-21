'use client';

import React, { useEffect, useState, useCallback } from 'react';
import { AppShell } from '../../../components/layout/AppShell';
import { PageHeader } from '../../../components/ui/PageHeader';
import { SearchInput } from '../../../components/ui/SearchInput';
import { Select } from '../../../components/ui/Select';
import { Button } from '../../../components/ui/Button';
import { Table } from '../../../components/ui/Table';
import { Badge } from '../../../components/ui/Badge';
import { Pagination } from '../../../components/ui/Pagination';
import { Modal } from '../../../components/ui/Modal';
import { Input } from '../../../components/ui/Input';
import { Loading } from '../../../components/ui/Loading';
import { ErrorState } from '../../../components/ui/ErrorState';
import { ConfirmDialog } from '../../../components/ui/ConfirmDialog';
import { salesService } from '../../../services/sales';
import { customerService } from '../../../services/customers';
import { projectService } from '../../../services/projects';
import { Sale, SaleStatus, Customer, Project, PaginatedResponse } from '../../../types';
import { PlusCircle, Edit, Trash2, Eye } from 'lucide-react';

const formatDate = (dateStr?: string) => {
  if (!dateStr) return '—';
  const cleanStr = dateStr.includes('T') ? dateStr.split('T')[0] : dateStr;
  const parts = cleanStr.split('-');
  if (parts.length === 3) {
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  }
  return dateStr;
};

export default function SalesPage() {
  const [data, setData] = useState<PaginatedResponse<Sale> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Filters & Pagination
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<SaleStatus | ''>('');

  // Form Modal
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingSale, setEditingSale] = useState<Sale | null>(null);
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [projects, setProjects] = useState<Project[]>([]);
  const [formData, setFormData] = useState({
    customerId: '',
    projectId: '',
    amount: '',
    status: 'CONFIRMED' as SaleStatus,
    saleDate: '',
  });
  const [formError, setFormError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Detail Modal
  const [selectedSale, setSelectedSale] = useState<Sale | null>(null);

  // Delete Confirm
  const [deletingSale, setDeletingSale] = useState<Sale | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);

  const fetchSales = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await salesService.getSales(page, 10, search, statusFilter || undefined);
      setData(res);
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setError((err as { message: string }).message);
      } else {
        setError('Error al cargar la lista de ventas.');
      }
    } finally {
      setLoading(false);
    }
  }, [page, search, statusFilter]);

  useEffect(() => {
    fetchSales();
  }, [fetchSales]);

  useEffect(() => {
    Promise.all([
      customerService.getCustomers(0, 100, '', true),
      projectService.getProjects(0, 100, '', undefined),
    ])
      .then(([cRes, pRes]) => {
        setCustomers(cRes.content);
        setProjects(pRes.content);
      })
      .catch(() => {});
  }, []);

  const getSaleCustomerId = (sale: Sale): string => {
    if (sale.customerId != null) return sale.customerId.toString();
    if (sale.customer && typeof sale.customer === 'object' && 'id' in sale.customer && sale.customer.id != null) {
      return sale.customer.id.toString();
    }
    return '';
  };

  const getSaleProjectId = (sale: Sale): string => {
    if (sale.projectId != null) return sale.projectId.toString();
    if (sale.project && typeof sale.project === 'object' && 'id' in sale.project && sale.project.id != null) {
      return sale.project.id.toString();
    }
    return '';
  };

  const getCustomerName = (sale: Sale): string => {
    if (sale.customerName) return sale.customerName;
    if (sale.customer && typeof sale.customer === 'object' && 'name' in sale.customer && sale.customer.name) {
      return sale.customer.name;
    }
    const custId = sale.customerId ?? (sale.customer && typeof sale.customer === 'object' && 'id' in sale.customer ? sale.customer.id : undefined);
    if (custId != null) {
      const found = customers.find((c) => c.id === custId);
      if (found) return found.name;
    }
    return '—';
  };

  const getProjectName = (sale: Sale): string => {
    if (sale.projectName) return sale.projectName;
    if (sale.project && typeof sale.project === 'object' && 'name' in sale.project && sale.project.name) {
      return sale.project.name;
    }
    const projId = sale.projectId ?? (sale.project && typeof sale.project === 'object' && 'id' in sale.project ? sale.project.id : undefined);
    if (projId != null) {
      const found = projects.find((p) => p.id === projId);
      if (found) return found.name;
    }
    return 'Sin proyecto';
  };

  const availableProjects = React.useMemo(() => {
    if (!formData.customerId) return projects;
    return projects.filter((p) => {
      const pCustId = p.customerId ?? (p.customer && 'id' in p.customer ? p.customer.id : undefined);
      return !pCustId || pCustId.toString() === formData.customerId;
    });
  }, [projects, formData.customerId]);

  const handleOpenCreate = () => {
    setEditingSale(null);
    setFormData({
      customerId: '',
      projectId: '',
      amount: '',
      status: 'CONFIRMED',
      saleDate: new Date().toISOString().split('T')[0],
    });
    setFormError('');
    setIsFormOpen(true);
  };

  const handleOpenEdit = (sale: Sale, e: React.MouseEvent) => {
    e.stopPropagation();
    setEditingSale(sale);
    setFormData({
      customerId: getSaleCustomerId(sale),
      projectId: getSaleProjectId(sale),
      amount: sale.amount != null ? sale.amount.toString() : '',
      status: sale.status || 'CONFIRMED',
      saleDate: sale.saleDate ? sale.saleDate.split('T')[0] : '',
    });
    setFormError('');
    setIsFormOpen(true);
  };

  const handleFormSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!formData.customerId) {
      setFormError('Debe seleccionar un cliente.');
      return;
    }
    const parsedCustomerId = parseInt(formData.customerId, 10);
    if (isNaN(parsedCustomerId)) {
      setFormError('Cliente no válido.');
      return;
    }
    const parsedAmount = parseFloat(formData.amount);
    if (isNaN(parsedAmount) || parsedAmount <= 0) {
      setFormError('Ingrese un monto válido mayor a cero.');
      return;
    }
    const parsedProjectId = formData.projectId ? parseInt(formData.projectId, 10) : null;

    setFormError('');
    setIsSubmitting(true);
    try {
      const payload = {
        customerId: parsedCustomerId,
        projectId: parsedProjectId,
        amount: parsedAmount,
        status: formData.status,
        saleDate: formData.saleDate || undefined,
      };

      if (editingSale) {
        await salesService.updateSale(editingSale.id, payload);
      } else {
        await salesService.createSale(payload);
      }
      setIsFormOpen(false);
      fetchSales();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setFormError((err as { message: string }).message);
      } else {
        setFormError('Error al registrar la venta.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleDeleteConfirm = async () => {
    if (!deletingSale) return;
    setIsDeleting(true);
    try {
      await salesService.deleteSale(deletingSale.id);
      setDeletingSale(null);
      fetchSales();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        alert((err as { message: string }).message);
      } else {
        alert('Error al cancelar la venta.');
      }
    } finally {
      setIsDeleting(false);
    }
  };

  const formatCurrency = (amount: number) => {
    return `$${(amount || 0).toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
  };

  const columns = [
    { header: 'ID Venta', accessorKey: 'id' as keyof Sale, cell: (r: Sale) => `#${r.id}` },
    {
      header: 'Cliente',
      cell: (r: Sale) => <span className="font-semibold text-slate-900">{getCustomerName(r)}</span>,
    },
    {
      header: 'Proyecto',
      cell: (r: Sale) => {
        const pName = getProjectName(r);
        return pName !== 'Sin proyecto' ? (
          <span>{pName}</span>
        ) : (
          <span className="text-slate-400 italic">Sin proyecto</span>
        );
      },
    },
    {
      header: 'Monto Total',
      cell: (r: Sale) => <span className="font-bold text-slate-900">{formatCurrency(r.amount)}</span>,
    },
    {
      header: 'Estado',
      cell: (r: Sale) => (
        <Badge variant={r.status === 'CONFIRMED' ? 'success' : r.status === 'CANCELLED' ? 'danger' : 'neutral'}>
          {r.status}
        </Badge>
      ),
    },
    {
      header: 'Fecha',
      cell: (r: Sale) => (r.saleDate ? new Date(r.saleDate).toLocaleDateString('es-AR') : '—'),
    },
    {
      header: 'Acciones',
      cell: (r: Sale) => (
        <div className="flex items-center gap-2">
          <button
            onClick={() => setSelectedSale(r)}
            className="p-1.5 text-slate-400 hover:text-emerald-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Ver Detalle"
          >
            <Eye className="w-4 h-4" />
          </button>
          <button
            onClick={(e) => handleOpenEdit(r, e)}
            className="p-1.5 text-slate-400 hover:text-blue-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Editar"
          >
            <Edit className="w-4 h-4" />
          </button>
          <button
            onClick={() => setDeletingSale(r)}
            className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Cancelar / Eliminar"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      ),
    },
  ];

  return (
    <AppShell title="Ventas Comerciales">
      <PageHeader
        title="Gestión de Ventas"
        description="Administra los contratos comerciales, facturación y registros de ventas."
        action={
          <Button onClick={handleOpenCreate}>
            <PlusCircle className="w-4 h-4 mr-1.5" />
            Nueva Venta
          </Button>
        }
      />

      {/* Filter Toolbar */}
      <div className="flex flex-col sm:flex-row items-center justify-between gap-4 mb-4">
        <SearchInput
          value={search}
          onChange={(val) => {
            setSearch(val);
            setPage(0);
          }}
          placeholder="Buscar ventas..."
          className="w-full sm:max-w-md"
        />
        <Select
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value as SaleStatus);
            setPage(0);
          }}
          options={[
            { value: '', label: 'Todos los Estados' },
            { value: 'CONFIRMED', label: 'Confirmada' },
            { value: 'DRAFT', label: 'Borrador' },
            { value: 'CANCELLED', label: 'Cancelada' },
          ]}
          className="w-full sm:w-48"
        />
      </div>

      {loading && <Loading message="Cargando operaciones de venta..." />}

      {error && <ErrorState message={error} onRetry={fetchSales} />}

      {!loading && !error && data && (
        <>
          <Table columns={columns} data={data.content} keyExtractor={(r) => r.id} onRowClick={setSelectedSale} />
          <Pagination
            currentPage={data.number}
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            pageSize={data.size}
            onPageChange={(p) => setPage(p)}
          />
        </>
      )}

      {/* Create / Edit Form Modal */}
      <Modal
        isOpen={isFormOpen}
        onClose={() => setIsFormOpen(false)}
        title={editingSale ? 'Editar Venta' : 'Registrar Nueva Venta'}
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsFormOpen(false)} disabled={isSubmitting}>
              Cancelar
            </Button>
            <Button variant="primary" size="sm" onClick={handleFormSubmit} isLoading={isSubmitting}>
              {editingSale ? 'Guardar Cambios' : 'Registrar Venta'}
            </Button>
          </>
        }
      >
        <form onSubmit={handleFormSubmit} className="space-y-4">
          {formError && <p className="text-xs text-rose-600 bg-rose-50 p-2.5 rounded-lg">{formError}</p>}
          <Select
            label="Cliente *"
            value={formData.customerId}
            onChange={(e) => {
              const newCustId = e.target.value;
              setFormData((prev) => {
                const currentProject = projects.find((p) => p.id.toString() === prev.projectId);
                const pCustId = currentProject ? (currentProject.customerId ?? currentProject.customer?.id)?.toString() : undefined;
                const keepProject = !pCustId || pCustId === newCustId;
                return {
                  ...prev,
                  customerId: newCustId,
                  projectId: keepProject ? prev.projectId : '',
                };
              });
            }}
            options={[
              { value: '', label: 'Seleccionar cliente...' },
              ...customers.map((c) => ({ value: c.id.toString(), label: c.name })),
            ]}
          />
          <Select
            label="Proyecto Asociado (Opcional)"
            value={formData.projectId}
            onChange={(e) => setFormData((prev) => ({ ...prev, projectId: e.target.value }))}
            options={[
              { value: '', label: 'Ninguno / Venta directa' },
              ...availableProjects.map((p) => ({ value: p.id.toString(), label: p.name })),
            ]}
          />
          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Monto Total (ARS) *"
              type="number"
              step="0.01"
              required
              value={formData.amount}
              onChange={(e) => setFormData({ ...formData, amount: e.target.value })}
              placeholder="150000.00"
            />
            <Input
              label="Fecha de Venta *"
              type="date"
              required
              value={formData.saleDate}
              onChange={(e) => setFormData({ ...formData, saleDate: e.target.value })}
            />
          </div>
          <Select
            label="Estado"
            value={formData.status}
            onChange={(e) => setFormData({ ...formData, status: e.target.value as SaleStatus })}
            options={[
              { value: 'CONFIRMED', label: 'Confirmada' },
              { value: 'DRAFT', label: 'Borrador' },
              { value: 'CANCELLED', label: 'Cancelada' },
            ]}
          />
        </form>
      </Modal>

      {/* Detail Modal */}
      <Modal
        isOpen={!!selectedSale}
        onClose={() => setSelectedSale(null)}
        title={`Detalle de Venta #${selectedSale?.id}`}
      >
        {selectedSale && (
          <div className="space-y-4 text-xs">
            <div className="p-4 bg-slate-50 rounded-xl border border-slate-200/80 space-y-2">
              <div className="flex justify-between items-center">
                <span className="font-semibold text-slate-500 uppercase">Monto Total</span>
                <span className="text-lg font-bold text-slate-900">{formatCurrency(selectedSale.amount)}</span>
              </div>
              <div className="flex justify-between items-center">
                <span className="font-semibold text-slate-500">Estado</span>
                <Badge variant={selectedSale.status === 'CONFIRMED' ? 'success' : 'neutral'}>{selectedSale.status}</Badge>
              </div>
            </div>
            <div className="space-y-1 text-slate-700">
              <p><strong>Cliente:</strong> {getCustomerName(selectedSale)}</p>
              <p><strong>Proyecto:</strong> {getProjectName(selectedSale)}</p>
              <p><strong>Fecha:</strong> {formatDate(selectedSale.saleDate)}</p>
            </div>
          </div>
        )}
      </Modal>

      {/* Delete Confirmation */}
      <ConfirmDialog
        isOpen={!!deletingSale}
        onClose={() => setDeletingSale(null)}
        onConfirm={handleDeleteConfirm}
        title="Cancelar Venta"
        message={`¿Estás seguro de cancelar la venta #${deletingSale?.id}?`}
        confirmText="Cancelar Venta"
        isLoading={isDeleting}
      />
    </AppShell>
  );
}

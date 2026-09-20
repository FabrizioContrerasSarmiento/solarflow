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
import { customerService } from '../../../services/customers';
import { Customer, Project, PaginatedResponse } from '../../../types';
import { UserPlus, Edit, Trash2, Eye, Building2, Phone, Mail, MapPin } from 'lucide-react';

export default function CustomersPage() {
  const [data, setData] = useState<PaginatedResponse<Customer> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Filters & Pagination
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<'true' | 'false' | 'all'>('true');

  // Modals state
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingCustomer, setEditingCustomer] = useState<Customer | null>(null);
  const [formData, setFormData] = useState({ name: '', email: '', phone: '', taxId: '', address: '', active: true });
  const [formError, setFormError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Detail Modal
  const [selectedCustomer, setSelectedCustomer] = useState<Customer | null>(null);
  const [customerProjects, setCustomerProjects] = useState<Project[]>([]);
  const [loadingDetails, setLoadingDetails] = useState(false);

  // Delete Confirm Modal
  const [deletingCustomer, setDeletingCustomer] = useState<Customer | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);

  const fetchCustomers = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const activeParam = statusFilter === 'all' ? undefined : (statusFilter === 'true');
      const res = await customerService.getCustomers(page, 10, search, activeParam);
      setData(res);
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setError((err as { message: string }).message);
      } else {
        setError('Error al cargar la lista de clientes.');
      }
    } finally {
      setLoading(false);
    }
  }, [page, search, statusFilter]);

  useEffect(() => {
    fetchCustomers();
  }, [fetchCustomers]);

  const handleOpenCreate = () => {
    setEditingCustomer(null);
    setFormData({ name: '', email: '', phone: '', taxId: '', address: '', active: true });
    setFormError('');
    setIsFormOpen(true);
  };

  const handleOpenEdit = (customer: Customer, e: React.MouseEvent) => {
    e.stopPropagation();
    setEditingCustomer(customer);
    setFormData({
      name: customer.name || '',
      email: customer.email || '',
      phone: customer.phone || '',
      taxId: customer.taxId || '',
      address: customer.address || '',
      active: customer.active ?? true,
    });
    setFormError('');
    setIsFormOpen(true);
  };

  const handleFormSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');
    setIsSubmitting(true);
    try {
      if (editingCustomer) {
        await customerService.updateCustomer(editingCustomer.id, formData);
      } else {
        await customerService.createCustomer(formData);
      }
      setIsFormOpen(false);
      await fetchCustomers();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setFormError((err as { message: string }).message);
      } else {
        setFormError('Error al guardar la información del cliente.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleViewDetails = async (customer: Customer) => {
    setSelectedCustomer(customer);
    setLoadingDetails(true);
    try {
      const [projects] = await Promise.all([
        customerService.getCustomerProjects(customer.id),
      ]);
      setCustomerProjects(projects);
    } catch {
      setCustomerProjects([]);
    } finally {
      setLoadingDetails(false);
    }
  };

  const handleDeleteConfirm = async () => {
    if (!deletingCustomer) return;
    setIsDeleting(true);
    try {
      await customerService.deleteCustomer(deletingCustomer.id);
      setDeletingCustomer(null);
      await fetchCustomers();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        alert((err as { message: string }).message);
      } else {
        alert('Error al desactivar cliente.');
      }
    } finally {
      setIsDeleting(false);
    }
  };

  const columns = [
    {
      header: 'Cliente',
      cell: (row: Customer) => (
        <div className="flex items-center gap-3">
          <div className="w-8 h-8 rounded-full bg-emerald-50 text-emerald-700 flex items-center justify-center font-bold text-xs shrink-0 border border-emerald-200">
            {row.name ? row.name.charAt(0).toUpperCase() : 'C'}
          </div>
          <div>
            <div className="font-semibold text-slate-900">{row.name}</div>
            <div className="text-xs text-slate-400">{row.email}</div>
          </div>
        </div>
      ),
    },
    { header: 'CUIT / Tax ID', accessorKey: 'taxId' as keyof Customer, cell: (row: Customer) => row.taxId || '—' },
    { header: 'Teléfono', accessorKey: 'phone' as keyof Customer, cell: (row: Customer) => row.phone || '—' },
    {
      header: 'Estado',
      cell: (row: Customer) => (
        <Badge variant={row.active ? 'success' : 'danger'}>
          {row.active ? 'Activo' : 'Inactivo'}
        </Badge>
      ),
    },
    {
      header: 'Acciones',
      cell: (row: Customer) => (
        <div className="flex items-center gap-2">
          <button
            onClick={() => handleViewDetails(row)}
            className="p-1.5 text-slate-400 hover:text-emerald-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Ver Detalle"
          >
            <Eye className="w-4 h-4" />
          </button>
          <button
            onClick={(e) => handleOpenEdit(row, e)}
            className="p-1.5 text-slate-400 hover:text-blue-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Editar"
          >
            <Edit className="w-4 h-4" />
          </button>
          <button
            onClick={(e) => {
              e.stopPropagation();
              setDeletingCustomer(row);
            }}
            className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Desactivar (Borra la fila del cliente de la vista activa)"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      ),
    },
  ];

  return (
    <AppShell title="Clientes CRM">
      <PageHeader
        title="Gestión de Clientes"
        description="Administra la cartera comercial de clientes y consulta sus proyectos vinculados."
        action={
          <Button onClick={handleOpenCreate}>
            <UserPlus className="w-4 h-4 mr-1.5" />
            Nuevo Cliente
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
          placeholder="Buscar por nombre, email o CUIT..."
          className="w-full sm:max-w-md"
        />
        <Select
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value as 'true' | 'false' | 'all');
            setPage(0);
          }}
          options={[
            { value: 'true', label: 'Solo Clientes Activos' },
            { value: 'false', label: 'Solo Clientes Inactivos' },
            { value: 'all', label: 'Todos los Clientes' },
          ]}
          className="w-full sm:w-48"
        />
      </div>

      {loading && <Loading message="Cargando clientes..." />}

      {error && <ErrorState message={error} onRetry={fetchCustomers} />}

      {!loading && !error && data && (
        <>
          <Table columns={columns} data={data.content} keyExtractor={(r) => r.id} onRowClick={handleViewDetails} />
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
        title={editingCustomer ? 'Editar Cliente' : 'Nuevo Cliente'}
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsFormOpen(false)} disabled={isSubmitting}>
              Cancelar
            </Button>
            <Button variant="primary" size="sm" onClick={handleFormSubmit} isLoading={isSubmitting}>
              {editingCustomer ? 'Guardar Cambios' : 'Crear Cliente'}
            </Button>
          </>
        }
      >
        <form onSubmit={handleFormSubmit} className="space-y-4">
          {formError && <p className="text-xs text-rose-600 bg-rose-50 p-2.5 rounded-lg">{formError}</p>}
          <Input
            label="Nombre Completo / Razón Social"
            required
            value={formData.name}
            onChange={(e) => setFormData({ ...formData, name: e.target.value })}
            placeholder="Ej. Solar Tech S.A."
          />
          <Input
            label="Correo Electrónico"
            type="email"
            required
            value={formData.email}
            onChange={(e) => setFormData({ ...formData, email: e.target.value })}
            placeholder="contacto@solartech.com"
          />
          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Teléfono"
              value={formData.phone}
              onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
              placeholder="+54 11 1234-5678"
            />
            <Input
              label="CUIT / Tax ID"
              value={formData.taxId}
              onChange={(e) => setFormData({ ...formData, taxId: e.target.value })}
              placeholder="30-12345678-9"
            />
          </div>
          <Input
            label="Dirección"
            value={formData.address}
            onChange={(e) => setFormData({ ...formData, address: e.target.value })}
            placeholder="Av. Corrientes 1234, CABA"
          />
          {editingCustomer && (
            <Select
              label="Estado del Cliente"
              value={formData.active ? 'true' : 'false'}
              onChange={(e) => setFormData({ ...formData, active: e.target.value === 'true' })}
              options={[
                { value: 'true', label: 'Activo (Aparece en la tabla principal de clientes)' },
                { value: 'false', label: 'Inactivo (Oculto de la tabla activa)' },
              ]}
            />
          )}
        </form>
      </Modal>

      {/* Detail Profile Modal */}
      <Modal
        isOpen={!!selectedCustomer}
        onClose={() => setSelectedCustomer(null)}
        title="Perfil Detallado del Cliente"
        maxWidth="lg"
      >
        {selectedCustomer && (
          <div className="space-y-6">
            <div className="bg-slate-50 p-4 rounded-xl border border-slate-200/80 space-y-2">
              <div className="flex items-center justify-between">
                <h4 className="text-base font-bold text-slate-900">{selectedCustomer.name}</h4>
                <Badge variant={selectedCustomer.active ? 'success' : 'danger'}>
                  {selectedCustomer.active ? 'Activo' : 'Inactivo'}
                </Badge>
              </div>
              <div className="grid grid-cols-2 gap-2 text-xs text-slate-600 pt-2 border-t border-slate-200">
                <div className="flex items-center gap-1.5"><Mail className="w-3.5 h-3.5 text-slate-400" /> {selectedCustomer.email}</div>
                <div className="flex items-center gap-1.5"><Phone className="w-3.5 h-3.5 text-slate-400" /> {selectedCustomer.phone || '—'}</div>
                <div className="flex items-center gap-1.5"><Building2 className="w-3.5 h-3.5 text-slate-400" /> {selectedCustomer.taxId || '—'}</div>
                <div className="flex items-center gap-1.5"><MapPin className="w-3.5 h-3.5 text-slate-400" /> {selectedCustomer.address || '—'}</div>
              </div>
            </div>

            <div>
              <h5 className="text-xs font-bold text-slate-700 uppercase tracking-wider mb-2">Proyectos Asociados</h5>
              {loadingDetails ? (
                <p className="text-xs text-slate-400">Cargando proyectos...</p>
              ) : customerProjects.length === 0 ? (
                <p className="text-xs text-slate-400 italic">No hay proyectos asociados a este cliente.</p>
              ) : (
                <div className="space-y-2">
                  {customerProjects.map((p) => (
                    <div key={p.id} className="p-3 bg-white rounded-lg border border-slate-200 text-xs flex justify-between items-center">
                      <div>
                        <span className="font-semibold text-slate-900">{p.name}</span>
                        <p className="text-slate-500 text-[11px]">{p.description}</p>
                      </div>
                      <Badge variant={p.status}>{p.status}</Badge>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}
      </Modal>

      {/* Delete Confirmation */}
      <ConfirmDialog
        isOpen={!!deletingCustomer}
        onClose={() => setDeletingCustomer(null)}
        onConfirm={handleDeleteConfirm}
        title="Desactivar Cliente"
        message={`¿Estás seguro de desactivar al cliente "${deletingCustomer?.name}"? La fila se borrará de la tabla principal y se conservará su historial.`}
        confirmText="Desactivar y Eliminar Fila"
        isLoading={isDeleting}
      />
    </AppShell>
  );
}

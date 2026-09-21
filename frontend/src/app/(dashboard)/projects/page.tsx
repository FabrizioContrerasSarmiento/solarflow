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
import { projectService } from '../../../services/projects';
import { customerService } from '../../../services/customers';
import { Project, ProjectStatus, Customer, PaginatedResponse } from '../../../types';
import { Plus, Edit, Trash2, CheckCircle2, User } from 'lucide-react';

export default function ProjectsPage() {
  const [data, setData] = useState<PaginatedResponse<Project> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Filters & Pagination
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<ProjectStatus | ''>('');

  // Form Modal
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingProject, setEditingProject] = useState<Project | null>(null);
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    status: 'PLANNED' as ProjectStatus,
    startDate: '',
    endDate: '',
    customerId: '',
  });
  const [formError, setFormError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Status Change Modal
  const [statusModalProject, setStatusModalProject] = useState<Project | null>(null);
  const [selectedNewStatus, setSelectedNewStatus] = useState<ProjectStatus>('IN_PROGRESS');
  const [isUpdatingStatus, setIsUpdatingStatus] = useState(false);

  // Delete Confirm
  const [deletingProject, setDeletingProject] = useState<Project | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);

  const fetchProjects = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await projectService.getProjects(page, 10, search, statusFilter || undefined);
      setData(res);
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setError((err as { message: string }).message);
      } else {
        setError('Error al cargar la lista de proyectos.');
      }
    } finally {
      setLoading(false);
    }
  }, [page, search, statusFilter]);

  useEffect(() => {
    fetchProjects();
  }, [fetchProjects]);

  useEffect(() => {
    customerService.getCustomers(0, 100, '', true).then((res) => setCustomers(res.content)).catch(() => {});
  }, []);

  const handleOpenCreate = () => {
    setEditingProject(null);
    setFormData({
      name: '',
      description: '',
      status: 'PLANNED',
      startDate: new Date().toISOString().split('T')[0],
      endDate: '',
      customerId: customers.length > 0 ? customers[0].id.toString() : '',
    });
    setFormError('');
    setIsFormOpen(true);
  };

  const handleOpenEdit = (project: Project, e: React.MouseEvent) => {
    e.stopPropagation();
    setEditingProject(project);
    setFormData({
      name: project.name || '',
      description: project.description || '',
      status: project.status || 'PLANNED',
      startDate: project.startDate || '',
      endDate: project.endDate || '',
      customerId: project.customer ? project.customer.id.toString() : '',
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
    setFormError('');
    setIsSubmitting(true);
    try {
      if (editingProject) {
        await projectService.updateProject(editingProject.id, {
          ...formData,
          customerId: parseInt(formData.customerId),
          customer: { id: parseInt(formData.customerId) } as Customer,
        });
      } else {
        await projectService.createProject({
          ...formData,
          customerId: parseInt(formData.customerId),
        });
      }
      setIsFormOpen(false);
      fetchProjects();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setFormError((err as { message: string }).message);
      } else {
        setFormError('Error al guardar el proyecto.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleStatusUpdate = async () => {
    if (!statusModalProject) return;
    setIsUpdatingStatus(true);
    try {
      await projectService.updateProjectStatus(statusModalProject.id, selectedNewStatus);
      setStatusModalProject(null);
      fetchProjects();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        alert((err as { message: string }).message);
      } else {
        alert('Error al actualizar estado del proyecto.');
      }
    } finally {
      setIsUpdatingStatus(false);
    }
  };

  const handleDeleteConfirm = async () => {
    if (!deletingProject) return;
    setIsDeleting(true);
    try {
      await projectService.deleteProject(deletingProject.id);
      setDeletingProject(null);
      fetchProjects();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        alert((err as { message: string }).message);
      } else {
        alert('Error al eliminar proyecto.');
      }
    } finally {
      setIsDeleting(false);
    }
  };

  const statusProgressMap: Record<ProjectStatus, number> = {
    PLANNED: 20,
    IN_PROGRESS: 65,
    PAUSED: 50,
    COMPLETED: 100,
    CANCELLED: 0,
  };

  const columns = [
    {
      header: 'Proyecto',
      cell: (row: Project) => (
        <div>
          <div className="font-semibold text-slate-900">{row.name}</div>
          <div className="text-xs text-slate-400 line-clamp-1">{row.description || 'Sin descripción'}</div>
        </div>
      ),
    },
    {
      header: 'Cliente',
      cell: (row: Project) => row.customer ? row.customer.name : '—',
    },
    {
      header: 'Progreso',
      cell: (row: Project) => {
        const progress = statusProgressMap[row.status] || 0;
        return (
          <div className="w-32">
            <div className="flex justify-between text-[11px] text-slate-500 mb-1">
              <span>{progress}%</span>
            </div>
            <div className="w-full bg-slate-200 h-1.5 rounded-full overflow-hidden">
              <div
                className={`h-full transition-all ${
                  row.status === 'COMPLETED'
                    ? 'bg-emerald-500'
                    : row.status === 'CANCELLED'
                    ? 'bg-rose-500'
                    : 'bg-sky-500'
                }`}
                style={{ width: `${progress}%` }}
              />
            </div>
          </div>
        );
      },
    },
    {
      header: 'Estado',
      cell: (row: Project) => <Badge variant={row.status}>{row.status}</Badge>,
    },
    {
      header: 'Responsable',
      cell: (row: Project) => (
        <div className="flex items-center gap-1.5 text-xs text-slate-600">
          <User className="w-3.5 h-3.5 text-slate-400" />
          <span>{row.responsibleUser ? row.responsibleUser.name : 'No asignado'}</span>
        </div>
      ),
    },
    {
      header: 'Acciones',
      cell: (row: Project) => (
        <div className="flex items-center gap-2">
          <button
            onClick={() => {
              setStatusModalProject(row);
              setSelectedNewStatus(row.status);
            }}
            className="p-1.5 text-slate-400 hover:text-emerald-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Cambiar Estado"
          >
            <CheckCircle2 className="w-4 h-4" />
          </button>
          <button
            onClick={(e) => handleOpenEdit(row, e)}
            className="p-1.5 text-slate-400 hover:text-blue-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Editar"
          >
            <Edit className="w-4 h-4" />
          </button>
          <button
            onClick={() => setDeletingProject(row)}
            className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Eliminar"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      ),
    },
  ];

  return (
    <AppShell title="Proyectos e Instalaciones">
      <PageHeader
        title="Gestión de Proyectos"
        description="Supervisa instalaciones solares, avance de obras y asignación de responsables."
        action={
          <Button onClick={handleOpenCreate}>
            <Plus className="w-4 h-4 mr-1.5" />
            Nuevo Proyecto
          </Button>
        }
      />

      {/* Filter Bar */}
      <div className="flex flex-col sm:flex-row items-center justify-between gap-4 mb-4">
        <SearchInput
          value={search}
          onChange={(val) => {
            setSearch(val);
            setPage(0);
          }}
          placeholder="Buscar por nombre o descripción..."
          className="w-full sm:max-w-md"
        />
        <Select
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value as ProjectStatus);
            setPage(0);
          }}
          options={[
            { value: '', label: 'Todos los Estados' },
            { value: 'PLANNED', label: 'Planificado' },
            { value: 'IN_PROGRESS', label: 'En Progreso' },
            { value: 'PAUSED', label: 'Pausado' },
            { value: 'COMPLETED', label: 'Completado' },
            { value: 'CANCELLED', label: 'Cancelado' },
          ]}
          className="w-full sm:w-48"
        />
      </div>

      {loading && <Loading message="Cargando proyectos..." />}

      {error && <ErrorState message={error} onRetry={fetchProjects} />}

      {!loading && !error && data && (
        <>
          <Table columns={columns} data={data.content} keyExtractor={(r) => r.id} />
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
        title={editingProject ? 'Editar Proyecto' : 'Nuevo Proyecto'}
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsFormOpen(false)} disabled={isSubmitting}>
              Cancelar
            </Button>
            <Button variant="primary" size="sm" onClick={handleFormSubmit} isLoading={isSubmitting}>
              {editingProject ? 'Guardar Cambios' : 'Crear Proyecto'}
            </Button>
          </>
        }
      >
        <form onSubmit={handleFormSubmit} className="space-y-4">
          {formError && <p className="text-xs text-rose-600 bg-rose-50 p-2.5 rounded-lg">{formError}</p>}
          <Input
            label="Nombre del Proyecto"
            required
            value={formData.name}
            onChange={(e) => setFormData({ ...formData, name: e.target.value })}
            placeholder="Ej. Instalación Solar Parque Industrial"
          />
          <Input
            label="Descripción / Detalles"
            value={formData.description}
            onChange={(e) => setFormData({ ...formData, description: e.target.value })}
            placeholder="Instalación de 40 paneles solares 500W con inversor trifásico"
          />
          <Select
            label="Cliente Vinculado"
            value={formData.customerId}
            onChange={(e) => setFormData({ ...formData, customerId: e.target.value })}
            options={
              customers.length > 0
                ? customers.map((c) => ({ value: c.id, label: c.name }))
                : [{ value: '', label: 'Sin clientes disponibles' }]
            }
          />
          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Fecha Inicio"
              type="date"
              value={formData.startDate}
              onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
            />
            <Input
              label="Fecha Fin Estimada"
              type="date"
              value={formData.endDate}
              onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
            />
          </div>
          <Select
            label="Estado Inicial"
            value={formData.status}
            onChange={(e) => setFormData({ ...formData, status: e.target.value as ProjectStatus })}
            options={[
              { value: 'PLANNED', label: 'Planificado' },
              { value: 'IN_PROGRESS', label: 'En Progreso' },
              { value: 'PAUSED', label: 'Pausado' },
              { value: 'COMPLETED', label: 'Completado' },
              { value: 'CANCELLED', label: 'Cancelado' },
            ]}
          />
        </form>
      </Modal>

      {/* Status Change Modal */}
      <Modal
        isOpen={!!statusModalProject}
        onClose={() => setStatusModalProject(null)}
        title="Actualizar Estado del Proyecto"
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setStatusModalProject(null)} disabled={isUpdatingStatus}>
              Cancelar
            </Button>
            <Button variant="primary" size="sm" onClick={handleStatusUpdate} isLoading={isUpdatingStatus}>
              Actualizar Estado
            </Button>
          </>
        }
      >
        <div className="space-y-4">
          <p className="text-xs text-slate-600">
            Proyecto: <strong className="text-slate-900">{statusModalProject?.name}</strong>
          </p>
          <Select
            label="Nuevo Estado"
            value={selectedNewStatus}
            onChange={(e) => setSelectedNewStatus(e.target.value as ProjectStatus)}
            options={[
              { value: 'PLANNED', label: 'Planificado' },
              { value: 'IN_PROGRESS', label: 'En Progreso' },
              { value: 'PAUSED', label: 'Pausado' },
              { value: 'COMPLETED', label: 'Completado' },
              { value: 'CANCELLED', label: 'Cancelado' },
            ]}
          />
        </div>
      </Modal>

      {/* Delete Confirm */}
      <ConfirmDialog
        isOpen={!!deletingProject}
        onClose={() => setDeletingProject(null)}
        onConfirm={handleDeleteConfirm}
        title="Eliminar Proyecto"
        message={`¿Estás seguro de eliminar el proyecto "${deletingProject?.name}"? Se perderán las referencias guardadas.`}
        confirmText="Eliminar"
        isLoading={isDeleting}
      />
    </AppShell>
  );
}

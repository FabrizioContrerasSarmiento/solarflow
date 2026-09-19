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
import { userService } from '../../../services/users';
import { useAuth } from '../../../context/AuthContext';
import { User, UserRole, PaginatedResponse } from '../../../types';
import { UserPlus, Edit, Trash2, ShieldAlert } from 'lucide-react';

export default function UsersPage() {
  const { user: currentUser } = useAuth();
  const [data, setData] = useState<PaginatedResponse<User> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Filters & Pagination
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState<UserRole | ''>('');

  // Form Modal
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingUser, setEditingUser] = useState<User | null>(null);
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    password: '',
    role: 'EMPLOYEE' as UserRole,
    active: true,
  });
  const [formError, setFormError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Delete Confirm
  const [deletingUser, setDeletingUser] = useState<User | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);

  const fetchUsers = useCallback(async () => {
    if (currentUser?.role !== 'ADMIN') return;
    setLoading(true);
    setError('');
    try {
      const res = await userService.getUsers(page, 10, search, roleFilter || undefined);
      setData(res);
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setError((err as { message: string }).message);
      } else {
        setError('Error al cargar la lista de usuarios.');
      }
    } finally {
      setLoading(false);
    }
  }, [page, search, roleFilter, currentUser]);

  useEffect(() => {
    fetchUsers();
  }, [fetchUsers]);

  if (currentUser?.role !== 'ADMIN') {
    return (
      <AppShell title="Administración de Usuarios">
        <div className="p-12 text-center bg-white rounded-xl border border-slate-200 shadow-xs max-w-lg mx-auto mt-10">
          <ShieldAlert className="w-12 h-12 text-rose-500 mx-auto mb-3" />
          <h3 className="text-base font-bold text-slate-900 mb-1">Acceso Restringido</h3>
          <p className="text-xs text-slate-500">
            Únicamente los usuarios con rol <strong>ADMIN</strong> tienen autorización para administrar los usuarios del sistema.
          </p>
        </div>
      </AppShell>
    );
  }

  const handleOpenCreate = () => {
    setEditingUser(null);
    setFormData({ name: '', email: '', password: '', role: 'EMPLOYEE', active: true });
    setFormError('');
    setIsFormOpen(true);
  };

  const handleOpenEdit = (u: User, e: React.MouseEvent) => {
    e.stopPropagation();
    setEditingUser(u);
    setFormData({
      name: u.name || '',
      email: u.email || '',
      password: '',
      role: u.role || 'EMPLOYEE',
      active: u.active ?? true,
    });
    setFormError('');
    setIsFormOpen(true);
  };

  const handleFormSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');
    setIsSubmitting(true);
    try {
      if (editingUser) {
        const updatePayload: { name: string; email: string; role: UserRole; active: boolean; password?: string } = {
          name: formData.name,
          email: formData.email,
          role: formData.role,
          active: formData.active,
        };
        if (formData.password && formData.password.trim() !== '') {
          if (formData.password.length < 6) {
            setFormError('La contraseña debe tener al menos 6 caracteres.');
            setIsSubmitting(false);
            return;
          }
          updatePayload.password = formData.password;
        }
        await userService.updateUser(editingUser.id, updatePayload);
      } else {
        if (!formData.password || formData.password.length < 6) {
          setFormError('La contraseña es requerida y debe tener al menos 6 caracteres.');
          setIsSubmitting(false);
          return;
        }
        await userService.createUser(formData);
      }
      setIsFormOpen(false);
      fetchUsers();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setFormError((err as { message: string }).message);
      } else {
        setFormError('Error al guardar el usuario.');
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleDeleteConfirm = async () => {
    if (!deletingUser) return;
    setIsDeleting(true);
    try {
      await userService.deleteUser(deletingUser.id);
      setDeletingUser(null);
      fetchUsers();
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        alert((err as { message: string }).message);
      } else {
        alert('Error al eliminar usuario.');
      }
    } finally {
      setIsDeleting(false);
    }
  };

  const columns = [
    {
      header: 'Usuario',
      cell: (r: User) => (
        <div className="flex items-center gap-3">
          <div className="w-8 h-8 rounded-full bg-slate-900 text-white flex items-center justify-center font-bold text-xs">
            {r.name.charAt(0)}
          </div>
          <div>
            <div className="font-semibold text-slate-900">{r.name}</div>
            <div className="text-xs text-slate-400">{r.email}</div>
          </div>
        </div>
      ),
    },
    { header: 'Rol', cell: (r: User) => <Badge variant={r.role}>{r.role}</Badge> },
    {
      header: 'Estado',
      cell: (r: User) => <Badge variant={r.active ? 'success' : 'danger'}>{r.active ? 'Activo' : 'Inactivo'}</Badge>,
    },
    {
      header: 'Acciones',
      cell: (r: User) => (
        <div className="flex items-center gap-2">
          <button
            onClick={(e) => handleOpenEdit(r, e)}
            className="p-1.5 text-slate-400 hover:text-blue-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Editar / Cambiar contraseña / Estado"
          >
            <Edit className="w-4 h-4" />
          </button>
          <button
            onClick={() => setDeletingUser(r)}
            className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 rounded-lg transition-colors"
            title="Eliminar usuario"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      ),
    },
  ];

  return (
    <AppShell title="Administración de Usuarios">
      <PageHeader
        title="Gestión de Usuarios y Roles"
        description="Control de acceso basándose en roles (ADMIN, MANAGER, EMPLOYEE)."
        action={
          <Button onClick={handleOpenCreate}>
            <UserPlus className="w-4 h-4 mr-1.5" />
            Nuevo Usuario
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
          placeholder="Buscar usuarios..."
          className="w-full sm:max-w-md"
        />
        <Select
          value={roleFilter}
          onChange={(e) => {
            setRoleFilter(e.target.value as UserRole);
            setPage(0);
          }}
          options={[
            { value: '', label: 'Todos los Roles' },
            { value: 'ADMIN', label: 'ADMIN' },
            { value: 'MANAGER', label: 'MANAGER' },
            { value: 'EMPLOYEE', label: 'EMPLOYEE' },
          ]}
          className="w-full sm:w-48"
        />
      </div>

      {loading && <Loading message="Cargando usuarios..." />}
      {error && <ErrorState message={error} onRetry={fetchUsers} />}

      {!loading && !error && data && (
        <>
          <Table columns={columns} data={data?.content || []} keyExtractor={(r) => r.id} />
          <Pagination
            currentPage={data.number || 0}
            totalPages={data.totalPages || 1}
            totalElements={data.totalElements || 0}
            pageSize={data.size || 10}
            onPageChange={(p) => setPage(p)}
          />
        </>
      )}

      {/* Form Modal */}
      <Modal
        isOpen={isFormOpen}
        onClose={() => setIsFormOpen(false)}
        title={editingUser ? 'Editar Usuario' : 'Nuevo Usuario'}
        footer={
          <>
            <Button variant="outline" size="sm" onClick={() => setIsFormOpen(false)}>Cancelar</Button>
            <Button variant="primary" size="sm" onClick={handleFormSubmit} isLoading={isSubmitting}>Guardar Usuario</Button>
          </>
        }
      >
        <form onSubmit={handleFormSubmit} className="space-y-4">
          {formError && <p className="text-xs text-rose-600 bg-rose-50 p-2.5 rounded-lg">{formError}</p>}
          <Input label="Nombre Completo *" required value={formData.name} onChange={(e) => setFormData({ ...formData, name: e.target.value })} placeholder="Juan Pérez" />
          <Input label="Correo Electrónico *" type="email" required value={formData.email} onChange={(e) => setFormData({ ...formData, email: e.target.value })} placeholder="juan@solarflow.com" />
          {editingUser ? (
            <>
              <Input
                label="Nueva Contraseña (Opcional)"
                type="password"
                value={formData.password}
                onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                placeholder="Dejar en blanco para mantener contraseña actual"
              />
              <Select
                label="Estado de la Cuenta *"
                value={formData.active ? 'true' : 'false'}
                onChange={(e) => setFormData({ ...formData, active: e.target.value === 'true' })}
                options={[
                  { value: 'true', label: 'Activo (Acceso habilitado)' },
                  { value: 'false', label: 'Inactivo (Acceso bloqueado)' },
                ]}
              />
            </>
          ) : (
            <Input
              label="Contraseña *"
              type="password"
              required
              value={formData.password}
              onChange={(e) => setFormData({ ...formData, password: e.target.value })}
              placeholder="••••••••"
            />
          )}
          <Select label="Rol de Usuario *" value={formData.role} onChange={(e) => setFormData({ ...formData, role: e.target.value as UserRole })} options={[
            { value: 'EMPLOYEE', label: 'EMPLOYEE (Empleado operativo)' },
            { value: 'MANAGER', label: 'MANAGER (Gestión operativa)' },
            { value: 'ADMIN', label: 'ADMIN (Acceso total)' },
          ]} />
        </form>
      </Modal>

      {/* Delete Confirm */}
      <ConfirmDialog
        isOpen={!!deletingUser}
        onClose={() => setDeletingUser(null)}
        onConfirm={handleDeleteConfirm}
        title="Eliminar Usuario"
        message={`¿Estás seguro de eliminar permanentemente al usuario "${deletingUser?.name}"?`}
        confirmText="Eliminar"
        isLoading={isDeleting}
      />
    </AppShell>
  );
}

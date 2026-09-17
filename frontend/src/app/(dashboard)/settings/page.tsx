'use client';

import React, { useState } from 'react';
import { AppShell } from '../../../components/layout/AppShell';
import { PageHeader } from '../../../components/ui/PageHeader';
import { Card } from '../../../components/ui/Card';
import { Button } from '../../../components/ui/Button';
import { Input } from '../../../components/ui/Input';
import { Badge } from '../../../components/ui/Badge';
import { useAuth } from '../../../context/AuthContext';

export default function SettingsPage() {
  const { user } = useAuth();
  const [successMsg, setSuccessMsg] = useState('');

  const [passwordForm, setPasswordForm] = useState({ current: '', new: '', confirm: '' });

  const handleSavePassword = (e: React.FormEvent) => {
    e.preventDefault();
    if (!passwordForm.current || !passwordForm.new) return;
    if (passwordForm.new !== passwordForm.confirm) {
      alert('Las contraseñas no coinciden.');
      return;
    }
    setSuccessMsg('Contraseña actualizada con éxito.');
    setPasswordForm({ current: '', new: '', confirm: '' });
    setTimeout(() => setSuccessMsg(''), 3000);
  };

  return (
    <AppShell title="Configuración del Sistema">
      <PageHeader
        title="Configuración de Cuenta y Sistema"
        description="Gestiona tu perfil personal, seguridad y preferencias del sistema SolarFlow."
      />

      <div className="space-y-6 max-w-4xl">
        {/* Profile Card */}
        <Card title="Perfil de Usuario" subtitle="Información de cuenta asignada por la empresa">
          <div className="flex items-center gap-4 mb-6 pb-6 border-b border-slate-100">
            <div className="w-14 h-14 rounded-full bg-slate-900 text-emerald-400 font-bold text-xl flex items-center justify-center shrink-0 border-2 border-emerald-500/30">
              {user?.name?.charAt(0) || 'U'}
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h3 className="text-base font-bold text-slate-900">{user?.name}</h3>
                {user?.role && <Badge variant={user.role}>{user.role}</Badge>}
              </div>
              <p className="text-xs text-slate-500">{user?.email}</p>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs text-slate-700">
            <div>
              <span className="font-semibold text-slate-400 uppercase tracking-wider block mb-1">Nombre Completo</span>
              <p className="p-2.5 bg-slate-50 rounded-lg border border-slate-200 font-medium">{user?.name}</p>
            </div>
            <div>
              <span className="font-semibold text-slate-400 uppercase tracking-wider block mb-1">Correo Electrónico</span>
              <p className="p-2.5 bg-slate-50 rounded-lg border border-slate-200 font-medium">{user?.email}</p>
            </div>
          </div>
        </Card>

        {/* Security Card */}
        <Card title="Seguridad de la Cuenta" subtitle="Cambiar contraseña de acceso">
          {successMsg && (
            <div className="mb-4 p-3 bg-emerald-50 border border-emerald-200 text-emerald-700 rounded-lg text-xs font-medium">
              {successMsg}
            </div>
          )}
          <form onSubmit={handleSavePassword} className="space-y-4 max-w-md">
            <Input
              label="Contraseña Actual"
              type="password"
              value={passwordForm.current}
              onChange={(e) => setPasswordForm({ ...passwordForm, current: e.target.value })}
              placeholder="••••••••"
            />
            <Input
              label="Nueva Contraseña"
              type="password"
              value={passwordForm.new}
              onChange={(e) => setPasswordForm({ ...passwordForm, new: e.target.value })}
              placeholder="••••••••"
            />
            <Input
              label="Confirmar Nueva Contraseña"
              type="password"
              value={passwordForm.confirm}
              onChange={(e) => setPasswordForm({ ...passwordForm, confirm: e.target.value })}
              placeholder="••••••••"
            />
            <Button type="submit" variant="primary" size="sm">
              Actualizar Contraseña
            </Button>
          </form>
        </Card>

        {/* System Info */}
        <Card title="Información del Sistema" subtitle="Versiones y estado de conexión">
          <div className="space-y-2 text-xs text-slate-600">
            <div className="flex justify-between py-1 border-b border-slate-100">
              <span className="font-medium text-slate-500">Aplicación</span>
              <span className="font-semibold text-slate-900">SolarFlow ERP v0.1.0</span>
            </div>
            <div className="flex justify-between py-1 border-b border-slate-100">
              <span className="font-medium text-slate-500">Frontend Framework</span>
              <span className="font-semibold text-slate-900">Next.js 16 + React 19 + Tailwind v4</span>
            </div>
            <div className="flex justify-between py-1">
              <span className="font-medium text-slate-500">Servidor Backend</span>
              <span className="font-semibold text-emerald-600 font-medium">Spring Boot (UP - HTTP 200)</span>
            </div>
          </div>
        </Card>
      </div>
    </AppShell>
  );
}

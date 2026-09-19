'use client';

import React, { useEffect, useState, useCallback } from 'react';
import { AppShell } from '../../../components/layout/AppShell';
import { StatCard } from '../../../components/ui/StatCard';
import { Card } from '../../../components/ui/Card';
import { Badge } from '../../../components/ui/Badge';
import { Loading } from '../../../components/ui/Loading';
import { ErrorState } from '../../../components/ui/ErrorState';
import { BarChart } from '../../../components/charts/BarChart';
import { DonutChart } from '../../../components/charts/DonutChart';
import { dashboardService } from '../../../services/dashboard';
import { DashboardResponse } from '../../../types';
import { DollarSign, TrendingDown, Wallet, Users, Briefcase, CheckCircle, Clock, AlertTriangle } from 'lucide-react';

const formatDate = (dateStr?: string) => {
  if (!dateStr) return '—';
  const cleanStr = dateStr.includes('T') ? dateStr.split('T')[0] : dateStr;
  const parts = cleanStr.split('-');
  if (parts.length === 3) {
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  }
  return dateStr;
};

export default function DashboardPage() {
  const [data, setData] = useState<DashboardResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchDashboard = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await dashboardService.getDashboard();
      setData(res);
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'message' in err) {
        setError((err as { message: string }).message);
      } else {
        setError('Error al cargar la información del Dashboard.');
      }
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchDashboard();
  }, [fetchDashboard]);

  const formatCurrency = (amount: number) => {
    return `$${(amount || 0).toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
  };

  return (
    <AppShell title="Dashboard General">
      {loading && <Loading message="Cargando resumen del sistema..." />}

      {error && <ErrorState message={error} onRetry={fetchDashboard} />}

      {!loading && !error && data && (
        <div className="space-y-6">
          {/* Top Executive Stats */}
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard
              title="Ingresos Totales"
              value={formatCurrency(data.summary.totalIncome)}
              subtitle="Cobranzas y ventas confirmadas"
              icon={<DollarSign className="w-5 h-5" />}
            />
            <StatCard
              title="Gastos Totales"
              value={formatCurrency(data.summary.totalExpenses)}
              subtitle="Compras y egresos activos"
              icon={<TrendingDown className="w-5 h-5 text-rose-500" />}
            />
            <StatCard
              title="Balance Neto"
              value={formatCurrency(data.summary.balance)}
              subtitle="Ingresos menos Gastos"
              icon={<Wallet className="w-5 h-5 text-emerald-600" />}
            />
            <StatCard
              title="Cobros Pendientes"
              value={formatCurrency(data.summary.pendingPayments)}
              subtitle="Facturación por cobrar"
              icon={<Clock className="w-5 h-5 text-amber-500" />}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard
              title="Clientes Activos"
              value={data.summary.totalCustomers}
              subtitle="Clientes registrados en CRM"
              icon={<Users className="w-5 h-5" />}
            />
            <StatCard
              title="Proyectos Activos"
              value={data.summary.activeProjects}
              subtitle="En progreso o planificados"
              icon={<Briefcase className="w-5 h-5 text-sky-500" />}
            />
            <StatCard
              title="Proyectos Finalizados"
              value={data.summary.completedProjects}
              subtitle="Instalaciones completadas"
              icon={<CheckCircle className="w-5 h-5 text-emerald-600" />}
            />
            <StatCard
              title="Alerta de Inventario"
              value={data.summary.lowStockProducts}
              subtitle="Productos en stock bajo"
              icon={<AlertTriangle className="w-5 h-5 text-rose-500" />}
            />
          </div>

          {/* Central Analytics Section */}
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <Card title="Evolución Comercial de Ventas" subtitle="Total facturado acumulado por periodo" className="lg:col-span-2">
              <BarChart
                data={data.salesSummary.map((s) => ({
                  label: s.period,
                  value: s.total,
                }))}
              />
            </Card>

            <Card title="Distribución de Proyectos" subtitle="Estado de obras e instalaciones solares">
              <DonutChart data={data.projectsByStatus} />
            </Card>
          </div>

          {/* Bottom Recent Activity Table */}
          <Card title="Ventas Recientes" subtitle="Últimas transacciones registradas en el sistema">
            {data.recentSales.length === 0 ? (
              <p className="text-xs text-slate-400 py-4 text-center">No hay ventas registradas recientemente.</p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead>
                    <tr className="bg-slate-50 border-b border-slate-100 text-slate-500 font-semibold uppercase">
                      <th className="px-4 py-2.5">ID</th>
                      <th className="px-4 py-2.5">Cliente</th>
                      <th className="px-4 py-2.5">Proyecto</th>
                      <th className="px-4 py-2.5">Monto</th>
                      <th className="px-4 py-2.5">Estado</th>
                      <th className="px-4 py-2.5">Fecha</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 text-slate-700">
                    {data.recentSales.map((sale) => (
                      <tr key={sale.saleId} className="hover:bg-slate-50/50">
                        <td className="px-4 py-3 font-semibold text-slate-900">#{sale.saleId}</td>
                        <td className="px-4 py-3 font-medium">{sale.customerName}</td>
                        <td className="px-4 py-3 text-slate-500">{sale.projectName || '—'}</td>
                        <td className="px-4 py-3 font-bold text-slate-900">{formatCurrency(sale.amount)}</td>
                        <td className="px-4 py-3">
                          <Badge variant={sale.status === 'CONFIRMED' ? 'success' : 'neutral'}>
                            {sale.status}
                          </Badge>
                        </td>
                        <td className="px-4 py-3 text-slate-400">{formatDate(sale.saleDate)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </Card>
        </div>
      )}
    </AppShell>
  );
}

import React from 'react';
import { ProjectStatus } from '../../types';

interface DonutData {
  status: ProjectStatus;
  count: number;
}

interface DonutChartProps {
  data: DonutData[];
}

export const DonutChart: React.FC<DonutChartProps> = ({ data }) => {
  const total = data.reduce((acc, curr) => acc + curr.count, 0);

  const colors: Record<ProjectStatus, string> = {
    PLANNED: '#38BDF8', // sky-400
    IN_PROGRESS: '#10B981', // emerald-500
    PAUSED: '#F59E0B', // amber-500
    COMPLETED: '#64748B', // slate-500
    CANCELLED: '#F43F5E', // rose-500
  };

  const statusLabels: Record<ProjectStatus, string> = {
    PLANNED: 'Planificado',
    IN_PROGRESS: 'En Progreso',
    PAUSED: 'Pausado',
    COMPLETED: 'Completado',
    CANCELLED: 'Cancelado',
  };

  return (
    <div className="flex flex-col md:flex-row items-center justify-between gap-6 py-2">
      {/* Visual Indicator Ring */}
      <div className="relative w-36 h-36 flex items-center justify-center shrink-0">
        <svg viewBox="0 0 36 36" className="w-full h-full transform -rotate-90">
          <circle cx="18" cy="18" r="15.915" fill="none" stroke="#F1F5F9" strokeWidth="3.8" />
          {total > 0 &&
            (() => {
              let cumulative = 0;
              return data.map((d, i) => {
                if (d.count === 0) return null;
                const percent = (d.count / total) * 100;
                const dashArray = `${percent} ${100 - percent}`;
                const dashOffset = 100 - cumulative;
                cumulative += percent;
                return (
                  <circle
                    key={i}
                    cx="18"
                    cy="18"
                    r="15.915"
                    fill="none"
                    stroke={colors[d.status]}
                    strokeWidth="3.8"
                    strokeDasharray={dashArray}
                    strokeDashoffset={dashOffset}
                    className="transition-all duration-300"
                  />
                );
              });
            })()}
        </svg>
        <div className="absolute inset-0 flex flex-col items-center justify-center text-center">
          <span className="text-xl font-bold text-slate-900">{total}</span>
          <span className="text-[10px] text-slate-400 uppercase font-semibold">Proyectos</span>
        </div>
      </div>

      {/* Legend List */}
      <div className="w-full space-y-2">
        {data.map((item) => (
          <div key={item.status} className="flex items-center justify-between text-xs">
            <div className="flex items-center gap-2">
              <span
                className="w-2.5 h-2.5 rounded-full shrink-0"
                style={{ backgroundColor: colors[item.status] }}
              />
              <span className="text-slate-600 font-medium">{statusLabels[item.status]}</span>
            </div>
            <span className="font-semibold text-slate-900">{item.count}</span>
          </div>
        ))}
      </div>
    </div>
  );
};

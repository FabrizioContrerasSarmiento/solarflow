import React from 'react';

interface BarChartData {
  label: string;
  value: number;
}

interface BarChartProps {
  data: BarChartData[];
  height?: number;
}

export const BarChart: React.FC<BarChartProps> = ({ data, height = 220 }) => {
  if (data.length === 0) {
    return <div className="h-48 flex items-center justify-center text-xs text-slate-400">Sin datos de ventas</div>;
  }

  const maxValue = Math.max(...data.map((d) => d.value), 1);

  return (
    <div className="w-full flex flex-col justify-between" style={{ height: `${height}px` }}>
      <div className="flex-1 flex items-end gap-3 pt-6 pb-2 px-2">
        {data.map((item, idx) => {
          const heightPercent = Math.max((item.value / maxValue) * 100, 4);
          return (
            <div key={idx} className="flex-1 flex flex-col items-center gap-1 group relative">
              {/* Tooltip */}
              <div className="absolute -top-8 bg-slate-900 text-white text-[10px] font-medium px-2 py-0.5 rounded opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap z-10 shadow-md">
                ${item.value.toLocaleString('es-AR', { minimumFractionDigits: 2 })}
              </div>
              {/* Bar */}
              <div
                className="w-full bg-emerald-500 hover:bg-emerald-600 transition-all rounded-t-sm shadow-xs"
                style={{ height: `${heightPercent}%` }}
              />
            </div>
          );
        })}
      </div>
      <div className="flex items-center justify-between border-t border-slate-100 pt-2 px-2 text-[10px] font-medium text-slate-400 uppercase tracking-wider">
        {data.map((item, idx) => (
          <div key={idx} className="flex-1 text-center truncate">
            {item.label}
          </div>
        ))}
      </div>
    </div>
  );
};

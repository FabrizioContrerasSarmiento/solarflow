import React from 'react';

type BadgeVariant =
  | 'success'
  | 'warning'
  | 'danger'
  | 'info'
  | 'neutral'
  | 'PLANNED'
  | 'IN_PROGRESS'
  | 'PAUSED'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'ADMIN'
  | 'MANAGER'
  | 'EMPLOYEE';

interface BadgeProps {
  variant?: BadgeVariant;
  children: React.ReactNode;
  className?: string;
}

export const Badge: React.FC<BadgeProps> = ({ variant = 'neutral', children, className = '' }) => {
  const styles: Record<string, string> = {
    success: 'bg-emerald-50 text-emerald-700 border-emerald-200/80',
    warning: 'bg-amber-50 text-amber-700 border-amber-200/80',
    danger: 'bg-rose-50 text-rose-700 border-rose-200/80',
    info: 'bg-sky-50 text-sky-700 border-sky-200/80',
    neutral: 'bg-slate-100 text-slate-700 border-slate-200',

    PLANNED: 'bg-sky-50 text-sky-700 border-sky-200',
    IN_PROGRESS: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    PAUSED: 'bg-amber-50 text-amber-700 border-amber-200',
    COMPLETED: 'bg-slate-100 text-slate-800 border-slate-300 font-semibold',
    CANCELLED: 'bg-rose-50 text-rose-700 border-rose-200',

    ADMIN: 'bg-purple-50 text-purple-700 border-purple-200 font-medium',
    MANAGER: 'bg-blue-50 text-blue-700 border-blue-200 font-medium',
    EMPLOYEE: 'bg-slate-100 text-slate-700 border-slate-200 font-medium',
  };

  const badgeStyle = styles[variant] || styles.neutral;

  return (
    <span
      className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border ${badgeStyle} ${className}`}
    >
      {children}
    </span>
  );
};

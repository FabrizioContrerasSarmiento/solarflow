import React from 'react';
import { AlertTriangle, RefreshCw } from 'lucide-react';
import { Button } from './Button';

interface ErrorStateProps {
  title?: string;
  message?: string;
  onRetry?: () => void;
}

export const ErrorState: React.FC<ErrorStateProps> = ({
  title = 'Error al cargar datos',
  message = 'Ocurrió un problema al procesar la solicitud. Por favor intenta nuevamente.',
  onRetry,
}) => {
  return (
    <div className="flex flex-col items-center justify-center p-10 text-center bg-rose-50/50 rounded-xl border border-rose-200/80 my-4">
      <div className="p-3 bg-rose-100/80 text-rose-600 rounded-full mb-3">
        <AlertTriangle className="w-6 h-6" />
      </div>
      <h3 className="text-sm font-semibold text-rose-900 mb-1">{title}</h3>
      <p className="text-xs text-rose-700 max-w-md mb-4">{message}</p>
      {onRetry && (
        <Button variant="outline" size="sm" onClick={onRetry} className="bg-white hover:bg-rose-50 text-rose-700 border-rose-300">
          <RefreshCw className="w-3.5 h-3.5 mr-1.5" />
          Reintentar
        </Button>
      )}
    </div>
  );
};

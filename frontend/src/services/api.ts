const BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

export class ApiError extends Error {
  status: number;
  data: unknown;

  constructor(status: number, message: string, data?: unknown) {
    super(message);
    this.status = status;
    this.data = data;
  }
}

export async function apiRequest<T>(
  endpoint: string,
  options: RequestInit = {}
): Promise<T> {
  const token = typeof window !== 'undefined' ? localStorage.getItem('solarflow_token') : null;

  const isPublicEndpoint = endpoint === '/api/health' || endpoint.startsWith('/api/auth') || endpoint.startsWith('/oauth2/') || endpoint.startsWith('/login/oauth2/');

  if (!token && !isPublicEndpoint) {
    throw new ApiError(401, 'No tenés una sesión activa. Por favor, iniciá sesión nuevamente.');
  }

  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string>),
  };

  if (token && !isPublicEndpoint) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const response = await fetch(`${BASE_URL}${endpoint}`, {
    ...options,
    headers: headers as HeadersInit,
  });

  if (!response.ok) {
    let errorMessage = '';
    let errorData: Record<string, unknown> | null = null;
    try {
      errorData = await response.json();
      if (errorData && typeof errorData === 'object' && 'message' in errorData && typeof errorData.message === 'string') {
        errorMessage = errorData.message;
      }
    } catch {
      // Ignore JSON parse error
    }

    if (!errorMessage) {
      switch (response.status) {
        case 401:
          errorMessage = 'Tu sesión expiró o es inválida. Por favor, iniciá sesión nuevamente.';
          break;
        case 403:
          errorMessage = 'No tenés permisos para realizar esta acción.';
          break;
        case 404:
          errorMessage = 'El recurso solicitado no fue encontrado.';
          break;
        case 409:
          errorMessage = 'Existe un conflicto con los datos enviados (ej. registro duplicado o stock insuficiente).';
          break;
        case 422:
        case 400:
          errorMessage = 'La solicitud contiene datos inválidos o incompletos.';
          break;
        case 500:
        default:
          errorMessage = 'Ocurrió un error en el servidor. Intentá nuevamente más tarde.';
          break;
      }
    }

    if (response.status === 401 && typeof window !== 'undefined') {
      localStorage.removeItem('solarflow_token');
      localStorage.removeItem('solarflow_user');
    }

    throw new ApiError(response.status, errorMessage, errorData);
  }

  if (response.status === 204 || response.headers.get('content-length') === '0') {
    return {} as T;
  }

  return response.json();
}

import { HttpErrorResponse } from '@angular/common/http';

/** Cuerpo de error del backend (RFC 9457 ProblemDetail). */
interface ProblemBody {
  title?: string;
  detail?: string;
  status?: number;
  errors?: Record<string, string>;
}

const NETWORK_MESSAGE =
  'No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.';
const UNEXPECTED_MESSAGE = 'Ocurrió un error inesperado. Inténtalo de nuevo en unos minutos.';

/**
 * Error de la API ya traducido para la interfaz. El interceptor de errores convierte
 * todo HttpErrorResponse en ApiError, así los componentes solo tratan con este tipo.
 */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
    readonly title: string | null = null,
    /** Mensajes por campo cuando el backend rechaza un formulario (400). */
    readonly fieldErrors: Readonly<Record<string, string>> = {},
    /** Segundos de espera sugeridos por el backend (429). */
    readonly retryAfter: number | null = null,
  ) {
    super(message);
    this.name = 'ApiError';
  }

  static from(error: unknown): ApiError {
    if (error instanceof ApiError) {
      return error;
    }
    if (error instanceof HttpErrorResponse) {
      return ApiError.fromHttp(error);
    }
    if (error instanceof Error) {
      return new ApiError(0, error.message || UNEXPECTED_MESSAGE);
    }
    return new ApiError(0, UNEXPECTED_MESSAGE);
  }

  private static fromHttp(response: HttpErrorResponse): ApiError {
    if (response.status === 0) {
      return new ApiError(0, NETWORK_MESSAGE);
    }
    const body = ApiError.problemBody(response.error);
    const retryHeader = response.headers?.get('Retry-After');
    const retryAfter = retryHeader ? Number.parseInt(retryHeader, 10) || null : null;
    const message =
      body?.detail ?? (response.status >= 500 ? UNEXPECTED_MESSAGE : `Error ${response.status}`);
    return new ApiError(
      response.status,
      message,
      body?.title ?? null,
      body?.errors ?? {},
      retryAfter,
    );
  }

  private static problemBody(raw: unknown): ProblemBody | null {
    if (raw && typeof raw === 'object') {
      return raw as ProblemBody;
    }
    if (typeof raw === 'string') {
      try {
        return JSON.parse(raw) as ProblemBody;
      } catch {
        return null;
      }
    }
    return null;
  }

  hasStatus(...statuses: number[]): boolean {
    return statuses.includes(this.status);
  }

  get hasFieldErrors(): boolean {
    return Object.keys(this.fieldErrors).length > 0;
  }
}

/** Mensaje legible para cualquier error. */
export function errorMessage(error: unknown): string {
  return ApiError.from(error).message;
}

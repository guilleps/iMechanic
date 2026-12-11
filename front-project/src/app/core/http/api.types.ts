/** Página de resultados, igual a PageResponse del backend. */
export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface MessageResponse {
  message: string;
}

/** Referencia corta a una persona (mecánico, autor de una foto...). */
export interface PersonRef {
  id: number;
  fullName: string;
}

export const DEFAULT_PAGE_SIZE = 20;

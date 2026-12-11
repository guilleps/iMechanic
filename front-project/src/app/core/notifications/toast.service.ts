import { Injectable, signal } from '@angular/core';
import { errorMessage } from '../http/api-error';

export type ToastKind = 'success' | 'error' | 'info';

export interface Toast {
  id: number;
  kind: ToastKind;
  message: string;
}

const DURATION_MS: Record<ToastKind, number> = { success: 3500, info: 4500, error: 6500 };

/** Avisos breves en la esquina de la pantalla. */
@Injectable({ providedIn: 'root' })
export class ToastService {
  private nextId = 1;
  private readonly items = signal<Toast[]>([]);
  readonly toasts = this.items.asReadonly();

  success(message: string): void {
    this.show('success', message);
  }

  info(message: string): void {
    this.show('info', message);
  }

  /** Acepta un mensaje o cualquier error (muestra su mensaje legible). */
  error(error: unknown): void {
    this.show('error', typeof error === 'string' ? error : errorMessage(error));
  }

  dismiss(id: number): void {
    this.items.update((items) => items.filter((toast) => toast.id !== id));
  }

  private show(kind: ToastKind, message: string): void {
    const toast: Toast = { id: this.nextId++, kind, message };
    this.items.update((items) => [...items.slice(-3), toast]);
    setTimeout(() => this.dismiss(toast.id), DURATION_MS[kind]);
  }
}

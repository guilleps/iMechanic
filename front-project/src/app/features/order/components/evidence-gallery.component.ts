import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { ConfirmService } from '../../../core/notifications/confirm.service';
import { ToastService } from '../../../core/notifications/toast.service';
import { imageFileError } from '../../../core/utils/files';
import { IconComponent } from '../../../shared/ui/icon.component';
import { ModalComponent } from '../../../shared/ui/modal.component';
import { Evidence } from '../data/order.models';

interface PendingPhoto {
  file: File;
  previewUrl: string;
}

/**
 * Fotos de una orden. Con upload, permite tomar una foto con la cámara del celular (o elegirla)
 * y subirla con una nota; con remove y canDelete, borrar las permitidas.
 */
@Component({
  selector: 'app-evidence-gallery',
  imports: [FormsModule, DatePipe, IconComponent, ModalComponent],
  template: `
    @if (upload()) {
      <div class="mb-4 print:hidden">
        @if (pending(); as photo) {
          <div class="flex flex-col gap-3 rounded-lg border border-gray-200 p-3 sm:flex-row">
            <img
              [src]="photo.previewUrl"
              alt="Foto por subir"
              class="h-32 w-full rounded-md object-cover sm:w-40"
            />
            <div class="flex flex-1 flex-col gap-2">
              <label class="label" for="evidenceNote">Nota (opcional)</label>
              <input
                id="evidenceNote"
                class="input"
                maxlength="500"
                placeholder="Ej.: rayón en la puerta izquierda"
                [(ngModel)]="note"
              />
              <div class="mt-auto flex justify-end gap-2">
                <button
                  type="button"
                  class="btn btn-secondary btn-sm"
                  [disabled]="uploading()"
                  (click)="clearPending()"
                >
                  Descartar
                </button>
                <button
                  type="button"
                  class="btn btn-primary btn-sm"
                  [disabled]="uploading()"
                  (click)="send(photo)"
                >
                  {{ uploading() ? 'Subiendo...' : 'Subir foto' }}
                </button>
              </div>
            </div>
          </div>
        } @else {
          <label class="btn btn-secondary cursor-pointer">
            <app-icon name="camera" size="size-4" /> Tomar o elegir foto
            <input
              type="file"
              class="sr-only"
              accept="image/jpeg,image/png,image/webp"
              capture="environment"
              (change)="onFile($event)"
            />
          </label>
        }
      </div>
    }

    @if (evidences().length) {
      <ul class="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-4">
        @for (evidence of evidences(); track evidence.id) {
          <li class="group relative overflow-hidden rounded-lg border border-gray-200 bg-gray-50">
            <button
              type="button"
              class="block w-full"
              (click)="viewing.set(evidence)"
              [attr.aria-label]="'Ver foto ' + captionOf(evidence)"
            >
              <img
                [src]="evidence.url"
                [alt]="captionOf(evidence)"
                loading="lazy"
                class="aspect-square w-full object-cover"
              />
            </button>
            <div class="p-2 text-xs">
              <p class="truncate font-semibold">{{ captionOf(evidence) }}</p>
              <p class="truncate text-gray-500">
                {{ evidence.uploadedBy?.fullName ?? '' }} ·
                {{ evidence.createdAt | date: 'dd/MM HH:mm' }}
              </p>
            </div>
            @if (remove() && canDelete()(evidence)) {
              <button
                type="button"
                class="absolute top-1 right-1 rounded-full bg-white/90 p-1.5 text-brand-red shadow print:hidden"
                (click)="confirmRemove(evidence)"
                aria-label="Borrar foto"
              >
                <app-icon name="trash" size="size-4" />
              </button>
            }
          </li>
        }
      </ul>
    } @else {
      <p class="text-sm text-gray-500">{{ emptyText() }}</p>
    }

    @if (viewing(); as evidence) {
      <app-modal [title]="captionOf(evidence)" size="lg" (closed)="viewing.set(null)">
        <img
          [src]="evidence.url"
          [alt]="captionOf(evidence)"
          class="max-h-[70vh] w-full rounded-lg object-contain"
        />
        <p class="mt-2 text-sm text-gray-500">
          {{ evidence.uploadedBy?.fullName ?? '' }} ·
          {{ evidence.createdAt | date: 'dd/MM/yyyy HH:mm' }}
        </p>
      </app-modal>
    }
  `,
})
export class EvidenceGalleryComponent {
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);

  readonly evidences = input.required<Evidence[]>();
  /** Nombre del servicio de cada foto (por itemId); las fotos sin servicio son de recepción. */
  readonly itemNames = input<Record<number, string>>({});
  readonly upload = input<
    ((file: File, description: string | null) => Observable<Evidence>) | null
  >(null);
  readonly remove = input<((evidence: Evidence) => Observable<void>) | null>(null);
  readonly canDelete = input<(evidence: Evidence) => boolean>(() => true);
  readonly emptyText = input('Sin fotos todavía.');
  readonly uploaded = output<Evidence>();
  readonly removed = output<Evidence>();

  protected readonly pending = signal<PendingPhoto | null>(null);
  protected readonly uploading = signal(false);
  protected readonly viewing = signal<Evidence | null>(null);
  protected note = '';

  constructor() {
    inject(DestroyRef).onDestroy(() => this.clearPending());
  }

  protected captionOf(evidence: Evidence): string {
    if (evidence.description) {
      return evidence.description;
    }
    return evidence.itemId === null
      ? 'Recepción'
      : (this.itemNames()[evidence.itemId] ?? 'Servicio');
  }

  protected onFile(event: Event): void {
    const inputElement = event.target as HTMLInputElement;
    const file = inputElement.files?.[0];
    inputElement.value = '';
    if (!file) {
      return;
    }
    const error = imageFileError(file);
    if (error) {
      this.toast.error(error);
      return;
    }
    this.clearPending();
    this.note = '';
    this.pending.set({ file, previewUrl: URL.createObjectURL(file) });
  }

  protected clearPending(): void {
    const photo = this.pending();
    if (photo) {
      URL.revokeObjectURL(photo.previewUrl);
      this.pending.set(null);
    }
  }

  protected send(photo: PendingPhoto): void {
    const upload = this.upload();
    if (!upload) {
      return;
    }
    this.uploading.set(true);
    upload(photo.file, this.note.trim() || null).subscribe({
      next: (evidence) => {
        this.uploading.set(false);
        this.clearPending();
        this.uploaded.emit(evidence);
        this.toast.success('Foto subida.');
      },
      error: (error: unknown) => {
        this.uploading.set(false);
        this.toast.error(error);
      },
    });
  }

  protected async confirmRemove(evidence: Evidence): Promise<void> {
    const remove = this.remove();
    if (!remove) {
      return;
    }
    const accepted = await this.confirm.ask({
      title: 'Borrar foto',
      message: 'La foto se eliminará de la orden.',
      confirmText: 'Borrar',
      tone: 'danger',
    });
    if (accepted) {
      remove(evidence).subscribe({
        next: () => {
          this.removed.emit(evidence);
          this.toast.success('Foto borrada.');
        },
        error: (error: unknown) => this.toast.error(error),
      });
    }
  }
}

import { Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { ToastService } from '../../../../core/notifications/toast.service';
import { URLS } from '../../../../core/routing/app-paths';
import {
  SERVICE_CATEGORIES,
  SERVICE_CATEGORY_LABELS,
  SERVICE_CATEGORY_TONES,
  ServiceTemplate,
} from '../../data/catalog.models';
import { ServiceTemplateApi } from '../../data/service-template.api';

/** Servicios comunes listos para agregar al catálogo con un precio propio. */
@Component({
  selector: 'app-templates-page',
  standalone: false,
  templateUrl: './templates.page.html',
})
export class TemplatesPage {
  private readonly api = inject(ServiceTemplateApi);
  private readonly toast = inject(ToastService);

  protected readonly urls = URLS;
  protected readonly categoryLabels = SERVICE_CATEGORY_LABELS;
  protected readonly categoryTones = SERVICE_CATEGORY_TONES;

  protected readonly templates = rxResource({ stream: () => this.api.list() });
  /** Plantillas agrupadas por categoría, en el orden de las categorías. */
  protected readonly groups = computed(() => {
    const templates = this.templates.hasValue() ? this.templates.value() : [];
    return SERVICE_CATEGORIES.map((category) => ({
      category,
      templates: templates.filter((template) => template.category === category),
    })).filter((group) => group.templates.length > 0);
  });

  protected readonly selected = signal<ServiceTemplate | null>(null);
  protected readonly importing = signal(false);
  protected readonly importForm = new FormGroup({
    price: new FormControl<number | null>(null, [
      Validators.required,
      Validators.min(0),
      Validators.pattern(/^\d{1,8}(\.\d{1,2})?$/),
    ]),
  });

  protected open(template: ServiceTemplate): void {
    this.importForm.reset();
    this.selected.set(template);
  }

  protected confirmImport(template: ServiceTemplate): void {
    const price = this.importForm.controls.price;
    if (price.invalid) {
      price.markAsTouched();
      return;
    }
    this.importing.set(true);
    this.api.import(template.id, Number(price.value)).subscribe({
      next: (service) => {
        this.importing.set(false);
        this.selected.set(null);
        this.templates.update((items) =>
          items?.map((item) => (item.id === template.id ? { ...item, imported: true } : item)),
        );
        this.toast.success(`"${service.name}" se agregó a tus servicios.`);
      },
      error: (error: unknown) => {
        this.importing.set(false);
        this.toast.error(error);
      },
    });
  }
}

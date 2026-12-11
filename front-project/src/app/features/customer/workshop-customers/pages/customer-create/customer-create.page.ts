import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { ToastService } from '../../../../../core/notifications/toast.service';
import { URLS } from '../../../../../core/routing/app-paths';
import { CustomerCreated } from '../../../data/customer.models';

@Component({
  selector: 'app-customer-create-page',
  standalone: false,
  template: `
    <app-page-header
      title="Nuevo cliente"
      [backLink]="urls.workshop.customers"
      backLabel="Clientes"
    />
    <section class="card max-w-2xl p-5">
      <app-customer-form (created)="onCreated($event)" (cancelled)="back()" />
    </section>
  `,
})
export class CustomerCreatePage {
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  protected readonly urls = URLS;

  protected onCreated({ customer, existing }: CustomerCreated): void {
    this.toast.success(
      existing
        ? `${customer.fullName} ya estaba registrado en iMechanic: quedó vinculado a tu taller.`
        : `${customer.fullName} quedó registrado.`,
    );
    void this.router.navigateByUrl(URLS.workshop.customer(customer.id));
  }

  protected back(): void {
    void this.router.navigateByUrl(URLS.workshop.customers);
  }
}

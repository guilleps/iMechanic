import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { URLS } from '../../../../../core/routing/app-paths';
import { lastValue } from '../../../../../core/utils/last-value';
import { Customer, customerAccountLabel, customerAccountTone } from '../../../data/customer.models';
import { WorkshopCustomerApi } from '../../../data/workshop-customer.api';
import { searchRequest } from '../../../../../core/utils/search';

@Component({
  selector: 'app-customer-list-page',
  standalone: false,
  templateUrl: './customer-list.page.html',
})
export class CustomerListPage {
  private readonly api = inject(WorkshopCustomerApi);
  private readonly router = inject(Router);

  protected readonly urls = URLS;
  protected readonly accountLabel = customerAccountLabel;
  protected readonly accountTone = customerAccountTone;

  protected readonly q = signal('');
  protected readonly page = signal(0);
  protected readonly customers = rxResource({
    params: () => ({ q: this.q().trim(), page: this.page() }),
    stream: ({ params }) => searchRequest(this.api.search(params.q || null, params.page), params.q),
  });
  protected readonly result = lastValue(this.customers);

  protected search(value: string): void {
    this.q.set(value);
    this.page.set(0);
  }

  protected open(customer: Customer): void {
    void this.router.navigateByUrl(URLS.workshop.customer(customer.id));
  }
}

import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { URLS } from '../../../core/routing/app-paths';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PlateComponent } from '../../../shared/ui/plate.component';
import { ProgressBarComponent } from '../../../shared/ui/progress-bar.component';
import { OrderSummary } from '../data/order.models';
import { OrderStatusBadgeComponent } from './order-status-badge.component';

/** Tabla de órdenes reutilizada en el historial, el panel y las fichas de cliente y vehículo. */
@Component({
  selector: 'app-order-table',
  imports: [
    RouterLink,
    DatePipe,
    MoneyPipe,
    PlateComponent,
    ProgressBarComponent,
    OrderStatusBadgeComponent,
  ],
  template: `
    <div class="overflow-x-auto">
      <table class="table">
        <thead>
          <tr>
            <th>Orden</th>
            @if (showVehicle()) {
              <th>Vehículo</th>
            }
            @if (showCustomer()) {
              <th class="hidden md:table-cell">Cliente</th>
            }
            @if (showWorkshop()) {
              <th class="hidden md:table-cell">Taller</th>
            }
            <th>Estado</th>
            <th class="hidden lg:table-cell">Fecha</th>
            <th class="text-right">Total</th>
          </tr>
        </thead>
        <tbody>
          @for (order of orders(); track order.id) {
            <tr>
              <td>
                <a
                  [routerLink]="link()(order.id)"
                  class="font-semibold text-brand-red hover:underline"
                  >{{ order.code }}</a
                >
                <span class="block text-xs text-gray-500">{{ order.itemCount }} servicio(s)</span>
              </td>
              @if (showVehicle()) {
                <td>
                  <app-plate [plate]="order.plate" />
                  <span class="block text-xs text-gray-500">{{ order.vehicleName }}</span>
                </td>
              }
              @if (showCustomer()) {
                <td class="hidden md:table-cell">{{ order.customerName }}</td>
              }
              @if (showWorkshop()) {
                <td class="hidden md:table-cell">{{ order.workshopName }}</td>
              }
              <td class="min-w-36">
                <app-order-status-badge [status]="order.status" />
                @if (order.status === 'OPEN' || order.status === 'IN_PROGRESS') {
                  <app-progress-bar
                    class="mt-1 block"
                    [value]="order.progress"
                    [showLabel]="false"
                  />
                }
              </td>
              <td class="hidden whitespace-nowrap lg:table-cell">
                {{ order.createdAt | date: 'dd/MM/yyyy HH:mm' }}
              </td>
              <td class="text-right font-semibold whitespace-nowrap">
                {{ order.totalAmount | money }}
              </td>
            </tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class OrderTableComponent {
  readonly orders = input.required<OrderSummary[]>();
  /** Ruta del detalle: la del taller por defecto, la del cliente en su área. */
  readonly link = input<(id: number) => string>(URLS.workshop.order);
  readonly showVehicle = input(true);
  readonly showCustomer = input(true);
  readonly showWorkshop = input(false);
}

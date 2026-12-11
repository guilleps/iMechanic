import { NgModule } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { EvidenceGalleryComponent } from '../components/evidence-gallery.component';
import { OrderItemsComponent } from '../components/order-items.component';
import { OrderStatusBadgeComponent } from '../components/order-status-badge.component';
import { OrderTableComponent } from '../components/order-table.component';
import { OrderTimelineComponent } from '../components/order-timeline.component';
import { CustomerOrdersRoutingModule } from './customer-orders-routing.module';
import { CustomerOrderDetailPage } from './pages/order-detail/customer-order-detail.page';
import { CustomerOrderListPage } from './pages/order-list/customer-order-list.page';

/** Órdenes del cliente en todos sus talleres: lista y seguimiento en vivo. */
@NgModule({
  declarations: [CustomerOrderListPage, CustomerOrderDetailPage],
  imports: [
    SharedModule,
    CustomerOrdersRoutingModule,
    EvidenceGalleryComponent,
    OrderItemsComponent,
    OrderStatusBadgeComponent,
    OrderTableComponent,
    OrderTimelineComponent,
  ],
})
export class CustomerOrdersModule {}

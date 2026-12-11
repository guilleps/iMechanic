import { NgModule } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { CustomerFormComponent } from '../../customer/components/customer-form.component';
import { CustomerPickerComponent } from '../../customer/components/customer-picker.component';
import { VehicleFormComponent } from '../../vehicle/components/vehicle-form.component';
import { EvidenceGalleryComponent } from '../components/evidence-gallery.component';
import { OrderItemsComponent } from '../components/order-items.component';
import { OrderStatusBadgeComponent } from '../components/order-status-badge.component';
import { OrderTableComponent } from '../components/order-table.component';
import { OrderTimelineComponent } from '../components/order-timeline.component';
import { MechanicSelectComponent } from './components/mechanic-select.component';
import { OrderBoardPage } from './pages/order-board/order-board.page';
import { OrderCreatePage } from './pages/order-create/order-create.page';
import { OrderDetailPage } from './pages/order-detail/order-detail.page';
import { OrderHistoryPage } from './pages/order-history/order-history.page';
import { WorkshopOrdersRoutingModule } from './workshop-orders-routing.module';

/** Órdenes del taller (atención y administrador): tablero, recepción, seguimiento, entrega e historial. */
@NgModule({
  declarations: [
    OrderBoardPage,
    OrderHistoryPage,
    OrderCreatePage,
    OrderDetailPage,
    MechanicSelectComponent,
  ],
  imports: [
    SharedModule,
    WorkshopOrdersRoutingModule,
    CustomerFormComponent,
    CustomerPickerComponent,
    VehicleFormComponent,
    EvidenceGalleryComponent,
    OrderItemsComponent,
    OrderStatusBadgeComponent,
    OrderTableComponent,
    OrderTimelineComponent,
  ],
})
export class WorkshopOrdersModule {}

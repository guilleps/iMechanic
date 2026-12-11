import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { CatalogRoutingModule } from './catalog-routing.module';
import { ServiceFormPage } from './pages/service-form/service-form.page';
import { ServicesListPage } from './pages/services-list/services-list.page';
import { TemplatesPage } from './pages/templates/templates.page';

/** Catálogo de servicios del taller: lo ven atención y administrador; solo el administrador lo edita. */
@NgModule({
  declarations: [ServicesListPage, ServiceFormPage, TemplatesPage],
  imports: [SharedModule, CatalogRoutingModule],
})
export class CatalogModule {}

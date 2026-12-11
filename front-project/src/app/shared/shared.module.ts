import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { PasswordToggleDirective } from './forms/password-toggle.directive';
import { LabelPipe } from './pipes/label.pipe';
import { MoneyPipe } from './pipes/money.pipe';
import { TimeAgoPipe } from './pipes/time-ago.pipe';
import { AlertComponent } from './ui/alert.component';
import { BadgeComponent } from './ui/badge.component';
import { EmptyStateComponent } from './ui/empty-state.component';
import { ErrorStateComponent } from './ui/error-state.component';
import { FormFieldComponent } from './ui/form-field.component';
import { IconComponent } from './ui/icon.component';
import { ModalComponent } from './ui/modal.component';
import { PageHeaderComponent } from './ui/page-header.component';
import { PaginationComponent } from './ui/pagination.component';
import { PlateComponent } from './ui/plate.component';
import { ProgressBarComponent } from './ui/progress-bar.component';
import { SpinnerComponent } from './ui/spinner.component';

/** Piezas de interfaz standalone reutilizables en toda la app. */
const SHARED_STANDALONE = [
  AlertComponent,
  BadgeComponent,
  EmptyStateComponent,
  ErrorStateComponent,
  FormFieldComponent,
  IconComponent,
  ModalComponent,
  PageHeaderComponent,
  PaginationComponent,
  PlateComponent,
  ProgressBarComponent,
  SpinnerComponent,
  PasswordToggleDirective,
  LabelPipe,
  MoneyPipe,
  TimeAgoPipe,
];

/**
 * Módulo que importan los módulos de cada funcionalidad: reexporta lo común de Angular
 * (directivas, formularios reactivos, router) y los componentes y pipes standalone compartidos.
 */
@NgModule({
  imports: [CommonModule, ReactiveFormsModule, RouterModule, ...SHARED_STANDALONE],
  exports: [CommonModule, ReactiveFormsModule, RouterModule, ...SHARED_STANDALONE],
})
export class SharedModule {}

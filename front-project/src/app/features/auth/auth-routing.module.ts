import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { guestGuard } from '../../core/auth/auth.guards';
import { ActivateAccountPage } from './pages/activate-account/activate-account.page';
import { ConfirmAccountPage } from './pages/confirm-account/confirm-account.page';
import { ForgotPasswordPage } from './pages/forgot-password/forgot-password.page';
import { LoginPage } from './pages/login/login.page';
import { RegisterCustomerPage } from './pages/register-customer/register-customer.page';
import { RegisterWorkshopPage } from './pages/register-workshop/register-workshop.page';
import { ResendConfirmationPage } from './pages/resend-confirmation/resend-confirmation.page';
import { ResetPasswordPage } from './pages/reset-password/reset-password.page';

/** Rutas públicas de cuenta. confirm, activate y reset-password reciben el token del correo. */
const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: 'login', canActivate: [guestGuard], component: LoginPage, title: 'Iniciar sesión' },
  {
    path: 'register/workshop',
    canActivate: [guestGuard],
    component: RegisterWorkshopPage,
    title: 'Registrar taller',
  },
  {
    path: 'register/customer',
    canActivate: [guestGuard],
    component: RegisterCustomerPage,
    title: 'Crear cuenta de cliente',
  },
  { path: 'confirm', component: ConfirmAccountPage, title: 'Confirmar correo' },
  { path: 'activate', component: ActivateAccountPage, title: 'Activar cuenta' },
  {
    path: 'forgot-password',
    canActivate: [guestGuard],
    component: ForgotPasswordPage,
    title: 'Recuperar contraseña',
  },
  { path: 'reset-password', component: ResetPasswordPage, title: 'Nueva contraseña' },
  {
    path: 'resend-confirmation',
    component: ResendConfirmationPage,
    title: 'Reenviar enlace de activación',
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class AuthRoutingModule {}

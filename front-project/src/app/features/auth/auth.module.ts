import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { AuthRoutingModule } from './auth-routing.module';
import { EmailRequestFormComponent } from './components/email-request-form.component';
import { EmailSentComponent } from './components/email-sent.component';
import { ActivateAccountPage } from './pages/activate-account/activate-account.page';
import { ConfirmAccountPage } from './pages/confirm-account/confirm-account.page';
import { ForgotPasswordPage } from './pages/forgot-password/forgot-password.page';
import { LoginPage } from './pages/login/login.page';
import { RegisterCustomerPage } from './pages/register-customer/register-customer.page';
import { RegisterWorkshopPage } from './pages/register-workshop/register-workshop.page';
import { ResendConfirmationPage } from './pages/resend-confirmation/resend-confirmation.page';
import { ResetPasswordPage } from './pages/reset-password/reset-password.page';

/** Funcionalidad "auth": inicio de sesión, registros y enlaces del correo. */
@NgModule({
  declarations: [
    LoginPage,
    RegisterWorkshopPage,
    RegisterCustomerPage,
    ConfirmAccountPage,
    ActivateAccountPage,
    ForgotPasswordPage,
    ResetPasswordPage,
    ResendConfirmationPage,
    EmailSentComponent,
    EmailRequestFormComponent,
  ],
  imports: [SharedModule, AuthRoutingModule],
})
export class AuthModule {}

import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AuthSessionResponse } from '../../../core/auth/session.models';
import { MessageResponse } from '../../../core/http/api.types';
import { publicRequest } from '../../../core/http/http-context';
import {
  ActivateAccountRequest,
  ChangePasswordRequest,
  ResetPasswordRequest,
} from './auth-account.models';

const API = '/api/auth';

/**
 * Enlaces del correo y contraseña (AuthController). El inicio y cierre de sesión
 * están en AuthService (core), que guarda el estado de la sesión.
 */
@Injectable({ providedIn: 'root' })
export class AuthAccountApi {
  private readonly http = inject(HttpClient);

  confirm(token: string): Observable<AuthSessionResponse> {
    return this.http.post<AuthSessionResponse>(`${API}/confirm`, { token }, publicRequest());
  }

  activate(request: ActivateAccountRequest): Observable<AuthSessionResponse> {
    return this.http.post<AuthSessionResponse>(`${API}/activate`, request, publicRequest());
  }

  resendConfirmation(email: string): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(
      `${API}/resend-confirmation`,
      { email },
      publicRequest(),
    );
  }

  forgotPassword(email: string): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(`${API}/password/forgot`, { email }, publicRequest());
  }

  resetPassword(request: ResetPasswordRequest): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(`${API}/password/reset`, request, publicRequest());
  }

  changePassword(request: ChangePasswordRequest): Observable<MessageResponse> {
    return this.http.put<MessageResponse>(`${API}/me/password`, request);
  }
}

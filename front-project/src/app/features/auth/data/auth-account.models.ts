export interface RegisterResponse {
  message: string;
  email: string;
}

export interface ActivateAccountRequest {
  token: string;
  password: string;
}

export interface ResetPasswordRequest {
  token: string;
  password: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}

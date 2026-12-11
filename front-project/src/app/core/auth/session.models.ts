export type Role = 'WORKSHOP_ADMIN' | 'RECEPTIONIST' | 'MECHANIC' | 'CUSTOMER';

export type AccountStatus = 'PENDING' | 'ACTIVE' | 'DISABLED';

/** Perfil de la cuenta: profileId es el id del personal o del cliente. */
export interface AccountProfile {
  profileId: number;
  firstName: string;
  lastName: string;
  workshopId: number | null;
  workshopName: string | null;
}

export interface SessionUser {
  userId: number;
  email: string;
  role: Role;
  profile: AccountProfile;
}

/** Respuesta de login, refresh, confirmación y activación. */
export interface AuthSessionResponse extends SessionUser {
  accessExpiresAt: string;
  sessionExpiresAt: string;
}

export interface CurrentUserResponse extends SessionUser {
  status: AccountStatus;
}

export interface LoginRequest {
  email: string;
  password: string;
}

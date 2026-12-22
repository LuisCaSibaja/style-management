export type RolUsuario = 'ADMIN' | 'EMPLEADO';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  username: string;
  nombreCompleto: string;
  rol: RolUsuario;
}
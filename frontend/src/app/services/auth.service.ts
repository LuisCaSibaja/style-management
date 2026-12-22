import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, tap, throwError } from 'rxjs';
import { environment } from '../../environments/environments';
import { LoginRequest, LoginResponse, RolUsuario } from '../models/usuario.models';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
    private readonly http = inject(HttpClient);
    // URL del endpoint que crearemos en Spring Boot.
    private readonly apiUrl = `${environment.API_URL}/auth/login`;
    readonly usuarioActual = signal<LoginResponse | null>(this.leerUsuarioGuardado());

    private leerUsuarioGuardado(): LoginResponse | null {
        const raw = localStorage.getItem('sm_usuario');
        return raw ? (JSON.parse(raw) as LoginResponse) : null;
    }

    login(username: string, password: string): Observable<LoginResponse> {
        const body: LoginRequest = { username, password };

        return this.http.post<LoginResponse>(this.apiUrl, body).pipe(
        tap((resp) => {
            // Guarda el token HTTP Basic para que el interceptor lo envíe en cada petición
            const basicToken = btoa(`${username}:${password}`);
            localStorage.setItem('sm_auth', basicToken);
            localStorage.setItem('sm_usuario', JSON.stringify(resp));
            this.usuarioActual.set(resp);
        }),
        catchError((error: HttpErrorResponse) => {
            let mensaje = 'No fue posible iniciar sesión.';
            if (error.status === 401) {
            mensaje = 'Usuario o contraseña incorrectos.';
            } else if (error.status === 0) {
            mensaje = 'No se pudo conectar con el servidor.';
            } else if (error.status >= 500) {
            mensaje = 'Ocurrió un error en el servidor.';
            }
            return throwError(() => new Error(mensaje));
        })
        );
    }

    logout(): void {//cerrar sesión
        localStorage.removeItem('sm_auth');
        localStorage.removeItem('sm_usuario');
        this.usuarioActual.set(null);
    }

    obtenerBasicToken(): string | null {//obtiene el token del localstage del usuario
        return localStorage.getItem('sm_auth');
    }

    estaAutenticado(): boolean {//autenticacion
        return Boolean(this.obtenerBasicToken());
    }

    esAdmin(): boolean {
        return this.usuarioActual()?.rol === 'ADMIN';
    }

    tieneRol(rol: RolUsuario): boolean {
        return this.usuarioActual()?.rol === rol;
    }

  
}

import { HttpInterceptorFn } from '@angular/common/http';
import { AuthService } from '../services/auth.service';
import { inject } from '@angular/core/primitives/di';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
   // 1. Obtener el token guardado en el navegador
  const token = authService.obtenerBasicToken();
  
  // 2. Revisar si el token existe y la URL de la peticion no es la de login
  if (token && !req.url.includes('/api/auth/login')) {
    // 3. Clonar la petición e insertar el Bearer token si existe
    const authReq = req.clone({
      setHeaders: {
        Authorization: `Basic ${token}`
      }
    });
    return next(authReq);// 4. Continuar con la petición original URL de login
  }

  return next(req);// 4. Continuar con la petición original si no hay token
};

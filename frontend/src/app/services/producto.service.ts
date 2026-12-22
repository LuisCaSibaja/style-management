import { HttpClient } from '@angular/common/http';
import { inject, Injectable, Service } from '@angular/core';
import { environment } from '../../environments/environments';
import { Producto } from '../models/producto.models';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root',
})
export class ProductoService {
    private readonly http = inject(HttpClient);
    private readonly apiUrl = `${environment.API_URL}/productos`;

    obtenerProductos(): Observable<Producto[]> {
        return this.http.get<Producto[]>(this.apiUrl);
    }

    obtenerPorId(id: number): Observable<Producto> {
        return this.http.get<Producto>(`${this.apiUrl}/${id}`);
    }

    obtenerPorCategoria(categoria: string): Observable<Producto[]> {
        return this.http.get<Producto[]>(`${this.apiUrl}/categoria/${categoria}`);
    }

    obtenerPorNombre(nombre: string): Observable<Producto[]> {
        return this.http.get<Producto[]>(`${this.apiUrl}/nombre/${nombre}`);
    }

    crear(producto: Producto): Observable<Producto> {
        return this.http.post<Producto>(this.apiUrl, producto);
    }

    actualizar(id: number, producto: Producto): Observable<Producto> {
        return this.http.put<Producto>(`${this.apiUrl}/${id}`, producto);
    }

    eliminar(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`);
    }
}

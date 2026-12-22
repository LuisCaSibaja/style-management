import { inject, Injectable, Service } from '@angular/core';
import { environment } from '../../environments/environments';
import { HttpClient, HttpParams } from '@angular/common/http';
import id from '@angular/common/locales/extra/id';
import { Observable } from 'rxjs/internal/Observable';
import { EstadoPedido, PageResponse, PedidoRequest, PedidoResponse } from '../models/pedido.models';

@Injectable({
  providedIn: 'root',
})
export class PedidoService {
    private readonly http = inject(HttpClient);
    private readonly apiUrl = `${environment.API_URL}/pedidos`;

    //filtros, ordenamiento, paginación
    obtenerPedidosFiltrados(filtros: {
        estado?: EstadoPedido | ''; idCliente?: number | null; fechaEntrega?: string;
        page?: number; //Pageable
        size?: number;//Pageable
        sort?: string;//Pageable
    }): Observable<PageResponse<PedidoResponse>> {
        let params = new HttpParams()
            
        if (filtros.estado) {
            params = params.set('estado', filtros.estado);
        }

        if (filtros.idCliente) {
            params = params.set('idCliente', filtros.idCliente.toString());
        }

        if (filtros.fechaEntrega) {
            params = params.set('fechaEntrega', filtros.fechaEntrega);
        }

        params = params.set('page', (filtros.page ?? 0).toString())
                        .set('size', (filtros.size ?? 10).toString())
                        .set('sort', filtros.sort ?? 'fechaEntrega,asc');

        return this.http.get<PageResponse<PedidoResponse>>(this.apiUrl, { params });
    }

    obtenerPedidoPorId(id :number): Observable<PedidoResponse> {
        return this.http.get<PedidoResponse>(`${this.apiUrl}/${id}`);
    }

    crear(request: PedidoRequest): Observable<PedidoResponse> {
        return this.http.post<PedidoResponse>(this.apiUrl, request);
    }

    modificar(id: number, request: PedidoRequest): Observable<PedidoResponse> {
        return this.http.put<PedidoResponse>(`${this.apiUrl}/${id}`, request);
    }

    cancelar(id: number, version: number): Observable<PedidoResponse> {
        //enviar la versión actual del pedido al backend y controlar la concurrencia optimista
        const params = new HttpParams().set('version', version.toString());
        return this.http.patch<PedidoResponse>(`${this.apiUrl}/${id}/cancelar`, {}, { params });
    }
}

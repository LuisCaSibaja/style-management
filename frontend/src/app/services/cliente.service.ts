import { inject, Injectable} from '@angular/core';
import { environment } from '../../environments/environments';
import { HttpClient } from '@angular/common/http';
import { Cliente } from '../models/cliente.models';
import { Observable } from 'rxjs/internal/Observable';
import { Producto } from '../models/producto.models';


@Injectable({
  providedIn: 'root',
})
export class ClienteService {
    private readonly http = inject(HttpClient);
    private readonly apiUrl = `${environment.API_URL}/clientes`;
            
    obtenerClientes(): Observable<Cliente[]> {
        return this.http.get<Cliente[]>(this.apiUrl);
    }


    obtenerPorCedula(cedula: string): Observable<Cliente[]> {
        return this.http.get<Cliente[]>(`${this.apiUrl}/cedula/${cedula}`);
    }

    registrar(cliente: Cliente): Observable<Cliente> {
        return this.http.post<Cliente>(this.apiUrl, cliente);
    }
}

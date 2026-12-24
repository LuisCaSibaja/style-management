import { Component } from '@angular/core';
import { ChangeDetectionStrategy, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { PedidoService } from '../../../services/pedido.service';
import {EstadoPedido, PedidoResponse } from '../../../models/pedido.models';


@Component({
  imports: [FormsModule, RouterLink],
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-pedidos.component',
  styleUrl: './pedidos.component.css',
  templateUrl: './pedidos.component.html',
})
export class PedidosComponent implements OnInit {
  private readonly pedidoService = inject(PedidoService);

  readonly pedidos = signal<PedidoResponse[]>([]);
  readonly paginaActual = signal(0);
  readonly totalPaginas = signal(0);
  readonly totalElementos = signal(0);
  readonly msgError = signal<string | null>(null);

  filtroEstado: EstadoPedido | '' = '';
  filtroFecha = '';
  filtroIdCliente: number | null = null;
  orden = 'fechaEntrega,asc';

  readonly estados: EstadoPedido[] = [
    'PENDIENTE', 'EN_DISEÑO', 'EN_PRODUCCIÓN', 'LISTO_PARA_ENTREGAR', 'ENTREGADO', 'CANCELADO'
  ];

  ngOnInit(): void {
    this.cargarPedidos();
  }

  cargarPedidos(pagina = 0): void {
    this.msgError.set(null);

    this.pedidoService.obtenerPedidosFiltrados({
      estado: this.filtroEstado,
      idCliente: this.filtroIdCliente,
      fechaEntrega: this.filtroFecha,
      page: pagina,
      size: 10,
      sort: this.orden
    }).subscribe({
      next: (resp) => {
        this.pedidos.set(resp.content);
        this.paginaActual.set(resp.number);
        this.totalPaginas.set(resp.totalPages);
        this.totalElementos.set(resp.totalElements);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error al cargar pedidos:', err);
        this.msgError.set(err.error?.mensaje ?? `Error al cargar pedidos (HTTP ${err.status}).`);
      }
    });

  }

  cancelar(p: PedidoResponse): void {
    if (!confirm(`¿Cancelar el pedido #${p.idPedido}?`)) 
      return;

    this.pedidoService.cancelar(p.idPedido, p.version).subscribe({
      next: () => this.cargarPedidos(this.paginaActual()),
      error: (err: HttpErrorResponse) => {
        if (err.status === 409) {
          this.msgError.set(err.error?.mensaje ??'El pedido fue modificado por otro usuario. Recarga la lista. (diferente version)');
        } else {
          this.msgError.set('No se pudo cancelar el pedido.');
        }
      }
    });

  }

}

import { Component } from '@angular/core';
import { ChangeDetectionStrategy, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PedidoService } from '../../../services/pedido.service';
import { ClienteService } from '../../../services/cliente.service';
import { ProductoService } from '../../../services/producto.service';
import { Cliente } from '../../../models/cliente.models';
import { Producto } from '../../../models/producto.models';
import { EstadoPedido, PedidoRequest } from '../../../models/pedido.models';


@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-pedido-form.component',
  styleUrl: './pedido-form.component.css',
  templateUrl: './pedido-form.component.html',
})
export class PedidoFormComponent {

  private readonly formBuilder = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly pedidoService = inject(PedidoService);
  private readonly clienteService = inject(ClienteService);
  private readonly productoService = inject(ProductoService);

  readonly clientes = signal<Cliente[]>([]);
  readonly productos = signal<Producto[]>([]);
  readonly editandoId = signal<number | null>(null);
  readonly versionActual = signal<number | undefined>(undefined);
  readonly msgError = signal<string | null>(null);

  readonly estados: EstadoPedido[] = [
    'PENDIENTE', 'EN_DISEÑO', 'EN_PRODUCCIÓN', 'LISTO_PARA_ENTREGAR', 'ENTREGADO', 'CANCELADO'
  ];

  readonly form = this.formBuilder.group({
    idCliente: [null as number | null, Validators.required],
    fechaEntrega: ['', Validators.required],
    estado: ['PENDIENTE' as EstadoPedido],
    observaciones: [''],
    detalles: this.formBuilder.array([])
  });

  get detalles(): FormArray {
    return this.form.controls.detalles;
  }

  ngOnInit(): void {
    this.clienteService.obtenerClientes().subscribe((c) => this.clientes.set(c));
    this.productoService.obtenerProductos().subscribe((p) => this.productos.set(p));

    const idParam = this.route.snapshot.paramMap.get('id');

    if (idParam) {
      const id = Number(idParam);
      this.editandoId.set(id);
      this.pedidoService.obtenerPedidoPorId(id).subscribe({
        next: (p) => {
          this.versionActual.set(p.version);
          this.form.patchValue({
            idCliente: p.idCliente,
            fechaEntrega: p.fechaEntrega,
            estado: p.estado,
            observaciones: p.observaciones ?? ''
          });
          p.detalles.forEach((d) =>
            this.agregarDetalle(d.idProducto ?? null, d.descripcionDiseno, d.caracteristicas ?? '', d.cantidad, d.precio)
          );
        },
        error: (err: HttpErrorResponse) => this.msgError.set(err.error?.mensaje ?? 'No se pudo cargar el pedido.')
      });
    } else {
      this.agregarDetalle();
    }
  }

  agregarDetalle(
    idProducto: number | null = null,
    descripcionDiseno = '',
    caracteristicas = '',
    cantidad = 1,
    precio = 0
  ): void {
    this.detalles.push(
      this.formBuilder.group({
        idProducto: [idProducto],
        descripcionDiseno: [descripcionDiseno, Validators.required],
        caracteristicas: [caracteristicas],
        cantidad: [cantidad, [Validators.required, Validators.min(1)]],
        precio: [precio, [Validators.required, Validators.min(0)]]
      })
    );
  }

  quitarDetalle(index: number): void {
    this.detalles.removeAt(index);
  }

  guardar(): void {
    if (this.form.invalid || this.detalles.length === 0) {
      this.form.markAllAsTouched();
      this.msgError.set('Complete los campos obligatorios y agregue al menos un detalle.');
      return;
    }

    const v = this.form.getRawValue();
    const request: PedidoRequest = {
      idCliente: Number(v.idCliente),
      fechaEntrega: v.fechaEntrega ?? '',
      estado: v.estado ?? 'PENDIENTE',
      observaciones: v.observaciones ?? '',
      version: this.versionActual(),
      detalles: v.detalles.map((d: any) => ({
        idProducto: d.idProducto ? Number(d.idProducto) : null,
        descripcionDiseno: d.descripcionDiseno,
        caracteristicas: d.caracteristicas,
        cantidad: Number(d.cantidad),
        precio: Number(d.precio)
      }))
    };

    const id = this.editandoId();
    const obs = id ? this.pedidoService.modificar(id, request) : this.pedidoService.crear(request);

    obs.subscribe({
      next: () => void this.router.navigate(['/pedidos']),
      error: (err: HttpErrorResponse) => {
        if (err.status === 409) {
          this.msgError.set(
            err.error?.mensaje ??
              'Conflicto de concurrencia (HTTP 409): otro usuario modificó este pedido. Recarga la página.'
          );
        } else {
          this.msgError.set(err.error?.mensaje ?? 'Error al guardar el pedido.');
        }
      }
    });
  }


}

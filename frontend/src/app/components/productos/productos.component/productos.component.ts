import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Producto } from '../../../models/producto.models';
import { ProductoService } from '../../../services/producto.service';
import { AuthService } from '../../../services/auth.service';

@Component({
  imports: [ReactiveFormsModule],
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-productos.component',
  styleUrl: './productos.component.css',
  templateUrl: './productos.component.html',
})
export class ProductosComponent implements OnInit {
  private readonly form = inject(FormBuilder);
  private readonly productoService = inject(ProductoService);
  protected readonly authService = inject(AuthService);

  readonly productos = signal<Producto[]>([]);
  readonly editandoId = signal<number | null>(null);
  readonly error = signal<string | null>(null);
  readonly exito = signal<string | null>(null);

  readonly paginaActual = signal(1);
  readonly registrosPorPagina = signal(10);

  readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.productos().length / this.registrosPorPagina()))
  );

  readonly productosPaginados = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.registrosPorPagina();
    return this.productos().slice(inicio, inicio + this.registrosPorPagina());
  });

  readonly formProducto = this.form.nonNullable.group({
    nombre: ['', [Validators.required]],
    categoria: ['', [Validators.required]],
    caracteristicas: [''],
    observaciones: [''],
    precio: [0, [Validators.required, Validators.min(0)]],
    stock: [0, [Validators.required, Validators.min(0)]]
  });

  ngOnInit(): void {
    this.cargarProductos();
  }

  cambiarPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas()) {
      this.paginaActual.set(pagina);
    }
  }

  private cargarProductos(): void {
    this.productoService.obtenerProductos().subscribe({
      next: (productos) => {
        this.productos.set(productos);
        if (this.paginaActual() > this.totalPaginas()) {
          this.paginaActual.set(this.totalPaginas());
        }
      },
      error: (error: HttpErrorResponse) => {
        this.error.set('Error al cargar los productos: ' + error.message);
      },
    });
  }

  //actualiza y registra productos, si el id es true actualiza, si es false registra
  guardar(): void {
    if (this.formProducto.invalid) {
      this.formProducto.markAllAsTouched();
      return;
    }

    const producto: Producto = this.formProducto.getRawValue() as Producto;
    const id = this.editandoId();

    this.error.set(null);
    this.exito.set(null);

    const req = id //si id es true el producto se actualiza, si es false se crea el producto
      ? this.productoService.actualizar(id, producto)
      : this.productoService.crear(producto);

    req.subscribe({
      next: () => {
        this.exito.set(id ? 'Producto actualizado.' : 'Producto registrado.');
        this.limpiar();
        this.cargarProductos();
      },
      error: (err: HttpErrorResponse) => this.error.set(err.error?.mensaje ?? 'Error al guardar producto.')
    });
  }

  //elimina un producto, si el id es null no hace nada
  eliminar(p: Producto): void {
    if (!p.idProducto) return;
    if (!confirm(`¿Estás seguro de eliminar este producto "${p.nombre}"?`)) return;

    this.error.set(null);
    this.exito.set(null);
    this.productoService.eliminar(p.idProducto).subscribe({
      next: () => {
        this.exito.set('Producto eliminado correctamente.');
        this.cargarProductos();
      },
      error: (err: HttpErrorResponse) => {
        if (err.status === 403) {
          this.error.set('No tienes permisos para eliminar productos (solo ADMIN, eres un EMPLEADO).');
        } else {
          this.error.set(err.error?.mensaje ?? 'No se pudo eliminar el producto.');
        }
      }
    });
  }

  //edita un producto, si el id es null no hace nada
  editar(p: Producto): void {
    this.editandoId.set(p.idProducto ?? null);
    this.formProducto.patchValue({
      nombre: p.nombre,
      categoria: p.categoria,
      caracteristicas: p.caracteristicas ?? '',
      observaciones: p.observaciones ?? '',
      precio: p.precio,
      stock: p.stock
    });
  }

  limpiar(): void {
    this.editandoId.set(null);
    this.formProducto.reset({ nombre: '', categoria: '', caracteristicas: '', observaciones: '', precio: 0, stock: 0 });
  }
}

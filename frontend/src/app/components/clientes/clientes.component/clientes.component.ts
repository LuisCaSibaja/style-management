import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ClienteService } from '../../../services/cliente.service';
import { Cliente } from '../../../models/cliente.models';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  imports: [ReactiveFormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-clientes.component',
  styleUrl: './clientes.component.css',
  templateUrl: './clientes.component.html',
})
export class ClientesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly clienteService = inject(ClienteService);

  readonly clientes = signal<Cliente[]>([]);
  readonly msgError = signal<string | null>(null);
  readonly mensajeExito = signal<string | null>(null);

  readonly paginaActual = signal(1);
  readonly registrosPorPagina = signal(10);

  readonly totalPaginas = computed(() =>
    Math.max(1, Math.ceil(this.clientes().length / this.registrosPorPagina()))
  );

  readonly clientesPaginados = computed(() => {
    const inicio = (this.paginaActual() - 1) * this.registrosPorPagina();
    return this.clientes().slice(inicio, inicio + this.registrosPorPagina());
  });

  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required]],
    cedula: ['', [Validators.required, Validators.minLength(9), Validators.maxLength(9)]],
    telefono: ['', [Validators.required]],
    correo: ['', [Validators.required, Validators.email]]
  });

  ngOnInit(): void {
    this.cargarClientes();
  }

  cambiarPagina(pagina: number): void {
    if (pagina >= 1 && pagina <= this.totalPaginas()) {
      this.paginaActual.set(pagina);
    }
  }

  private cargarClientes(): void {
    this.msgError.set(null);

    this.clienteService.obtenerClientes().subscribe({
      next: (clientes) => {
        this.clientes.set(clientes);
        if (this.paginaActual() > this.totalPaginas()) {
          this.paginaActual.set(this.totalPaginas());
        }
      },
      error: () => this.msgError.set('Error al cargar clientes.')
    });
  }

  private cargarClientesPorCedula(cedula: string): void {
    this.msgError.set(null);

    this.clienteService.obtenerPorCedula(cedula).subscribe({
      next: (clientes: Cliente[]) => {
        this.clientes.set(clientes);
        this.paginaActual.set(1);
      },
      error: () => this.msgError.set('Error al cargar cliente por cedula.')
    });
  }

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.msgError.set(null);
    this.mensajeExito.set(null);

    this.clienteService.registrar(this.form.getRawValue()).subscribe({
      next: () => {
        this.mensajeExito.set('Cliente registrado.');
        this.form.reset();
        this.cargarClientes();
      },
      error: (err: HttpErrorResponse) => {
        this.msgError.set(err.error?.mensaje ?? 'Error al registrar cliente.');
      }
    });
  }
}

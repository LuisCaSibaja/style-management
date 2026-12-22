import { Component, DestroyRef, inject, OnDestroy, OnInit } from '@angular/core';
import { Subject } from 'rxjs/internal/Subject';
import { ClienteService } from '../../../services/cliente.service';

@Component({
  imports: [],
  selector: 'app-clientes.component',
  styleUrl: './clientes.component.css',
  templateUrl: './clientes.component.html',
})
export class ClientesComponent implements OnInit, OnDestroy{
  
  private readonly clienteService = inject(ClienteService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly destruir$ = new Subject<void>();
  
  ngOnInit(): void {
    throw new Error('Method not implemented.');
  }

  ngOnDestroy(): void {
    this.destruir$.next();
    this.destruir$.complete();
  }


}

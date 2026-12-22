import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component/login.component';
import { ClientesComponent } from './components/clientes/clientes.component/clientes.component';
import { PedidosComponent } from './components/pedidos/pedidos.component/pedidos.component';
import { ProductoService } from './services/producto.service';
import { authGuard } from './guards/auth.guard';
import { ProductosComponent } from './components/productos/productos.component/productos.component';
import { PedidoFormComponent } from './components/pedido-form/pedido-form.component/pedido-form.component';

export const routes: Routes = [
      { path: '', redirectTo: 'login', pathMatch: 'full' },
      { path: 'login', component: LoginComponent },
      { path: 'clientes', component: ClientesComponent, canActivate: [authGuard]  },
      { path: 'pedidos', component: PedidosComponent, canActivate: [authGuard]  },
      { path: 'pedidos/nuevo', component: PedidoFormComponent, canActivate: [authGuard] },
      { path: 'pedidos/:id/editar', component: PedidoFormComponent, canActivate: [authGuard] },
      { path: 'productos', component: ProductosComponent, canActivate: [authGuard]  },
      // canActivate: [authGuard]
      { path: '**', redirectTo: 'login' }
];

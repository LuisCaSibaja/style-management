export type EstadoPedido =
  | 'PENDIENTE'
  | 'EN_DISEÑO'
  | 'EN_PRODUCCIÓN'
  | 'LISTO_PARA_ENTREGAR'
  | 'ENTREGADO'
  | 'CANCELADO';

export interface DetallePedidoRequest {
  idProducto?: number | null;
  descripcionDiseno: string;
  caracteristicas?: string;
  cantidad: number;
  precio: number;
}

export interface PedidoRequest {
  idCliente: number;
  fechaEntrega: string; //formato YYYY-MM-DD
  observaciones?: string;
  estado?: EstadoPedido;
  version?: number;
  detalles: DetallePedidoRequest[];
}

export interface DetalleResponse {
  idDetalle: number;
  idProducto?: number | null;
  nombreProducto?: string | null;
  descripcionDiseno: string;
  caracteristicas?: string;
  cantidad: number;
  precio: number;
}

export interface PedidoResponse {
  idPedido: number;
  idCliente: number;
  nombreCliente: string;
  fechaCreacion: string;
  fechaEntrega: string;
  estado: EstadoPedido;
  observaciones?: string;
  precioTotal: number;
  version: number;
  detalles: DetalleResponse[];
}

// Estructura de paginación que devuelve Spring Data (Page<T>)
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
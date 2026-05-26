export type PedidoEstado = 'PENDIENTE' | 'EN_ALMACEN' | 'EN_REPARTO' | 'ENTREGADO';

export interface Pedido {
  id: number;
  numeroPedido: string;
  cliente: string;
  descripcion: string;
  fechaCreacion: string;
  estado: PedidoEstado;
}

export interface PedidoFormulario {
  numeroPedido: string;
  cliente: string;
  descripcion: string;
}

export interface PedidoHistorialItem {
  estado: PedidoEstado;
  fechaCambio: string;
}

import type { Pedido, PedidoEstado, PedidoFormulario, PedidoHistorialItem } from './types';

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8081/api/pedidos';

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    headers: {
      'Content-Type': 'application/json',
      ...(options?.headers ?? {}),
    },
    ...options,
  });

  if (!response.ok) {
    const errorBody = await response.json().catch(() => null);
    throw new Error(errorBody?.message ?? 'No se pudo completar la operación.');
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const rawBody = await response.text();

  if (!rawBody.trim()) {
    return undefined as T;
  }

  return JSON.parse(rawBody) as T;
}

export function listarPedidos() {
  return request<Pedido[]>(API_URL);
}

export function crearPedido(formulario: PedidoFormulario) {
  return request<Pedido>(API_URL, {
    method: 'POST',
    body: JSON.stringify(formulario),
  });
}

export function actualizarPedido(id: number, formulario: PedidoFormulario) {
  return request<Pedido>(`${API_URL}/${id}`, {
    method: 'PUT',
    body: JSON.stringify(formulario),
  });
}

export function eliminarPedido(id: number) {
  return request<void>(`${API_URL}/${id}`, {
    method: 'DELETE',
  });
}

export function cambiarEstadoPedido(id: number, estado: PedidoEstado) {
  return request<Pedido>(`${API_URL}/${id}/estado`, {
    method: 'PATCH',
    body: JSON.stringify({ estado }),
  });
}

export function obtenerHistorialPedido(id: number) {
  return request<PedidoHistorialItem[]>(`${API_URL}/${id}/historial`);
}

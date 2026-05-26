package com.gestionpedidos.dto;

public record PedidoRealtimeEvent(String accion, Long pedidoId, PedidoResponse pedido) {
}
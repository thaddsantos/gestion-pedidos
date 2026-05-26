package com.gestionpedidos.dto;

import com.gestionpedidos.domain.PedidoEstado;

import java.time.LocalDateTime;

public record PedidoResponse(
        Long id,
        String numeroPedido,
        String cliente,
        String descripcion,
        LocalDateTime fechaCreacion,
        PedidoEstado estado
) {
}

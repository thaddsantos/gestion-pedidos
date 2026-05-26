package com.gestionpedidos.dto;

import com.gestionpedidos.domain.PedidoEstado;

import java.time.LocalDateTime;

public record PedidoHistorialResponse(
        PedidoEstado estado,
        LocalDateTime fechaCambio
) {
}

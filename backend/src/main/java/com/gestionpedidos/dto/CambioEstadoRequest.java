package com.gestionpedidos.dto;

import com.gestionpedidos.domain.PedidoEstado;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoRequest(@NotNull PedidoEstado estado) {
}

package com.gestionpedidos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PedidoUpdateRequest(
        @NotBlank @Size(max = 50) String numeroPedido,
        @NotBlank @Size(max = 120) String cliente,
        @NotBlank @Size(max = 500) String descripcion
) {
}

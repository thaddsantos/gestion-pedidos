package com.gestionpedidos.domain;

import java.util.List;

public enum PedidoEstado {
    PENDIENTE,
    EN_ALMACEN,
    EN_REPARTO,
    ENTREGADO;

    public boolean puedeTransicionarA(PedidoEstado destino) {
        return switch (this) {
            case PENDIENTE -> destino == EN_ALMACEN;
            case EN_ALMACEN -> destino == EN_REPARTO;
            case EN_REPARTO -> destino == ENTREGADO;
            case ENTREGADO -> false;
        };
    }

    public List<PedidoEstado> siguientesPermitidos() {
        return switch (this) {
            case PENDIENTE -> List.of(EN_ALMACEN);
            case EN_ALMACEN -> List.of(EN_REPARTO);
            case EN_REPARTO -> List.of(ENTREGADO);
            case ENTREGADO -> List.of();
        };
    }
}

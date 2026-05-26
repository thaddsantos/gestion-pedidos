package com.gestionpedidos.service;

import com.gestionpedidos.config.PedidoWebSocketHandler;
import com.gestionpedidos.dto.PedidoRealtimeEvent;
import com.gestionpedidos.dto.PedidoResponse;
import org.springframework.stereotype.Service;

@Service
public class PedidoRealtimeNotifier {

    private final PedidoWebSocketHandler webSocketHandler;

    public PedidoRealtimeNotifier(PedidoWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    public void notificarCambio(String accion, PedidoResponse pedido) {
        webSocketHandler.broadcast(new PedidoRealtimeEvent(accion, pedido.id(), pedido));
    }

    public void notificarEliminacion(Long pedidoId) {
        webSocketHandler.broadcast(new PedidoRealtimeEvent("ELIMINADO", pedidoId, null));
    }
}
package com.gestionpedidos.service;

import com.gestionpedidos.dto.PedidoCreateRequest;
import com.gestionpedidos.dto.PedidoHistorialResponse;
import com.gestionpedidos.dto.PedidoResponse;
import com.gestionpedidos.dto.PedidoUpdateRequest;
import com.gestionpedidos.domain.PedidoEstado;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class PedidoServiceIntegrationTest {

    @Autowired
    private PedidoService pedidoService;

    @Test
    void crearYCambiarEstadoYHistorialYEliminarSoftDelete() {
        PedidoCreateRequest req = new PedidoCreateRequest("P-1000", "Cliente A", "Descripcion");
        PedidoResponse creado = pedidoService.crear(req);
        assertThat(creado.id()).isNotNull();
        assertThat(creado.estado()).isEqualTo(PedidoEstado.PENDIENTE);
        PedidoResponse actualizado = pedidoService.cambiarEstado(creado.id(), new com.gestionpedidos.dto.CambioEstadoRequest(PedidoEstado.EN_ALMACEN));
        assertThat(actualizado.estado()).isEqualTo(PedidoEstado.EN_ALMACEN);

        List<PedidoHistorialResponse> hist = pedidoService.historial(creado.id());
        assertThat(hist).isNotEmpty();

        // Soft-delete
        pedidoService.eliminar(creado.id());

        // After deletion, listar should not contain the deleted pedido
        List<PedidoResponse> lista = pedidoService.listar();
        assertThat(lista).extracting(PedidoResponse::id).doesNotContain(creado.id());
    }
}

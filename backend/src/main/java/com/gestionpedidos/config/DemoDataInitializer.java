package com.gestionpedidos.config;

import com.gestionpedidos.domain.PedidoEstado;
import com.gestionpedidos.dto.CambioEstadoRequest;
import com.gestionpedidos.dto.PedidoCreateRequest;
import com.gestionpedidos.repository.PedidoRepository;
import com.gestionpedidos.service.PedidoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataInitializer {

    @Bean
    CommandLineRunner loadDemoData(PedidoRepository pedidoRepository, PedidoService pedidoService) {
        return args -> {
            if (pedidoRepository.count() > 0) {
                return;
            }

            var pedido1 = pedidoService.crear(new PedidoCreateRequest(
                    "PED-001",
                    "Cliente Demo 1",
                    "Pedido inicial para probar listado y detalle"
            ));

            pedidoService.cambiarEstado(pedido1.id(), new CambioEstadoRequest(PedidoEstado.EN_ALMACEN));
            pedidoService.cambiarEstado(pedido1.id(), new CambioEstadoRequest(PedidoEstado.EN_REPARTO));

            pedidoService.crear(new PedidoCreateRequest(
                    "PED-002",
                    "Cliente Demo 2",
                    "Pedido en estado pendiente para probar flujo"
            ));

            pedidoService.crear(new PedidoCreateRequest(
                    "PED-003",
                    "Cliente Demo 3",
                    "Pedido adicional para validar edición y borrado"
            ));
        };
    }
}
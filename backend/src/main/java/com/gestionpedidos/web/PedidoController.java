package com.gestionpedidos.web;

import com.gestionpedidos.domain.PedidoEstado;
import com.gestionpedidos.dto.CambioEstadoRequest;
import com.gestionpedidos.dto.PedidoCreateRequest;
import com.gestionpedidos.dto.PedidoHistorialResponse;
import com.gestionpedidos.dto.PedidoResponse;
import com.gestionpedidos.dto.PedidoUpdateRequest;
import com.gestionpedidos.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return pedidoService.listar();
    }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id) {
        return pedidoService.obtener(id);
    }

    @PostMapping
    public PedidoResponse crear(@Valid @RequestBody PedidoCreateRequest request) {
        return pedidoService.crear(request);
    }

    @PutMapping("/{id}")
    public PedidoResponse actualizar(@PathVariable Long id, @Valid @RequestBody PedidoUpdateRequest request) {
        return pedidoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        pedidoService.eliminar(id);
    }

    @PatchMapping("/{id}/estado")
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request) {
        return pedidoService.cambiarEstado(id, request);
    }

    @GetMapping("/{id}/historial")
    public List<PedidoHistorialResponse> historial(@PathVariable Long id) {
        return pedidoService.historial(id);
    }

    @GetMapping("/{id}/estados-siguientes")
    public List<PedidoEstado> estadosSiguientes(@PathVariable Long id) {
        return pedidoService.estadosSiguientes(id);
    }
}

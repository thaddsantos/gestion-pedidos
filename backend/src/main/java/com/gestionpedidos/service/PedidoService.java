package com.gestionpedidos.service;

import com.gestionpedidos.domain.Pedido;
import com.gestionpedidos.domain.PedidoEstado;
import com.gestionpedidos.domain.PedidoHistorial;
import com.gestionpedidos.dto.CambioEstadoRequest;
import com.gestionpedidos.dto.PedidoCreateRequest;
import com.gestionpedidos.dto.PedidoHistorialResponse;
import com.gestionpedidos.dto.PedidoResponse;
import com.gestionpedidos.dto.PedidoUpdateRequest;
import com.gestionpedidos.exception.ConflictException;
import com.gestionpedidos.exception.InvalidStateTransitionException;
import com.gestionpedidos.exception.NotFoundException;
import com.gestionpedidos.repository.PedidoHistorialRepository;
import com.gestionpedidos.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.List;

@Service
@Transactional
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PedidoHistorialRepository historialRepository;
    private final PedidoRealtimeNotifier realtimeNotifier;

    public PedidoService(PedidoRepository pedidoRepository,
                          PedidoHistorialRepository historialRepository,
                          PedidoRealtimeNotifier realtimeNotifier) {
        this.pedidoRepository = pedidoRepository;
        this.historialRepository = historialRepository;
        this.realtimeNotifier = realtimeNotifier;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAllByEliminadoFalse().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id) {
        return toResponse(buscarPedido(id));
    }

    public PedidoResponse crear(PedidoCreateRequest request) {
        validarNumeroDisponible(request.numeroPedido(), null);

        Pedido pedido = new Pedido();
        pedido.setNumeroPedido(request.numeroPedido().trim());
        pedido.setCliente(request.cliente().trim());
        pedido.setDescripcion(request.descripcion().trim());
        pedido.setFechaCreacion(LocalDateTime.now());
        pedido.setEstado(PedidoEstado.PENDIENTE);

        // Guardar pedido
        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        // Añadir entrada inicial en el historial indicando estado PENDIENTE
        PedidoHistorial inicial = new PedidoHistorial();
        inicial.setPedido(pedidoGuardado);
        inicial.setEstado(pedidoGuardado.getEstado());
        inicial.setFechaCambio(pedidoGuardado.getFechaCreacion());
        historialRepository.save(inicial);

        PedidoResponse response = toResponse(pedidoGuardado);
        realtimeNotifier.notificarCambio("CREADO", response);
        return response;
    }

    public PedidoResponse actualizar(Long id, PedidoUpdateRequest request) {
        Pedido pedido = buscarPedido(id);
        validarNumeroDisponible(request.numeroPedido(), id);

        pedido.setNumeroPedido(request.numeroPedido().trim());
        pedido.setCliente(request.cliente().trim());
        pedido.setDescripcion(request.descripcion().trim());
        PedidoResponse response = toResponse(pedidoRepository.save(pedido));
        realtimeNotifier.notificarCambio("ACTUALIZADO", response);
        return response;
    }

    public void eliminar(Long id) {
        Long pedidoId = Objects.requireNonNull(id);
        Pedido pedido = buscarPedido(pedidoId);
        // Soft-delete: marca como eliminado para preservar historial
        pedido.setEliminado(true);
        pedidoRepository.save(pedido);
        realtimeNotifier.notificarEliminacion(pedidoId);
    }

    public PedidoResponse cambiarEstado(Long id, CambioEstadoRequest request) {
        Pedido pedido = buscarPedido(id);
        PedidoEstado estadoActual = pedido.getEstado();
        PedidoEstado estadoNuevo = request.estado();

        if (estadoActual == estadoNuevo) {
            throw new InvalidStateTransitionException("El pedido ya está en el estado solicitado.");
        }

        if (!estadoActual.puedeTransicionarA(estadoNuevo)) {
            throw new InvalidStateTransitionException(
                    "Transición no permitida desde " + estadoActual + " hacia " + estadoNuevo + ".");
        }

        pedido.setEstado(estadoNuevo);
        pedidoRepository.save(pedido);


        PedidoHistorial historial = new PedidoHistorial();
        historial.setPedido(pedido);
        historial.setEstado(estadoNuevo);
        historial.setFechaCambio(LocalDateTime.now());
        historialRepository.save(historial);

        PedidoResponse response = toResponse(pedido);
        realtimeNotifier.notificarCambio("ESTADO_ACTUALIZADO", response);
        return response;
    }

    @Transactional(readOnly = true)
    public List<PedidoHistorialResponse> historial(Long id) {
        buscarPedido(id);
        return historialRepository.findByPedidoIdOrderByFechaCambioAsc(id)
                .stream()
                .map(item -> new PedidoHistorialResponse(item.getEstado(), item.getFechaCambio()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoEstado> estadosSiguientes(Long id) {
        Pedido pedido = buscarPedido(id);
        return pedido.getEstado().siguientesPermitidos();
    }

    private Pedido buscarPedido(Long id) {
        return pedidoRepository.findByIdAndEliminadoFalse(Objects.requireNonNull(id))
                .orElseThrow(() -> new NotFoundException("Pedido no encontrado."));
    }

    private void validarNumeroDisponible(String numeroPedido, Long idActual) {
        String numeroNormalizado = numeroPedido.trim();
        boolean existe = idActual == null
                ? pedidoRepository.existsByNumeroPedidoAndEliminadoFalse(numeroNormalizado)
                : pedidoRepository.existsByNumeroPedidoAndIdNotAndEliminadoFalse(numeroNormalizado, idActual);

        if (existe) {
            throw new ConflictException("Ya existe un pedido con ese número.");
        }
    }

    private PedidoResponse toResponse(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getNumeroPedido(),
                pedido.getCliente(),
                pedido.getDescripcion(),
                pedido.getFechaCreacion(),
                pedido.getEstado()
        );
    }
}

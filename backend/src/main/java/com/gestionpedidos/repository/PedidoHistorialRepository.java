package com.gestionpedidos.repository;

import com.gestionpedidos.domain.PedidoHistorial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoHistorialRepository extends JpaRepository<PedidoHistorial, Long> {
    List<PedidoHistorial> findByPedidoIdOrderByFechaCambioAsc(Long pedidoId);
}

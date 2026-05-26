package com.gestionpedidos.repository;

import com.gestionpedidos.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    boolean existsByNumeroPedido(String numeroPedido);

    boolean existsByNumeroPedidoAndIdNot(String numeroPedido, Long id);

    java.util.List<Pedido> findAllByEliminadoFalse();

    java.util.Optional<Pedido> findByIdAndEliminadoFalse(Long id);

    boolean existsByNumeroPedidoAndEliminadoFalse(String numeroPedido);

    boolean existsByNumeroPedidoAndIdNotAndEliminadoFalse(String numeroPedido, Long id);
}

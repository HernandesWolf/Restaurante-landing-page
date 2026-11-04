package com.restaurante.repository;

import com.restaurante.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Query("""
            select coalesce(sum(p.total), 0) from Pedido p
            where p.criadoEm >= :inicio and p.criadoEm < :fim
              and p.status <> com.restaurante.model.StatusPedido.CANCELADO
            """)
    BigDecimal somarTotal(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("""
            select count(p) from Pedido p
            where p.criadoEm >= :inicio and p.criadoEm < :fim
              and p.status <> com.restaurante.model.StatusPedido.CANCELADO
            """)
    long contar(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}

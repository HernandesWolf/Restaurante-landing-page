package com.restaurante.service;

import com.restaurante.dto.Dtos.FaturamentoResponse;
import com.restaurante.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class RelatorioService {

    private final PedidoRepository pedidos;

    public RelatorioService(PedidoRepository pedidos) {
        this.pedidos = pedidos;
    }

    /** Soma dos pedidos do dia (pedidos cancelados não entram). */
    @Transactional(readOnly = true)
    public FaturamentoResponse faturamentoDoDia(LocalDate dia) {
        var inicio = dia.atStartOfDay();
        var fim = dia.plusDays(1).atStartOfDay();
        return new FaturamentoResponse(dia, pedidos.contar(inicio, fim), pedidos.somarTotal(inicio, fim));
    }
}

package com.restaurante.service;

import com.restaurante.dto.Dtos.ReservaRequest;
import com.restaurante.dto.Dtos.ReservaResponse;
import com.restaurante.model.Reserva;
import com.restaurante.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservas;

    public ReservaService(ReservaRepository reservas) {
        this.reservas = reservas;
    }

    @Transactional
    public ReservaResponse criar(ReservaRequest req) {
        Reserva reserva = new Reserva(req.nomeCliente().trim(), req.telefone().trim(),
                req.dataHora(), req.quantidadePessoas());
        return ReservaResponse.de(reservas.save(reserva));
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listarDoDia(LocalDate dia) {
        return reservas.findByDataHoraGreaterThanEqualAndDataHoraLessThanOrderByDataHoraAsc(
                dia.atStartOfDay(), dia.plusDays(1).atStartOfDay()).stream().map(ReservaResponse::de).toList();
    }
}

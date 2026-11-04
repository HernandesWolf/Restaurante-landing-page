package com.restaurante.controller;

import com.restaurante.dto.Dtos.PedidoRequest;
import com.restaurante.dto.Dtos.PedidoResponse;
import com.restaurante.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping("/pedido")
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoRequest request) {
        PedidoResponse pedido = service.criar(request);
        return ResponseEntity.created(URI.create("/pedido/" + pedido.id())).body(pedido);
    }

    @GetMapping("/pedido/{id}")
    public PedidoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
}

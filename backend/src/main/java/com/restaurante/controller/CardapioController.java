package com.restaurante.controller;

import com.restaurante.dto.Dtos.ProdutoResponse;
import com.restaurante.service.CardapioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CardapioController {

    private final CardapioService service;

    public CardapioController(CardapioService service) {
        this.service = service;
    }

    @GetMapping("/cardapio")
    public List<ProdutoResponse> cardapio() {
        return service.listarTodos();
    }

    @GetMapping("/cardapio/{categoria}")
    public List<ProdutoResponse> porCategoria(@PathVariable String categoria) {
        return service.listarPorCategoria(categoria);
    }
}

package com.restaurante.service;

import com.restaurante.config.ApiException;
import com.restaurante.dto.Dtos.ProdutoResponse;
import com.restaurante.repository.CategoriaRepository;
import com.restaurante.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CardapioService {

    private final ProdutoRepository produtos;
    private final CategoriaRepository categorias;

    public CardapioService(ProdutoRepository produtos, CategoriaRepository categorias) {
        this.produtos = produtos;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listarTodos() {
        return produtos.findByAtivoTrueOrderByCategoriaNomeAscNomeAsc().stream()
                .map(ProdutoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listarPorCategoria(String slug) {
        categorias.findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Categoria não encontrada: " + slug));
        return produtos.findByAtivoTrueAndCategoriaSlugIgnoreCaseOrderByNomeAsc(slug).stream()
                .map(ProdutoResponse::de).toList();
    }
}

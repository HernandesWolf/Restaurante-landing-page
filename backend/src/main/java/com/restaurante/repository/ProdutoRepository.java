package com.restaurante.repository;

import com.restaurante.model.Produto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByAtivoTrueOrderByCategoriaNomeAscNomeAsc();

    List<Produto> findByAtivoTrueAndCategoriaSlugIgnoreCaseOrderByNomeAsc(String slug);

    /** Trava a linha do produto até o fim da transação: dois pedidos simultâneos não "furam" o estoque. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.id = :id")
    Optional<Produto> buscarParaAtualizar(@Param("id") Long id);
}

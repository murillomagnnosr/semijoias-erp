package com.semijoiaserp.repository;

import com.semijoiaserp.entity.Venda;
import com.semijoiaserp.entity.VendaItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VendaItemRepository extends JpaRepository<VendaItem, Long> {

    @Query("SELECT i.produto.nome, SUM(i.quantidade) FROM VendaItem i " +
           "WHERE i.venda.status = :status GROUP BY i.produto.nome ORDER BY SUM(i.quantidade) DESC")
    List<Object[]> produtosMaisVendidos(@Param("status") Venda.StatusVenda status, Pageable pageable);

    @Query("SELECT i.produto.categoria.nome, SUM(i.quantidade) FROM VendaItem i " +
           "WHERE i.venda.status = :status GROUP BY i.produto.categoria.nome ORDER BY SUM(i.quantidade) DESC")
    List<Object[]> categoriasMaisVendidas(@Param("status") Venda.StatusVenda status, Pageable pageable);

    @Query("SELECT COALESCE(SUM(i.produto.custoTotal * i.quantidade), 0) FROM VendaItem i " +
           "WHERE i.venda.status = :status AND i.venda.dataVenda BETWEEN :inicio AND :fim")
    BigDecimal custoMercadoriaVendida(@Param("status") Venda.StatusVenda status,
                                      @Param("inicio") LocalDateTime inicio,
                                      @Param("fim") LocalDateTime fim);
}

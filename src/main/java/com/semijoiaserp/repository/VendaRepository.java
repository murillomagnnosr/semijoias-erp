package com.semijoiaserp.repository;

import com.semijoiaserp.entity.Venda;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VendaRepository extends JpaRepository<Venda, Long> {

    Page<Venda> findByClienteId(Long clienteId, Pageable pageable);

    @Query("SELECT v FROM Venda v WHERE v.dataVenda >= :dataInicio AND v.dataVenda <= :dataFim")
    List<Venda> findByDataVendaBetween(@Param("dataInicio") LocalDateTime dataInicio,
                                       @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT COALESCE(SUM(v.valorTotal), 0) FROM Venda v WHERE v.dataVenda >= :dataInicio AND v.dataVenda <= :dataFim " +
           "AND v.status = com.semijoiaserp.entity.Venda$StatusVenda.CONFIRMADA")
    java.math.BigDecimal totalVendasPeriodo(@Param("dataInicio") LocalDateTime dataInicio,
                                            @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT COUNT(v) FROM Venda v WHERE v.dataVenda >= :dataInicio AND v.dataVenda <= :dataFim " +
           "AND v.status = com.semijoiaserp.entity.Venda$StatusVenda.CONFIRMADA")
    long countVendasPeriodo(@Param("dataInicio") LocalDateTime dataInicio,
                           @Param("dataFim") LocalDateTime dataFim);
}

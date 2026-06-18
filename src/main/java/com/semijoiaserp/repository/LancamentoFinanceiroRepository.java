package com.semijoiaserp.repository;

import com.semijoiaserp.entity.LancamentoFinanceiro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface LancamentoFinanceiroRepository extends JpaRepository<LancamentoFinanceiro, Long> {

    List<LancamentoFinanceiro> findByDataBetweenOrderByDataDesc(LocalDate inicio, LocalDate fim);

    void deleteByVendaId(Long vendaId);

    @Query("SELECT COALESCE(SUM(l.valor), 0) FROM LancamentoFinanceiro l " +
           "WHERE l.tipo = :tipo AND l.data BETWEEN :inicio AND :fim")
    BigDecimal somaPorTipoEPeriodo(@Param("tipo") LancamentoFinanceiro.TipoLancamento tipo,
                                   @Param("inicio") LocalDate inicio,
                                   @Param("fim") LocalDate fim);

    @Query("SELECT COALESCE(SUM(CASE WHEN l.tipo = com.semijoiaserp.entity.LancamentoFinanceiro$TipoLancamento.ENTRADA " +
           "THEN l.valor ELSE l.valor * -1 END), 0) FROM LancamentoFinanceiro l WHERE l.data < :data")
    BigDecimal saldoAntesDe(@Param("data") LocalDate data);

    @Query("SELECT COALESCE(SUM(CASE WHEN l.tipo = com.semijoiaserp.entity.LancamentoFinanceiro$TipoLancamento.ENTRADA " +
           "THEN l.valor ELSE l.valor * -1 END), 0) FROM LancamentoFinanceiro l")
    BigDecimal saldoAtual();
}

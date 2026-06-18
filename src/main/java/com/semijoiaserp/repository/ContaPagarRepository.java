package com.semijoiaserp.repository;

import com.semijoiaserp.entity.ContaPagar;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ContaPagarRepository extends JpaRepository<ContaPagar, Long> {

    Page<ContaPagar> findByStatus(ContaPagar.StatusConta status, Pageable pageable);

    List<ContaPagar> findByVencimentoBeforeAndStatus(LocalDate vencimento, ContaPagar.StatusConta status);

    @Query("SELECT SUM(cp.valor) FROM ContaPagar cp WHERE cp.status = 'PENDENTE' OR cp.status = 'PARCIALMENTE_PAGA'")
    java.math.BigDecimal totalEmAberto();

    Page<ContaPagar> findByFornecedorId(Long fornecedorId, Pageable pageable);
}

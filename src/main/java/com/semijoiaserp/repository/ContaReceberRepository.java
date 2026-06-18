package com.semijoiaserp.repository;

import com.semijoiaserp.entity.ContaReceber;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContaReceberRepository extends JpaRepository<ContaReceber, Long> {

    Page<ContaReceber> findByStatus(ContaReceber.StatusConta status, Pageable pageable);

    List<ContaReceber> findByVencimentoBeforeAndStatus(LocalDate vencimento, ContaReceber.StatusConta status);

    @Query("SELECT SUM(cr.valor) FROM ContaReceber cr WHERE cr.status = 'PENDENTE' OR cr.status = 'PARCIALMENTE_RECEBIDA'")
    java.math.BigDecimal totalEmAberto();

    Page<ContaReceber> findByClienteId(Long clienteId, Pageable pageable);

    Optional<ContaReceber> findByVendaId(Long vendaId);
}

package com.semijoiaserp.repository;

import com.semijoiaserp.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByUsuarioId(Long usuarioId, Pageable pageable);

    Page<AuditLog> findByEntidade(String entidade, Pageable pageable);

    Page<AuditLog> findByOperacao(String operacao, Pageable pageable);

    List<AuditLog> findByDataOperacaoBetweenOrderByDataOperacaoDesc(
        LocalDateTime dataInicio, LocalDateTime dataFim);
}

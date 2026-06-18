package com.semijoiaserp.repository;

import com.semijoiaserp.entity.ApplicationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ApplicationLogRepository extends JpaRepository<ApplicationLog, Long> {

    Page<ApplicationLog> findByNivel(ApplicationLog.NivelLog nivel, Pageable pageable);

    Page<ApplicationLog> findByLogger(String logger, Pageable pageable);

    List<ApplicationLog> findByDataLogBetweenOrderByDataLogDesc(
        LocalDateTime dataInicio, LocalDateTime dataFim);

    Page<ApplicationLog> findByNivelOrderByDataLogDesc(ApplicationLog.NivelLog nivel, Pageable pageable);
}

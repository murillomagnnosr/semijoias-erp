package com.semijoiaserp.repository;

import com.semijoiaserp.entity.FormaPagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormaPagamentoRepository extends JpaRepository<FormaPagamento, Long> {

    List<FormaPagamento> findByAtivoTrueOrderByNome();

    Optional<FormaPagamento> findByNome(String nome);

    boolean existsByNome(String nome);
}

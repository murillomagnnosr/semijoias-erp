package com.semijoiaserp.repository;

import com.semijoiaserp.entity.Fornecedor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    Optional<Fornecedor> findByCnpj(String cnpj);

    Optional<Fornecedor> findByEmail(String email);

    Page<Fornecedor> findByNomeContainingIgnoreCaseAndAtivoTrue(String nome, Pageable pageable);

    Page<Fornecedor> findByAtivoTrue(Pageable pageable);

    boolean existsByCnpj(String cnpj);

    boolean existsByEmail(String email);
}

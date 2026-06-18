package com.semijoiaserp.repository;

import com.semijoiaserp.entity.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByNome(String nome);

    Page<Categoria> findByAtivoTrue(Pageable pageable);

    List<Categoria> findByAtivoTrue();

    boolean existsByNome(String nome);
}

package com.semijoiaserp.repository;

import com.semijoiaserp.entity.Inventario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    Page<Inventario> findByStatus(Inventario.StatusInventario status, Pageable pageable);

    List<Inventario> findByStatus(Inventario.StatusInventario status);
}

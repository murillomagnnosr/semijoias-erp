package com.semijoiaserp.repository;

import com.semijoiaserp.entity.InventarioItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventarioItemRepository extends JpaRepository<InventarioItem, Long> {

    List<InventarioItem> findByInventarioId(Long inventarioId);

    List<InventarioItem> findByInventarioIdAndDiferencaNotNull(Long inventarioId);
}

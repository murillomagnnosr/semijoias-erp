package com.semijoiaserp.repository;

import com.semijoiaserp.entity.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Optional<Produto> findByCodigo(String codigo);

    Page<Produto> findByNomeContainingIgnoreCaseAndStatus(String nome, Produto.StatusProduto status, Pageable pageable);

    Page<Produto> findByCategoriaIdAndStatus(Long categoriaId, Produto.StatusProduto status, Pageable pageable);

    Page<Produto> findByStatus(Produto.StatusProduto status, Pageable pageable);

    @Query("SELECT p FROM Produto p WHERE p.quantidadeEstoque < :minimo AND p.status = :status")
    List<Produto> findProdutosEstoqueBaixo(@Param("minimo") Long minimo, @Param("status") Produto.StatusProduto status);

    @Query("SELECT p FROM Produto p WHERE p.quantidadeEstoque = 0 AND p.status = :status")
    List<Produto> findProdutosSemEstoque(@Param("status") Produto.StatusProduto status);

    boolean existsByCodigo(String codigo);

    long countByCategoriaIdAndStatus(Long categoriaId, Produto.StatusProduto status);

    @Query(value = "SELECT COUNT(*) FROM produto WHERE quantidade_estoque = 0 AND status = 'ATIVO'", nativeQuery = true)
    long countProdutosSemEstoque();

    @Query(value = "SELECT COUNT(*) FROM produto WHERE quantidade_estoque > 0 AND status = 'ATIVO'", nativeQuery = true)
    long countProdutosComEstoque();
}

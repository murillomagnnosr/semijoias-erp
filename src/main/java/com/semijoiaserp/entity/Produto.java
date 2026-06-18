package com.semijoiaserp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "produto", indexes = {
    @Index(name = "idx_codigo", columnList = "codigo"),
    @Index(name = "idx_nome", columnList = "nome"),
    @Index(name = "idx_categoria", columnList = "categoria_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotBlank
    private String codigo;

    @Column(nullable = false)
    @NotBlank
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precoCompra;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precoVenda;

    @Column(name = "custo_frete", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoFrete = BigDecimal.ZERO;

    @Column(name = "custo_embalagem", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoEmbalagem = BigDecimal.ZERO;

    @Column(name = "custo_taxas", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoTaxas = BigDecimal.ZERO;

    @Column(name = "custo_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoTotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private Long quantidadeEstoque = 0L;

    @Column(name = "estoque_minimo", nullable = false)
    private Long estoqueMinimo = 0L;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusProduto status = StatusProduto.ATIVO;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime dataAtualizacao;

    @OneToMany(mappedBy = "produto", cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
    private List<MovimentacaoEstoque> movimentacoes;

    @OneToMany(mappedBy = "produto", cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
    private List<VendaItem> vendaItens;

    @OneToMany(mappedBy = "produto", cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
    private List<InventarioItem> inventarioItens;

    public enum StatusProduto {
        ATIVO,
        INATIVO,
        DESCONTINUADO
    }

    public BigDecimal calcularLucroUnitario() {
        return this.precoVenda.subtract(calcularCustoTotal());
    }

    public BigDecimal calcularCustoTotal() {
        BigDecimal total = precoCompra != null ? precoCompra : BigDecimal.ZERO;
        if (custoFrete != null) total = total.add(custoFrete);
        if (custoEmbalagem != null) total = total.add(custoEmbalagem);
        if (custoTaxas != null) total = total.add(custoTaxas);
        return total;
    }
}

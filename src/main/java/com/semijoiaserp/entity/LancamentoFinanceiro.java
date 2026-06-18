package com.semijoiaserp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "lancamento_financeiro", indexes = {
    @Index(name = "idx_lancamento_tipo", columnList = "tipo"),
    @Index(name = "idx_lancamento_data", columnList = "data"),
    @Index(name = "idx_lancamento_categoria", columnList = "categoria")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LancamentoFinanceiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoLancamento tipo;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CategoriaLancamento categoria;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDate data;

    @Column
    private String origem;

    @Column(name = "venda_id")
    private Long vendaId;

    @Column(name = "conta_pagar_id")
    private Long contaPagarId;

    @Column(name = "conta_receber_id")
    private Long contaReceberId;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    public enum TipoLancamento {
        ENTRADA,
        SAIDA
    }

    public enum CategoriaLancamento {
        VENDA,
        RECEBIMENTO,
        COMPRA,
        DESPESA,
        TAXA,
        IMPOSTO,
        OUTRO
    }
}

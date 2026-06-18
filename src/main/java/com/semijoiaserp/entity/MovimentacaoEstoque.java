package com.semijoiaserp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacao_estoque", indexes = {
    @Index(name = "idx_produto", columnList = "produto_id"),
    @Index(name = "idx_tipo", columnList = "tipo"),
    @Index(name = "idx_data", columnList = "data_movimentacao")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimentacaoEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoMovimentacao tipo;

    @Column(nullable = false)
    private Long quantidade;

    @Column(name = "quantidade_anterior", nullable = false)
    private Long quantidadeAnterior;

    @Column(name = "quantidade_nova", nullable = false)
    private Long quantidadeNova;

    @Column(columnDefinition = "TEXT")
    private String motivo;

    @Column(name = "data_movimentacao", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime dataMovimentacao;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "venda_id")
    private Long vendaId;

    public enum TipoMovimentacao {
        ENTRADA,
        SAIDA,
        AJUSTE
    }
}

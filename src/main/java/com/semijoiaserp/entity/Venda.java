package com.semijoiaserp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "venda", indexes = {
    @Index(name = "idx_cliente", columnList = "cliente_id"),
    @Index(name = "idx_data_venda", columnList = "data_venda")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(name = "data_venda", nullable = false)
    private LocalDateTime dataVenda;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    @Column(name = "forma_pagamento", nullable = false)
    private String formaPagamento;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusVenda status = StatusVenda.PENDENTE;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime dataAtualizacao;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<VendaItem> itens;

    @OneToOne(mappedBy = "venda", cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
    private ContaReceber contaReceber;

    public enum StatusVenda {
        PENDENTE,
        CONFIRMADA,
        CANCELADA,
        DEVOLVIDA
    }

    public BigDecimal calcularTotal() {
        return itens != null ? itens.stream()
            .map(VendaItem::calcularSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            : BigDecimal.ZERO;
    }
}

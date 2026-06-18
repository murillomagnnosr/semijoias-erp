package com.semijoiaserp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventario_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventarioItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "inventario_id", nullable = false)
    private Inventario inventario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(name = "quantidade_sistema", nullable = false)
    private Long quantidadeSistema;

    @Column(name = "quantidade_fisica", nullable = false)
    private Long quantidadeFisica;

    @Column
    private Long diferenca;

    @Column(columnDefinition = "TEXT")
    private String justificativa;

    public Long calcularDiferenca() {
        return quantidadeFisica - quantidadeSistema;
    }
}

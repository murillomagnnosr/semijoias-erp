package com.semijoiaserp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_configuration", uniqueConstraints = {
    @UniqueConstraint(columnNames = "chave")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String chave;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String valor;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false)
    private Boolean editavel = true;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime dataAtualizacao;

    // Chaves padrão
    public static class Chaves {
        public static final String ESTOQUE_MINIMO = "estoque.minimo";
        public static final String HABILITAR_ALERTA_ESTOQUE = "alerta.estoque.habilitado";
        public static final String CATEGORIAS_HABILITADAS = "categorias.habilitadas";
        public static final String FORMAS_PAGAMENTO = "formas.pagamento";
        public static final String INDICADORES_DASHBOARD = "indicadores.dashboard";
        public static final String IMPOSTO_PADRAO = "imposto.padrao";
        public static final String TAXA_OPERACIONAL = "taxa.operacional";
    }
}

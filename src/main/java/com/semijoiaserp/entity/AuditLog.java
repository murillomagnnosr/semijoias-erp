package com.semijoiaserp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log", indexes = {
    @Index(name = "idx_usuario", columnList = "usuario_id"),
    @Index(name = "idx_entidade", columnList = "entidade"),
    @Index(name = "idx_operacao", columnList = "operacao"),
    @Index(name = "idx_data", columnList = "data_operacao")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false)
    private String usuario;

    @CreationTimestamp
    @Column(name = "data_operacao", nullable = false, updatable = false)
    private LocalDateTime dataOperacao;

    @Column(nullable = false)
    private String operacao;

    @Column(nullable = false)
    private String entidade;

    @Column(name = "entidade_id")
    private Long entidadeId;

    @Column(columnDefinition = "TEXT")
    private String valorAnterior;

    @Column(columnDefinition = "TEXT")
    private String valorNovo;

    @Column(columnDefinition = "TEXT")
    private String detalhes;
}

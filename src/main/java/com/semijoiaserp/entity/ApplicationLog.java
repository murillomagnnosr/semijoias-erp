package com.semijoiaserp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "application_log", indexes = {
    @Index(name = "idx_nivel", columnList = "nivel"),
    @Index(name = "idx_logger", columnList = "logger"),
    @Index(name = "idx_data", columnList = "data_log")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "data_log", nullable = false, updatable = false)
    private LocalDateTime dataLog;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private NivelLog nivel;

    @Column(nullable = false)
    private String logger;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String mensagem;

    @Column(columnDefinition = "TEXT")
    private String stackTrace;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column
    private String endpoint;

    @Column
    private Integer statusCode;

    public enum NivelLog {
        DEBUG,
        INFO,
        WARN,
        ERROR,
        FATAL
    }
}

package com.semijoiaserp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimentacaoResponseDTO {

    private Long id;
    private Long produtoId;
    private String produtoCodigo;
    private String produtoNome;
    private String tipo;
    private Long quantidade;
    private Long quantidadeAnterior;
    private Long quantidadeNova;
    private String motivo;
    private Long vendaId;
    private LocalDateTime dataMovimentacao;
}

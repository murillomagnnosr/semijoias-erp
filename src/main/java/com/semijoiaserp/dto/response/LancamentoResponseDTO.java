package com.semijoiaserp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LancamentoResponseDTO {

    private Long id;
    private String tipo;
    private String categoria;
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;
    private String origem;
    private Long vendaId;
}

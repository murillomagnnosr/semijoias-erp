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
public class ContaReceberResponseDTO {

    private Long id;
    private String descricao;
    private Long clienteId;
    private String clienteNome;
    private BigDecimal valor;
    private LocalDate vencimento;
    private LocalDate dataRecebimento;
    private String status;
    private String observacoes;
}

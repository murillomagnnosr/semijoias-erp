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
public class ContaPagarResponseDTO {

    private Long id;
    private String descricao;
    private Long fornecedorId;
    private String fornecedorNome;
    private BigDecimal valor;
    private LocalDate vencimento;
    private LocalDate dataPagamento;
    private String status;
    private String observacoes;
}

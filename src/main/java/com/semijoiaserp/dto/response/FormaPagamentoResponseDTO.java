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
public class FormaPagamentoResponseDTO {

    private Long id;
    private String nome;
    private Boolean ativo;
    private LocalDateTime dataCriacao;
}

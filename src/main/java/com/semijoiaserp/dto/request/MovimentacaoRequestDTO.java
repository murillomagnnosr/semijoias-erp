package com.semijoiaserp.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimentacaoRequestDTO {

    @NotNull(message = "Produto é obrigatório")
    private Long produtoId;

    @NotNull(message = "Tipo é obrigatório (ENTRADA, SAIDA ou AJUSTE)")
    private String tipo;

    @NotNull(message = "Quantidade é obrigatória")
    private Long quantidade;

    private String motivo;
}

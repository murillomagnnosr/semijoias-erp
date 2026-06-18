package com.semijoiaserp.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendaRequestDTO {

    // Opcional: venda sem cliente identificado (venda avulsa)
    private Long clienteId;

    @NotNull(message = "Forma de pagamento é obrigatória")
    private String formaPagamento;

    @NotNull(message = "Itens são obrigatórios")
    @Valid
    private List<VendaItemRequestDTO> itens;

    private String observacoes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VendaItemRequestDTO {
        @NotNull(message = "Produto é obrigatório")
        private Long produtoId;

        @NotNull(message = "Quantidade é obrigatória")
        private Long quantidade;

        @NotNull(message = "Valor unitário é obrigatório")
        private BigDecimal valorUnitario;

        private BigDecimal desconto = BigDecimal.ZERO;
    }
}

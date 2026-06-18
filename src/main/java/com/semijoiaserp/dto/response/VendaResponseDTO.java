package com.semijoiaserp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendaResponseDTO {

    private Long id;
    private ClienteResponseDTO cliente;
    private LocalDateTime dataVenda;
    private BigDecimal valorTotal;
    private String formaPagamento;
    private String status;
    private String observacoes;
    private List<VendaItemResponseDTO> itens;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VendaItemResponseDTO {
        private Long id;
        private ProdutoResponseDTO produto;
        private Long quantidade;
        private BigDecimal valorUnitario;
        private BigDecimal desconto;
        private BigDecimal subtotal;
    }
}

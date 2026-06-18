package com.semijoiaserp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventarioResponseDTO {

    private Long id;
    private String descricao;
    private String status;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataConclusao;
    private List<InventarioItemResponseDTO> itens;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventarioItemResponseDTO {
        private Long id;
        private Long produtoId;
        private String produtoCodigo;
        private String produtoNome;
        private Long quantidadeSistema;
        private Long quantidadeFisica;
        private Long diferenca;
        private String justificativa;
    }
}

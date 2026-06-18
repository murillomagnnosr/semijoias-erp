package com.semijoiaserp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoResponseDTO {

    private Long id;
    private String codigo;
    private String nome;
    private String descricao;
    private CategoriaResponseDTO categoria;
    private BigDecimal precoCompra;
    private BigDecimal precoVenda;
    private BigDecimal custoFrete;
    private BigDecimal custoEmbalagem;
    private BigDecimal custoTaxas;
    private BigDecimal custoTotal;
    private Long quantidadeEstoque;
    private Long estoqueMinimo;
    private BigDecimal lucroUnitario;
    private FornecedorResponseDTO fornecedor;
    private String status;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
}

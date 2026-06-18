package com.semijoiaserp.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoRequestDTO {

    @NotBlank(message = "Código é obrigatório")
    @Size(min = 1, max = 50)
    private String codigo;

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 3, max = 200)
    private String nome;

    @Size(max = 500)
    private String descricao;

    @NotNull(message = "Categoria é obrigatória")
    private Long categoriaId;

    @NotNull(message = "Preço de compra é obrigatório")
    @DecimalMin("0.01")
    private BigDecimal precoCompra;

    @NotNull(message = "Preço de venda é obrigatório")
    @DecimalMin("0.01")
    private BigDecimal precoVenda;

    private BigDecimal custoFrete = BigDecimal.ZERO;

    private BigDecimal custoEmbalagem = BigDecimal.ZERO;

    private BigDecimal custoTaxas = BigDecimal.ZERO;

    private Long quantidadeEstoque = 0L;

    private Long estoqueMinimo = 0L;

    private Long fornecedorId;

    private String status = "ATIVO";
}

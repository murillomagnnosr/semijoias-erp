package com.semijoiaserp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoImportacaoDTO {

    private String entidade;
    private int totalLinhas;
    private int importados;
    private int comErro;
    @Builder.Default
    private List<String> erros = new ArrayList<>();
}

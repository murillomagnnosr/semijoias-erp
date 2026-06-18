package com.semijoiaserp.controller.api;

import com.semijoiaserp.exportacao.ExportacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exportacao")
@Tag(name = "Exportação", description = "Exportação de dados para Excel (RF21, RF24)")
public class ExportacaoController {

    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @Autowired
    private ExportacaoService exportacaoService;

    @GetMapping("/{entidade}")
    @Operation(summary = "Exportar entidade para Excel (produtos, clientes, vendas, etc.)")
    public ResponseEntity<byte[]> exportar(@PathVariable String entidade) {
        byte[] dados = exportacaoService.exportar(entidade);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + entidade + ".xlsx")
            .contentType(MediaType.parseMediaType(XLSX))
            .body(dados);
    }
}

package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.response.ResultadoImportacaoDTO;
import com.semijoiaserp.importacao.ImportacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/importacao")
@Tag(name = "Importação", description = "Importação de planilhas XLSX/XLS/CSV (RF22, RF23)")
public class ImportacaoController {

    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @Autowired
    private ImportacaoService importacaoService;

    @PostMapping("/{entidade}")
    @Operation(summary = "Importar planilha (produtos, clientes, categorias, estoque)")
    public ResponseEntity<ResultadoImportacaoDTO> importar(@PathVariable String entidade,
                                                          @RequestParam("arquivo") MultipartFile arquivo) {
        return ResponseEntity.ok(importacaoService.importar(arquivo, entidade));
    }

    @GetMapping("/template/{entidade}")
    @Operation(summary = "Baixar modelo de importação")
    public ResponseEntity<byte[]> template(@PathVariable String entidade) {
        byte[] dados = importacaoService.gerarTemplate(entidade);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=template_" + entidade + ".xlsx")
            .contentType(MediaType.parseMediaType(XLSX))
            .body(dados);
    }
}

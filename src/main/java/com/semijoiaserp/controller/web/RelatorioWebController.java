package com.semijoiaserp.controller.web;

import com.semijoiaserp.dto.response.ResultadoImportacaoDTO;
import com.semijoiaserp.exportacao.ExportacaoService;
import com.semijoiaserp.importacao.ImportacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/relatorios")
public class RelatorioWebController {

    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @Autowired
    private ExportacaoService exportacaoService;

    @Autowired
    private ImportacaoService importacaoService;

    @GetMapping
    public String index() {
        return "relatorios/index";
    }

    @GetMapping("/exportar/{entidade}")
    @ResponseBody
    public ResponseEntity<byte[]> exportar(@PathVariable String entidade) {
        byte[] dados = exportacaoService.exportar(entidade);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + entidade + ".xlsx")
            .contentType(MediaType.parseMediaType(XLSX))
            .body(dados);
    }

    @GetMapping("/template/{entidade}")
    @ResponseBody
    public ResponseEntity<byte[]> template(@PathVariable String entidade) {
        byte[] dados = importacaoService.gerarTemplate(entidade);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=template_" + entidade + ".xlsx")
            .contentType(MediaType.parseMediaType(XLSX))
            .body(dados);
    }

    @PostMapping("/importar")
    public String importar(@RequestParam String entidade, @RequestParam("arquivo") MultipartFile arquivo, Model model) {
        if (arquivo.isEmpty()) {
            model.addAttribute("erro", "Selecione um arquivo para importar.");
        } else {
            ResultadoImportacaoDTO resultado = importacaoService.importar(arquivo, entidade);
            model.addAttribute("resultado", resultado);
        }
        return "relatorios/index";
    }
}

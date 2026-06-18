package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.request.MovimentacaoRequestDTO;
import com.semijoiaserp.dto.response.MovimentacaoResponseDTO;
import com.semijoiaserp.service.EstoqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estoque")
@Tag(name = "Estoque", description = "Movimentações e saldo de estoque")
public class EstoqueController {

    @Autowired
    private EstoqueService estoqueService;

    @PostMapping("/movimentacoes")
    @Operation(summary = "Registrar movimentação (ENTRADA, SAIDA ou AJUSTE)")
    public ResponseEntity<MovimentacaoResponseDTO> movimentar(@Valid @RequestBody MovimentacaoRequestDTO dto) {
        return ResponseEntity.ok(estoqueService.movimentar(dto));
    }

    @GetMapping("/saldo/{produtoId}")
    @Operation(summary = "Consultar saldo de um produto")
    public ResponseEntity<Map<String, Object>> saldo(@PathVariable Long produtoId) {
        return ResponseEntity.ok(Map.of("produtoId", produtoId, "saldo", estoqueService.consultarSaldo(produtoId)));
    }

    @GetMapping("/movimentacoes/{produtoId}")
    @Operation(summary = "Histórico de movimentações de um produto")
    public ResponseEntity<List<MovimentacaoResponseDTO>> historico(@PathVariable Long produtoId) {
        return ResponseEntity.ok(estoqueService.historico(produtoId));
    }

    @GetMapping("/movimentacoes")
    @Operation(summary = "Histórico geral de movimentações")
    public ResponseEntity<List<MovimentacaoResponseDTO>> historicoGeral() {
        return ResponseEntity.ok(estoqueService.historicoGeral());
    }
}

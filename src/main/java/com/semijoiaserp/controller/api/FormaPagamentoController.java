package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.request.FormaPagamentoRequestDTO;
import com.semijoiaserp.dto.response.FormaPagamentoResponseDTO;
import com.semijoiaserp.service.FormaPagamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formas-pagamento")
@Tag(name = "Formas de Pagamento", description = "Formas de pagamento configuráveis")
public class FormaPagamentoController {

    @Autowired
    private FormaPagamentoService service;

    @GetMapping
    @Operation(summary = "Listar todas as formas de pagamento")
    public ResponseEntity<List<FormaPagamentoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/ativas")
    @Operation(summary = "Listar formas de pagamento ativas")
    public ResponseEntity<List<FormaPagamentoResponseDTO>> listarAtivas() {
        return ResponseEntity.ok(service.listarAtivas());
    }

    @PostMapping
    @Operation(summary = "Criar forma de pagamento")
    public ResponseEntity<FormaPagamentoResponseDTO> criar(@Valid @RequestBody FormaPagamentoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar forma de pagamento")
    public ResponseEntity<FormaPagamentoResponseDTO> atualizar(@PathVariable Long id,
                                                              @Valid @RequestBody FormaPagamentoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar forma de pagamento")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}

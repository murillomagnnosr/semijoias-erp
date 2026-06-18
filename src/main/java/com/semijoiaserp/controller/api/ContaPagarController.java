package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.request.ContaPagarRequestDTO;
import com.semijoiaserp.dto.response.ContaPagarResponseDTO;
import com.semijoiaserp.service.ContaPagarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contas-pagar")
@Tag(name = "Contas a Pagar", description = "Gestão de contas a pagar")
public class ContaPagarController {

    @Autowired
    private ContaPagarService service;

    @GetMapping
    @Operation(summary = "Listar contas a pagar")
    public ResponseEntity<List<ContaPagarResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter conta a pagar")
    public ResponseEntity<ContaPagarResponseDTO> obter(@PathVariable Long id) {
        return ResponseEntity.ok(service.obterPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar conta a pagar")
    public ResponseEntity<ContaPagarResponseDTO> criar(@Valid @RequestBody ContaPagarRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar conta a pagar")
    public ResponseEntity<ContaPagarResponseDTO> atualizar(@PathVariable Long id,
                                                          @Valid @RequestBody ContaPagarRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @PostMapping("/{id}/baixar")
    @Operation(summary = "Baixar pagamento")
    public ResponseEntity<ContaPagarResponseDTO> baixar(@PathVariable Long id) {
        return ResponseEntity.ok(service.baixar(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar conta a pagar")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}

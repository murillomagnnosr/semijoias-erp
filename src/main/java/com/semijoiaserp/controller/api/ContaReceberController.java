package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.request.ContaReceberRequestDTO;
import com.semijoiaserp.dto.response.ContaReceberResponseDTO;
import com.semijoiaserp.service.ContaReceberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contas-receber")
@Tag(name = "Contas a Receber", description = "Gestão de contas a receber")
public class ContaReceberController {

    @Autowired
    private ContaReceberService service;

    @GetMapping
    @Operation(summary = "Listar contas a receber")
    public ResponseEntity<List<ContaReceberResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter conta a receber")
    public ResponseEntity<ContaReceberResponseDTO> obter(@PathVariable Long id) {
        return ResponseEntity.ok(service.obterPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar conta a receber")
    public ResponseEntity<ContaReceberResponseDTO> criar(@Valid @RequestBody ContaReceberRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar conta a receber")
    public ResponseEntity<ContaReceberResponseDTO> atualizar(@PathVariable Long id,
                                                            @Valid @RequestBody ContaReceberRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @PostMapping("/{id}/baixar")
    @Operation(summary = "Baixar recebimento")
    public ResponseEntity<ContaReceberResponseDTO> baixar(@PathVariable Long id) {
        return ResponseEntity.ok(service.baixar(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar conta a receber")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}

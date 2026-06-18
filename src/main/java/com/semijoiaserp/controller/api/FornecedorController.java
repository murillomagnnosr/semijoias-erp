package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.request.FornecedorRequestDTO;
import com.semijoiaserp.dto.response.FornecedorResponseDTO;
import com.semijoiaserp.service.FornecedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fornecedores")
@Tag(name = "Fornecedores", description = "Gestão de fornecedores")
public class FornecedorController {

    @Autowired
    private FornecedorService fornecedorService;

    @GetMapping
    @Operation(summary = "Listar fornecedores paginados")
    public ResponseEntity<Page<FornecedorResponseDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(fornecedorService.listar(pageable));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar fornecedores por nome")
    public ResponseEntity<Page<FornecedorResponseDTO>> buscar(@RequestParam String nome, Pageable pageable) {
        return ResponseEntity.ok(fornecedorService.buscarPorNome(nome, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter fornecedor por ID")
    public ResponseEntity<FornecedorResponseDTO> obter(@PathVariable Long id) {
        return ResponseEntity.ok(fornecedorService.obterPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar fornecedor")
    public ResponseEntity<FornecedorResponseDTO> criar(@Valid @RequestBody FornecedorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fornecedorService.criar(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar fornecedor")
    public ResponseEntity<FornecedorResponseDTO> atualizar(@PathVariable Long id,
                                                          @Valid @RequestBody FornecedorRequestDTO dto) {
        return ResponseEntity.ok(fornecedorService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir fornecedor")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        fornecedorService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}

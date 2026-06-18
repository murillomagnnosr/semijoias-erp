package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.request.ContagemItemDTO;
import com.semijoiaserp.dto.request.InventarioRequestDTO;
import com.semijoiaserp.dto.response.InventarioResponseDTO;
import com.semijoiaserp.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventarios")
@Tag(name = "Inventário", description = "Inventários físicos e ajustes de estoque")
public class InventarioController {

    @Autowired
    private InventarioService service;

    @GetMapping
    @Operation(summary = "Listar inventários")
    public ResponseEntity<List<InventarioResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter inventário por ID")
    public ResponseEntity<InventarioResponseDTO> obter(@PathVariable Long id) {
        return ResponseEntity.ok(service.obterPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar inventário")
    public ResponseEntity<InventarioResponseDTO> criar(@Valid @RequestBody InventarioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @PostMapping("/{id}/contagem")
    @Operation(summary = "Registrar contagem física de um produto")
    public ResponseEntity<InventarioResponseDTO> contar(@PathVariable Long id, @Valid @RequestBody ContagemItemDTO dto) {
        return ResponseEntity.ok(service.registrarContagem(id, dto));
    }

    @PostMapping("/{id}/concluir")
    @Operation(summary = "Concluir inventário (gera ajustes automáticos)")
    public ResponseEntity<InventarioResponseDTO> concluir(@PathVariable Long id) {
        return ResponseEntity.ok(service.concluir(id));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar inventário")
    public ResponseEntity<InventarioResponseDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancelar(id));
    }
}

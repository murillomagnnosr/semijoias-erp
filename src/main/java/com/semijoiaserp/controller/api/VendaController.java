package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.request.VendaRequestDTO;
import com.semijoiaserp.dto.response.VendaResponseDTO;
import com.semijoiaserp.service.VendaService;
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
@RequestMapping("/api/vendas")
@Tag(name = "Vendas", description = "Registro de vendas com baixa automática de estoque")
public class VendaController {

    @Autowired
    private VendaService vendaService;

    @GetMapping
    @Operation(summary = "Listar vendas paginadas")
    public ResponseEntity<Page<VendaResponseDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(vendaService.listar(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter venda por ID")
    public ResponseEntity<VendaResponseDTO> obter(@PathVariable Long id) {
        return ResponseEntity.ok(vendaService.obterPorId(id));
    }

    @PostMapping
    @Operation(summary = "Registrar venda (baixa estoque automaticamente)")
    public ResponseEntity<VendaResponseDTO> criar(@Valid @RequestBody VendaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaService.criar(dto));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar venda (estorna estoque)")
    public ResponseEntity<VendaResponseDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(vendaService.cancelar(id));
    }
}

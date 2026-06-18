package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.request.LancamentoRequestDTO;
import com.semijoiaserp.dto.response.FluxoCaixaDTO;
import com.semijoiaserp.dto.response.LancamentoResponseDTO;
import com.semijoiaserp.service.LancamentoFinanceiroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@RestController
@RequestMapping("/api/financeiro")
@Tag(name = "Financeiro", description = "Lançamentos e fluxo de caixa")
public class FinanceiroController {

    @Autowired
    private LancamentoFinanceiroService service;

    @GetMapping("/lancamentos")
    @Operation(summary = "Listar lançamentos do período")
    public ResponseEntity<List<LancamentoResponseDTO>> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        LocalDate i = inicio != null ? inicio : LocalDate.now().with(TemporalAdjusters.firstDayOfMonth());
        LocalDate f = fim != null ? fim : LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
        return ResponseEntity.ok(service.listar(i, f));
    }

    @PostMapping("/lancamentos")
    @Operation(summary = "Registrar lançamento manual (entrada ou saída)")
    public ResponseEntity<LancamentoResponseDTO> criar(@Valid @RequestBody LancamentoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @GetMapping("/fluxo-caixa")
    @Operation(summary = "Fluxo de caixa por período (DIA, SEMANA, MES, ANO)")
    public ResponseEntity<FluxoCaixaDTO> fluxoCaixa(
            @RequestParam(defaultValue = "MES") String periodo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(service.fluxoCaixa(periodo, data));
    }
}

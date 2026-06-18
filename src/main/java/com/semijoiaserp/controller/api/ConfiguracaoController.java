package com.semijoiaserp.controller.api;

import com.semijoiaserp.entity.SystemConfiguration;
import com.semijoiaserp.service.SystemConfigurationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/configuracoes")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@Tag(name = "Configurações", description = "Regras de negócio configuráveis (RF25)")
public class ConfiguracaoController {

    @Autowired
    private SystemConfigurationService service;

    @GetMapping
    @Operation(summary = "Listar configurações do sistema")
    public ResponseEntity<List<SystemConfiguration>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar valor de uma configuração")
    public ResponseEntity<SystemConfiguration> atualizar(@PathVariable Long id, @RequestParam String valor) {
        return ResponseEntity.ok(service.atualizar(id, valor));
    }
}

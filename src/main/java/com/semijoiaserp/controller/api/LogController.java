package com.semijoiaserp.controller.api;

import com.semijoiaserp.entity.ApplicationLog;
import com.semijoiaserp.repository.ApplicationLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logs")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@Tag(name = "Logs", description = "Logs de negócio e técnicos (RF27)")
public class LogController {

    @Autowired
    private ApplicationLogRepository repository;

    @GetMapping
    @Operation(summary = "Listar logs da aplicação")
    public ResponseEntity<Page<ApplicationLog>> listar(
            @RequestParam(required = false) ApplicationLog.NivelLog nivel, Pageable pageable) {
        if (nivel != null) {
            return ResponseEntity.ok(repository.findByNivelOrderByDataLogDesc(nivel, pageable));
        }
        return ResponseEntity.ok(repository.findAll(pageable));
    }
}

package com.semijoiaserp.service;

import com.semijoiaserp.entity.SystemConfiguration;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.repository.SystemConfigurationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
public class SystemConfigurationService {

    @Autowired
    private SystemConfigurationRepository repository;

    @Autowired
    private AuditLogService auditLogService;

    public List<SystemConfiguration> listar() {
        return repository.findAll();
    }

    public SystemConfiguration obterPorChave(String chave) {
        return repository.findByChave(chave)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Configuração não encontrada: " + chave));
    }

    public String obterValor(String chave, String padrao) {
        return repository.findByChave(chave).map(SystemConfiguration::getValor).orElse(padrao);
    }

    public SystemConfiguration atualizar(Long id, String valor) {
        SystemConfiguration config = repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Configuração não encontrada: " + id));
        if (Boolean.FALSE.equals(config.getEditavel())) {
            throw new RuntimeException("Esta configuração não é editável");
        }
        String anterior = config.getValor();
        config.setValor(valor);
        config = repository.save(config);
        auditLogService.registrar("UPDATE", "SystemConfiguration", id, anterior, valor);
        log.info("Configuração '{}' alterada: {} -> {}", config.getChave(), anterior, valor);
        return config;
    }
}

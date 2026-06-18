package com.semijoiaserp.service;

import com.semijoiaserp.entity.AuditLog;
import com.semijoiaserp.repository.AuditLogRepository;
import com.semijoiaserp.repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public void registrar(String operacao, String entidade, Long entidadeId,
                         String valorAnterior, String valorNovo) {
        try {
            String nomeUsuario = SecurityContextHolder.getContext().getAuthentication().getName();
            Long usuarioId = null;

            usuarioId = usuarioRepository.findByLogin(nomeUsuario)
                .map(u -> u.getId())
                .orElse(null);

            AuditLog auditLog = AuditLog.builder()
                .usuarioId(usuarioId)
                .usuario(nomeUsuario)
                .operacao(operacao)
                .entidade(entidade)
                .entidadeId(entidadeId)
                .valorAnterior(valorAnterior)
                .valorNovo(valorNovo)
                .build();

            auditLogRepository.save(auditLog);
            log.debug("Auditoria registrada: {} - {} - {}", operacao, entidade, entidadeId);
        } catch (Exception e) {
            log.error("Erro ao registrar auditoria", e);
        }
    }

    public void registrar(String operacao, String entidade, Long entidadeId,
                         String valorAnterior, String valorNovo, String detalhes) {
        try {
            String nomeUsuario = SecurityContextHolder.getContext().getAuthentication().getName();
            Long usuarioId = null;

            usuarioId = usuarioRepository.findByLogin(nomeUsuario)
                .map(u -> u.getId())
                .orElse(null);

            AuditLog auditLog = AuditLog.builder()
                .usuarioId(usuarioId)
                .usuario(nomeUsuario)
                .operacao(operacao)
                .entidade(entidade)
                .entidadeId(entidadeId)
                .valorAnterior(valorAnterior)
                .valorNovo(valorNovo)
                .detalhes(detalhes)
                .build();

            auditLogRepository.save(auditLog);
            log.debug("Auditoria registrada: {} - {} - {}", operacao, entidade, entidadeId);
        } catch (Exception e) {
            log.error("Erro ao registrar auditoria", e);
        }
    }
}

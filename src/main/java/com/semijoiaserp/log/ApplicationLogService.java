package com.semijoiaserp.log;

import com.semijoiaserp.entity.ApplicationLog;
import com.semijoiaserp.repository.ApplicationLogRepository;
import com.semijoiaserp.repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;

@Slf4j
@Service
@Transactional
public class ApplicationLogService {

    @Autowired
    private ApplicationLogRepository repository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    /** Log de negócio (vendas, compras, movimentações, inventários). */
    public void negocio(String contexto, String mensagem) {
        salvar(ApplicationLog.NivelLog.INFO, "NEGOCIO." + contexto, mensagem, null, null, null);
    }

    /** Log de erro/exceção técnica. */
    public void erro(String mensagem, Throwable t, String endpoint, Integer statusCode) {
        salvar(ApplicationLog.NivelLog.ERROR, "TECNICO", mensagem, stackTrace(t), endpoint, statusCode);
    }

    /** Log de requisição da API. */
    public void requisicao(String endpoint, int statusCode) {
        ApplicationLog.NivelLog nivel = statusCode >= 500 ? ApplicationLog.NivelLog.ERROR
            : (statusCode >= 400 ? ApplicationLog.NivelLog.WARN : ApplicationLog.NivelLog.INFO);
        salvar(nivel, "REQUISICAO", endpoint, null, endpoint, statusCode);
    }

    /** Log de autenticação (login / logout / falha). */
    public void autenticacao(boolean sucesso, String login, String detalhe) {
        ApplicationLog.NivelLog nivel = sucesso ? ApplicationLog.NivelLog.INFO : ApplicationLog.NivelLog.WARN;
        salvar(nivel, "AUTENTICACAO", (sucesso ? "Login OK: " : "Falha de autenticação: ") + login
            + (detalhe != null ? " (" + detalhe + ")" : ""), null, null, null);
    }

    private void salvar(ApplicationLog.NivelLog nivel, String logger, String mensagem,
                        String stackTrace, String endpoint, Integer statusCode) {
        try {
            ApplicationLog log = ApplicationLog.builder()
                .nivel(nivel)
                .logger(logger)
                .mensagem(mensagem)
                .stackTrace(stackTrace)
                .usuarioId(usuarioLogadoId())
                .endpoint(endpoint)
                .statusCode(statusCode)
                .build();
            repository.save(log);
        } catch (Exception e) {
            log.error("Falha ao persistir application log", e);
        }
    }

    private Long usuarioLogadoId() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) return null;
            return usuarioRepository.findByLogin(auth.getName()).map(u -> u.getId()).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    private String stackTrace(Throwable t) {
        if (t == null) return null;
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        String s = sw.toString();
        return s.length() > 8000 ? s.substring(0, 8000) : s;
    }
}

package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.UsuarioRequestDTO;
import com.semijoiaserp.dto.response.UsuarioResponseDTO;
import com.semijoiaserp.entity.Usuario;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.exception.UsuarioJaExisteException;
import com.semijoiaserp.mapper.UsuarioMapper;
import com.semijoiaserp.repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@Transactional
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioMapper usuarioMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditLogService auditLogService;

    public UsuarioResponseDTO criar(UsuarioRequestDTO dto) {
        log.info("Criando novo usuário: {}", dto.getLogin());

        if (usuarioRepository.existsByLogin(dto.getLogin())) {
            throw new UsuarioJaExisteException("Login já existe: " + dto.getLogin());
        }

        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new UsuarioJaExisteException("Email já existe: " + dto.getEmail());
        }

        Usuario usuario = usuarioMapper.toEntity(dto);
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.setPerfil(Usuario.Perfil.valueOf(dto.getPerfil()));

        usuario = usuarioRepository.save(usuario);

        auditLogService.registrar("INSERT", "Usuario", usuario.getId(), null,
            usuarioMapper.toResponse(usuario).toString());

        log.info("Usuário criado com sucesso: {}", usuario.getId());
        return usuarioMapper.toResponse(usuario);
    }

    public UsuarioResponseDTO obterPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));
        return usuarioMapper.toResponse(usuario);
    }

    public UsuarioResponseDTO obterPorLogin(String login) {
        Usuario usuario = usuarioRepository.findByLogin(login)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + login));
        return usuarioMapper.toResponse(usuario);
    }

    public Page<UsuarioResponseDTO> listar(Pageable pageable) {
        return usuarioRepository.findByAtivoTrue(pageable)
            .map(usuarioMapper::toResponse);
    }

    public java.util.List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll().stream().map(usuarioMapper::toResponse).toList();
    }

    public UsuarioResponseDTO atualizar(Long id, UsuarioRequestDTO dto) {
        log.info("Atualizando usuário: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));

        String usuarioAnterior = usuario.toString();

        if (!usuario.getEmail().equals(dto.getEmail()) && usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new UsuarioJaExisteException("Email já existe: " + dto.getEmail());
        }

        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setPerfil(Usuario.Perfil.valueOf(dto.getPerfil()));
        usuario.setAtivo(dto.getAtivo());

        if (dto.getSenha() != null && !dto.getSenha().isEmpty()) {
            usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        }

        usuario = usuarioRepository.save(usuario);

        auditLogService.registrar("UPDATE", "Usuario", usuario.getId(), usuarioAnterior,
            usuario.toString());

        log.info("Usuário atualizado com sucesso: {}", id);
        return usuarioMapper.toResponse(usuario);
    }

    public void deletar(Long id) {
        log.info("Deletando usuário: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));

        usuario.setAtivo(false);
        usuarioRepository.save(usuario);

        auditLogService.registrar("DELETE", "Usuario", id, usuario.toString(), null);

        log.info("Usuário deletado com sucesso: {}", id);
    }

    public UsuarioResponseDTO alterarStatus(Long id, boolean ativo) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));
        usuario.setAtivo(ativo);
        usuario = usuarioRepository.save(usuario);
        auditLogService.registrar(ativo ? "DESBLOQUEIO" : "BLOQUEIO", "Usuario", id, null,
            ativo ? "ATIVO" : "BLOQUEADO");
        log.info("Usuário {} {}", id, ativo ? "desbloqueado" : "bloqueado");
        return usuarioMapper.toResponse(usuario);
    }

    public void registrarUltimoAcesso(String login) {
        usuarioRepository.findByLogin(login).ifPresent(usuario -> {
            usuario.setUltimoAcesso(LocalDateTime.now());
            usuarioRepository.save(usuario);
        });
    }

    public Usuario obterEntidade(String login) {
        return usuarioRepository.findByLogin(login)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + login));
    }
}

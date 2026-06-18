package com.semijoiaserp.controller.api;

import com.semijoiaserp.config.security.JwtTokenProvider;
import com.semijoiaserp.dto.request.UsuarioRequestDTO;
import com.semijoiaserp.dto.response.AuthResponseDTO;
import com.semijoiaserp.dto.response.UsuarioResponseDTO;
import com.semijoiaserp.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Endpoints de autenticação")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/login")
    @Operation(summary = "Login do usuário", description = "Realiza login e retorna token JWT")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        try {
            log.info("Tentativa de login: {}", request.getLogin());

            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getLogin(), request.getSenha())
            );

            String token = tokenProvider.generateToken(authentication);
            usuarioService.registrarUltimoAcesso(request.getLogin());

            log.info("Login bem-sucedido: {}", request.getLogin());

            return ResponseEntity.ok(AuthResponseDTO.builder()
                .token(token)
                .tipo("Bearer")
                .login(request.getLogin())
                .build());
        } catch (AuthenticationException e) {
            log.error("Falha na autenticação: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(AuthResponseDTO.builder()
                    .message("Credenciais inválidas")
                    .build());
        }
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário", description = "Cria novo usuário no sistema")
    public ResponseEntity<UsuarioResponseDTO> register(@Valid @RequestBody UsuarioRequestDTO request) {
        log.info("Registrando novo usuário: {}", request.getLogin());
        UsuarioResponseDTO usuario = usuarioService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @PostMapping("/me")
    @Operation(summary = "Obter dados do usuário autenticado", description = "Retorna informações do usuário autenticado")
    public ResponseEntity<UsuarioResponseDTO> obterUsuarioAtual() {
        String login = org.springframework.security.core.context.SecurityContextHolder
            .getContext().getAuthentication().getName();
        return ResponseEntity.ok(usuarioService.obterPorLogin(login));
    }

    // Classes internas para requisição
    static class LoginRequestDTO {
        public String login;
        public String senha;

        public String getLogin() {
            return login;
        }

        public String getSenha() {
            return senha;
        }
    }
}

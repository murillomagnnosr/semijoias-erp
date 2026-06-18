package com.semijoiaserp.controller.web;

import com.semijoiaserp.dto.request.UsuarioRequestDTO;
import com.semijoiaserp.dto.response.UsuarioResponseDTO;
import com.semijoiaserp.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioWebController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "usuario/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("usuario", UsuarioRequestDTO.builder().perfil("OPERADOR").ativo(true).build());
        model.addAttribute("id", null);
        return "usuario/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        UsuarioResponseDTO u = usuarioService.obterPorId(id);
        UsuarioRequestDTO dto = UsuarioRequestDTO.builder()
            .login(u.getLogin())
            .nome(u.getNome())
            .email(u.getEmail())
            .perfil(u.getPerfil())
            .ativo(u.getAtivo())
            .senha("")
            .build();
        model.addAttribute("usuario", dto);
        model.addAttribute("id", id);
        return "usuario/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) Long id,
                         @ModelAttribute("usuario") UsuarioRequestDTO dto, RedirectAttributes ra) {
        try {
            if (id != null) {
                usuarioService.atualizar(id, dto);
            } else {
                usuarioService.criar(dto);
            }
            ra.addFlashAttribute("sucesso", "Usuário salvo.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/status")
    public String alterarStatus(@PathVariable Long id, @RequestParam boolean ativo, RedirectAttributes ra) {
        try {
            usuarioService.alterarStatus(id, ativo);
            ra.addFlashAttribute("sucesso", ativo ? "Usuário desbloqueado." : "Usuário bloqueado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}

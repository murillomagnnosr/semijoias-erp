package com.semijoiaserp.controller.web;

import com.semijoiaserp.service.SystemConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/configuracoes")
public class ConfiguracaoWebController {

    @Autowired
    private SystemConfigurationService service;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("configuracoes", service.listar());
        return "configuracao/lista";
    }

    @PostMapping("/{id}/salvar")
    public String salvar(@PathVariable Long id, @RequestParam String valor, RedirectAttributes ra) {
        try {
            service.atualizar(id, valor);
            ra.addFlashAttribute("sucesso", "Configuração atualizada.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/configuracoes";
    }
}

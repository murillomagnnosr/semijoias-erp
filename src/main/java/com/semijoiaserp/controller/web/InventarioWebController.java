package com.semijoiaserp.controller.web;

import com.semijoiaserp.dto.request.ContagemItemDTO;
import com.semijoiaserp.dto.request.InventarioRequestDTO;
import com.semijoiaserp.service.InventarioService;
import com.semijoiaserp.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventarios")
public class InventarioWebController {

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private ProdutoService produtoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("inventarios", inventarioService.listar());
        model.addAttribute("inventario", new InventarioRequestDTO());
        return "inventario/lista";
    }

    @PostMapping("/criar")
    public String criar(@ModelAttribute InventarioRequestDTO dto, RedirectAttributes ra) {
        try {
            inventarioService.criar(dto);
            ra.addFlashAttribute("sucesso", "Inventário criado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/inventarios";
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Model model) {
        model.addAttribute("inv", inventarioService.obterPorId(id));
        model.addAttribute("produtos", produtoService.listar(PageRequest.of(0, 500)).getContent());
        model.addAttribute("contagem", new ContagemItemDTO());
        return "inventario/detalhe";
    }

    @PostMapping("/{id}/contar")
    public String contar(@PathVariable Long id, @ModelAttribute ContagemItemDTO dto, RedirectAttributes ra) {
        try {
            inventarioService.registrarContagem(id, dto);
            ra.addFlashAttribute("sucesso", "Contagem registrada.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/inventarios/" + id;
    }

    @PostMapping("/{id}/concluir")
    public String concluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            inventarioService.concluir(id);
            ra.addFlashAttribute("sucesso", "Inventário concluído e estoque ajustado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/inventarios/" + id;
    }
}

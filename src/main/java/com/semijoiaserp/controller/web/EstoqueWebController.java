package com.semijoiaserp.controller.web;

import com.semijoiaserp.dto.request.MovimentacaoRequestDTO;
import com.semijoiaserp.service.EstoqueService;
import com.semijoiaserp.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/estoque")
public class EstoqueWebController {

    @Autowired
    private EstoqueService estoqueService;

    @Autowired
    private ProdutoService produtoService;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("produtos", produtoService.listar(PageRequest.of(0, 500)).getContent());
        model.addAttribute("movimentacoes", estoqueService.historicoGeral());
        model.addAttribute("movimentacao", new MovimentacaoRequestDTO());
        return "estoque/index";
    }

    @PostMapping("/movimentar")
    public String movimentar(@ModelAttribute MovimentacaoRequestDTO dto, RedirectAttributes ra) {
        try {
            estoqueService.movimentar(dto);
            ra.addFlashAttribute("sucesso", "Movimentação registrada com sucesso.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/estoque";
    }
}

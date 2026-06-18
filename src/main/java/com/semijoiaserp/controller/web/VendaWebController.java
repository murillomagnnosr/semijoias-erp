package com.semijoiaserp.controller.web;

import com.semijoiaserp.dto.request.VendaRequestDTO;
import com.semijoiaserp.service.ClienteService;
import com.semijoiaserp.service.FormaPagamentoService;
import com.semijoiaserp.service.ProdutoService;
import com.semijoiaserp.service.VendaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vendas")
public class VendaWebController {

    @Autowired
    private VendaService vendaService;

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private FormaPagamentoService formaPagamentoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("vendas", vendaService.listar(PageRequest.of(0, 100)).getContent());
        return "venda/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("produtos", produtoService.listar(PageRequest.of(0, 500)).getContent());
        model.addAttribute("clientes", clienteService.listar(PageRequest.of(0, 500)).getContent());
        model.addAttribute("formasPagamento", formaPagamentoService.listarAtivas());
        return "venda/nova";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute VendaRequestDTO dto, RedirectAttributes ra) {
        try {
            vendaService.criar(dto);
            ra.addFlashAttribute("sucesso", "Venda registrada com sucesso.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/vendas";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            vendaService.cancelar(id);
            ra.addFlashAttribute("sucesso", "Venda cancelada e estoque estornado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/vendas";
    }
}

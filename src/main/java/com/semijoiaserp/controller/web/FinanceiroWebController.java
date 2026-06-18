package com.semijoiaserp.controller.web;

import com.semijoiaserp.dto.request.ContaPagarRequestDTO;
import com.semijoiaserp.dto.request.ContaReceberRequestDTO;
import com.semijoiaserp.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/financeiro")
public class FinanceiroWebController {

    @Autowired
    private ContaPagarService contaPagarService;

    @Autowired
    private ContaReceberService contaReceberService;

    @Autowired
    private LancamentoFinanceiroService lancamentoService;

    @Autowired
    private FornecedorService fornecedorService;

    @Autowired
    private ClienteService clienteService;

    @GetMapping("/fluxo-caixa")
    public String fluxoCaixa(@RequestParam(defaultValue = "MES") String periodo,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                             Model model) {
        model.addAttribute("fluxo", lancamentoService.fluxoCaixa(periodo, data));
        model.addAttribute("periodo", periodo);
        return "financeiro/fluxo-caixa";
    }

    // ---- Contas a Pagar ----
    @GetMapping("/contas-pagar")
    public String contasPagar(Model model) {
        model.addAttribute("contas", contaPagarService.listar());
        model.addAttribute("fornecedores", fornecedorService.listar(PageRequest.of(0, 500)).getContent());
        model.addAttribute("conta", new ContaPagarRequestDTO());
        return "financeiro/contas-pagar";
    }

    @PostMapping("/contas-pagar/salvar")
    public String salvarContaPagar(@ModelAttribute ContaPagarRequestDTO dto, RedirectAttributes ra) {
        try {
            contaPagarService.criar(dto);
            ra.addFlashAttribute("sucesso", "Conta a pagar cadastrada.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/financeiro/contas-pagar";
    }

    @PostMapping("/contas-pagar/{id}/baixar")
    public String baixarContaPagar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            contaPagarService.baixar(id);
            ra.addFlashAttribute("sucesso", "Pagamento baixado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/financeiro/contas-pagar";
    }

    // ---- Contas a Receber ----
    @GetMapping("/contas-receber")
    public String contasReceber(Model model) {
        model.addAttribute("contas", contaReceberService.listar());
        model.addAttribute("clientes", clienteService.listar(PageRequest.of(0, 500)).getContent());
        model.addAttribute("conta", new ContaReceberRequestDTO());
        return "financeiro/contas-receber";
    }

    @PostMapping("/contas-receber/salvar")
    public String salvarContaReceber(@ModelAttribute ContaReceberRequestDTO dto, RedirectAttributes ra) {
        try {
            contaReceberService.criar(dto);
            ra.addFlashAttribute("sucesso", "Conta a receber cadastrada.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/financeiro/contas-receber";
    }

    @PostMapping("/contas-receber/{id}/baixar")
    public String baixarContaReceber(@PathVariable Long id, RedirectAttributes ra) {
        try {
            contaReceberService.baixar(id);
            ra.addFlashAttribute("sucesso", "Recebimento baixado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/financeiro/contas-receber";
    }
}

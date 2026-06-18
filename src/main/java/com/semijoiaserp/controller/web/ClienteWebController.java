package com.semijoiaserp.controller.web;

import com.semijoiaserp.dto.request.ClienteRequestDTO;
import com.semijoiaserp.dto.response.ClienteResponseDTO;
import com.semijoiaserp.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clientes")
public class ClienteWebController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clienteService.listar(PageRequest.of(0, 100)).getContent());
        return "cliente/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("cliente", ClienteRequestDTO.builder().ativo(true).build());
        model.addAttribute("id", null);
        return "cliente/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        ClienteResponseDTO c = clienteService.obterPorId(id);
        ClienteRequestDTO dto = ClienteRequestDTO.builder()
            .nome(c.getNome())
            .cpf(c.getCpf())
            .telefone(c.getTelefone())
            .whatsapp(c.getWhatsapp())
            .instagram(c.getInstagram())
            .email(c.getEmail())
            .endereco(c.getEndereco())
            .cidade(c.getCidade())
            .estado(c.getEstado())
            .cep(c.getCep())
            .ativo(c.getAtivo())
            .build();
        model.addAttribute("cliente", dto);
        model.addAttribute("id", id);
        return "cliente/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) Long id,
                         @ModelAttribute("cliente") ClienteRequestDTO dto) {
        if (id != null) {
            clienteService.atualizar(id, dto);
        } else {
            clienteService.criar(dto);
        }
        return "redirect:/clientes";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id) {
        clienteService.deletar(id);
        return "redirect:/clientes";
    }
}

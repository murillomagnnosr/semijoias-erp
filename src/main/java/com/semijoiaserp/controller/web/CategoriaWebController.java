package com.semijoiaserp.controller.web;

import com.semijoiaserp.dto.request.CategoriaRequestDTO;
import com.semijoiaserp.dto.response.CategoriaResponseDTO;
import com.semijoiaserp.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/categorias")
public class CategoriaWebController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "categoria/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("categoria", CategoriaRequestDTO.builder().ativo(true).build());
        model.addAttribute("id", null);
        return "categoria/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        CategoriaResponseDTO c = categoriaService.obterPorId(id);
        CategoriaRequestDTO dto = CategoriaRequestDTO.builder()
            .nome(c.getNome())
            .descricao(c.getDescricao())
            .ativo(c.getAtivo())
            .build();
        model.addAttribute("categoria", dto);
        model.addAttribute("id", id);
        return "categoria/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) Long id,
                         @ModelAttribute("categoria") CategoriaRequestDTO dto) {
        if (id != null) {
            categoriaService.atualizar(id, dto);
        } else {
            categoriaService.criar(dto);
        }
        return "redirect:/categorias";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id) {
        categoriaService.deletar(id);
        return "redirect:/categorias";
    }
}

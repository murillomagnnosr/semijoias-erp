package com.semijoiaserp.controller.web;

import com.semijoiaserp.dto.request.ProdutoRequestDTO;
import com.semijoiaserp.dto.response.ProdutoResponseDTO;
import com.semijoiaserp.service.CategoriaService;
import com.semijoiaserp.service.FornecedorService;
import com.semijoiaserp.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/produtos")
public class ProdutoWebController {

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private FornecedorService fornecedorService;

    @GetMapping
    public String listar(@RequestParam(required = false) String nome, Model model) {
        if (nome != null && !nome.isBlank()) {
            model.addAttribute("produtos", produtoService.buscarPorNome(nome, PageRequest.of(0, 100)).getContent());
            model.addAttribute("nome", nome);
        } else {
            model.addAttribute("produtos", produtoService.listar(PageRequest.of(0, 100)).getContent());
        }
        return "produto/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("produto", ProdutoRequestDTO.builder().status("ATIVO").quantidadeEstoque(0L).build());
        model.addAttribute("id", null);
        carregarCombos(model);
        return "produto/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        ProdutoResponseDTO p = produtoService.obterPorId(id);
        ProdutoRequestDTO dto = ProdutoRequestDTO.builder()
            .codigo(p.getCodigo())
            .nome(p.getNome())
            .descricao(p.getDescricao())
            .categoriaId(p.getCategoria() != null ? p.getCategoria().getId() : null)
            .precoCompra(p.getPrecoCompra())
            .precoVenda(p.getPrecoVenda())
            .quantidadeEstoque(p.getQuantidadeEstoque())
            .fornecedorId(p.getFornecedor() != null ? p.getFornecedor().getId() : null)
            .status(p.getStatus())
            .build();
        model.addAttribute("produto", dto);
        model.addAttribute("id", id);
        carregarCombos(model);
        return "produto/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) Long id,
                         @ModelAttribute("produto") ProdutoRequestDTO dto) {
        if (id != null) {
            produtoService.atualizar(id, dto);
        } else {
            produtoService.criar(dto);
        }
        return "redirect:/produtos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id) {
        produtoService.deletar(id);
        return "redirect:/produtos";
    }

    private void carregarCombos(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("fornecedores", fornecedorService.listar(PageRequest.of(0, 200)).getContent());
    }
}

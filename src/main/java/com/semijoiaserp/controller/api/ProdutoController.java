package com.semijoiaserp.controller.api;

import com.semijoiaserp.dto.request.ProdutoRequestDTO;
import com.semijoiaserp.dto.response.ProdutoResponseDTO;
import com.semijoiaserp.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos", description = "Gestão de produtos e estoque")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping
    @Operation(summary = "Listar produtos paginados")
    public ResponseEntity<Page<ProdutoResponseDTO>> listar(Pageable pageable) {
        return ResponseEntity.ok(produtoService.listar(pageable));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar produtos por nome")
    public ResponseEntity<Page<ProdutoResponseDTO>> buscar(@RequestParam String nome, Pageable pageable) {
        return ResponseEntity.ok(produtoService.buscarPorNome(nome, pageable));
    }

    @GetMapping("/categoria/{categoriaId}")
    @Operation(summary = "Buscar produtos por categoria")
    public ResponseEntity<Page<ProdutoResponseDTO>> porCategoria(@PathVariable Long categoriaId, Pageable pageable) {
        return ResponseEntity.ok(produtoService.buscarPorCategoria(categoriaId, pageable));
    }

    @GetMapping("/estoque-baixo")
    @Operation(summary = "Listar produtos com estoque baixo")
    public ResponseEntity<List<ProdutoResponseDTO>> estoqueBaixo(@RequestParam(defaultValue = "10") Long minimo) {
        return ResponseEntity.ok(produtoService.obterProdutosEstoqueBaixo(minimo));
    }

    @GetMapping("/sem-estoque")
    @Operation(summary = "Listar produtos sem estoque")
    public ResponseEntity<List<ProdutoResponseDTO>> semEstoque() {
        return ResponseEntity.ok(produtoService.obterProdutosSemEstoque());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter produto por ID")
    public ResponseEntity<ProdutoResponseDTO> obter(@PathVariable Long id) {
        return ResponseEntity.ok(produtoService.obterPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar produto")
    public ResponseEntity<ProdutoResponseDTO> criar(@Valid @RequestBody ProdutoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoService.criar(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar produto")
    public ResponseEntity<ProdutoResponseDTO> atualizar(@PathVariable Long id,
                                                        @Valid @RequestBody ProdutoRequestDTO dto) {
        return ResponseEntity.ok(produtoService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir produto")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        produtoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}

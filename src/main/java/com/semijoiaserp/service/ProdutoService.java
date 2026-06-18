package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.ProdutoRequestDTO;
import com.semijoiaserp.dto.response.ProdutoResponseDTO;
import com.semijoiaserp.entity.Categoria;
import com.semijoiaserp.entity.Fornecedor;
import com.semijoiaserp.entity.Produto;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.mapper.ProdutoMapper;
import com.semijoiaserp.repository.CategoriaRepository;
import com.semijoiaserp.repository.FornecedorRepository;
import com.semijoiaserp.repository.ProdutoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private ProdutoMapper produtoMapper;

    @Autowired
    private AuditLogService auditLogService;

    public ProdutoResponseDTO criar(ProdutoRequestDTO dto) {
        log.info("Criando novo produto: {}", dto.getNome());

        if (produtoRepository.existsByCodigo(dto.getCodigo())) {
            throw new RuntimeException("Código já existe: " + dto.getCodigo());
        }

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada: " + dto.getCategoriaId()));

        Produto produto = produtoMapper.toEntity(dto);
        produto.setCategoria(categoria);

        if (dto.getFornecedorId() != null) {
            Fornecedor fornecedor = fornecedorRepository.findById(dto.getFornecedorId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado: " + dto.getFornecedorId()));
            produto.setFornecedor(fornecedor);
        }

        produto.setStatus(Produto.StatusProduto.valueOf(dto.getStatus()));
        produto.setCustoTotal(produto.calcularCustoTotal());
        produto = produtoRepository.save(produto);

        auditLogService.registrar("INSERT", "Produto", produto.getId(), null,
            produtoMapper.toResponse(produto).toString());

        log.info("Produto criado com sucesso: {}", produto.getId());
        return produtoMapper.toResponse(produto);
    }

    public ProdutoResponseDTO obterPorId(Long id) {
        Produto produto = produtoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + id));
        return produtoMapper.toResponse(produto);
    }

    public Page<ProdutoResponseDTO> listar(Pageable pageable) {
        return produtoRepository.findByStatus(Produto.StatusProduto.ATIVO, pageable)
            .map(produtoMapper::toResponse);
    }

    public Page<ProdutoResponseDTO> buscarPorNome(String nome, Pageable pageable) {
        return produtoRepository.findByNomeContainingIgnoreCaseAndStatus(nome, Produto.StatusProduto.ATIVO, pageable)
            .map(produtoMapper::toResponse);
    }

    public Page<ProdutoResponseDTO> buscarPorCategoria(Long categoriaId, Pageable pageable) {
        return produtoRepository.findByCategoriaIdAndStatus(categoriaId, Produto.StatusProduto.ATIVO, pageable)
            .map(produtoMapper::toResponse);
    }

    public List<ProdutoResponseDTO> obterProdutosEstoqueBaixo(Long minimo) {
        return produtoRepository.findProdutosEstoqueBaixo(minimo, Produto.StatusProduto.ATIVO).stream()
            .map(produtoMapper::toResponse)
            .toList();
    }

    public List<ProdutoResponseDTO> obterProdutosSemEstoque() {
        return produtoRepository.findProdutosSemEstoque(Produto.StatusProduto.ATIVO).stream()
            .map(produtoMapper::toResponse)
            .toList();
    }

    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {
        log.info("Atualizando produto: {}", id);

        Produto produto = produtoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + id));

        String produtoAnterior = produto.toString();

        if (!produto.getCodigo().equals(dto.getCodigo()) && produtoRepository.existsByCodigo(dto.getCodigo())) {
            throw new RuntimeException("Código já existe: " + dto.getCodigo());
        }

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada: " + dto.getCategoriaId()));

        produto.setCodigo(dto.getCodigo());
        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setCategoria(categoria);
        produto.setPrecoCompra(dto.getPrecoCompra());
        produto.setPrecoVenda(dto.getPrecoVenda());
        produto.setCustoFrete(dto.getCustoFrete() != null ? dto.getCustoFrete() : java.math.BigDecimal.ZERO);
        produto.setCustoEmbalagem(dto.getCustoEmbalagem() != null ? dto.getCustoEmbalagem() : java.math.BigDecimal.ZERO);
        produto.setCustoTaxas(dto.getCustoTaxas() != null ? dto.getCustoTaxas() : java.math.BigDecimal.ZERO);
        produto.setEstoqueMinimo(dto.getEstoqueMinimo() != null ? dto.getEstoqueMinimo() : 0L);
        produto.setStatus(Produto.StatusProduto.valueOf(dto.getStatus()));
        produto.setCustoTotal(produto.calcularCustoTotal());

        if (dto.getFornecedorId() != null) {
            Fornecedor fornecedor = fornecedorRepository.findById(dto.getFornecedorId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado: " + dto.getFornecedorId()));
            produto.setFornecedor(fornecedor);
        }

        produto = produtoRepository.save(produto);

        auditLogService.registrar("UPDATE", "Produto", produto.getId(), produtoAnterior,
            produto.toString());

        log.info("Produto atualizado com sucesso: {}", id);
        return produtoMapper.toResponse(produto);
    }

    public void deletar(Long id) {
        log.info("Deletando produto: {}", id);

        Produto produto = produtoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + id));

        produto.setStatus(Produto.StatusProduto.INATIVO);
        produtoRepository.save(produto);

        auditLogService.registrar("DELETE", "Produto", id, produto.toString(), null);

        log.info("Produto deletado com sucesso: {}", id);
    }
}

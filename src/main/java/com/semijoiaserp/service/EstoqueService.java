package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.MovimentacaoRequestDTO;
import com.semijoiaserp.dto.response.MovimentacaoResponseDTO;
import com.semijoiaserp.entity.MovimentacaoEstoque;
import com.semijoiaserp.entity.Produto;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.repository.MovimentacaoEstoqueRepository;
import com.semijoiaserp.repository.ProdutoRepository;
import com.semijoiaserp.repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
public class EstoqueService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private MovimentacaoEstoqueRepository movimentacaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private com.semijoiaserp.log.ApplicationLogService applicationLogService;

    /**
     * Processa uma movimentação a partir do DTO (ENTRADA, SAIDA ou AJUSTE).
     */
    public MovimentacaoResponseDTO movimentar(MovimentacaoRequestDTO dto) {
        MovimentacaoEstoque.TipoMovimentacao tipo =
            MovimentacaoEstoque.TipoMovimentacao.valueOf(dto.getTipo().toUpperCase());

        return switch (tipo) {
            case ENTRADA -> entrada(dto.getProdutoId(), dto.getQuantidade(), dto.getMotivo(), null);
            case SAIDA -> saida(dto.getProdutoId(), dto.getQuantidade(), dto.getMotivo(), null);
            case AJUSTE -> ajuste(dto.getProdutoId(), dto.getQuantidade(), dto.getMotivo());
        };
    }

    public MovimentacaoResponseDTO entrada(Long produtoId, Long quantidade, String motivo, Long vendaId) {
        Produto produto = buscarProduto(produtoId);
        long anterior = produto.getQuantidadeEstoque();
        long nova = anterior + quantidade;
        produto.setQuantidadeEstoque(nova);
        produtoRepository.save(produto);
        return registrar(produto, MovimentacaoEstoque.TipoMovimentacao.ENTRADA, quantidade, anterior, nova, motivo, vendaId);
    }

    public MovimentacaoResponseDTO saida(Long produtoId, Long quantidade, String motivo, Long vendaId) {
        Produto produto = buscarProduto(produtoId);
        long anterior = produto.getQuantidadeEstoque();
        if (anterior < quantidade) {
            throw new RuntimeException("Estoque insuficiente para o produto " + produto.getNome()
                + " (disponível: " + anterior + ", solicitado: " + quantidade + ")");
        }
        long nova = anterior - quantidade;
        produto.setQuantidadeEstoque(nova);
        produtoRepository.save(produto);
        return registrar(produto, MovimentacaoEstoque.TipoMovimentacao.SAIDA, quantidade, anterior, nova, motivo, vendaId);
    }

    /**
     * Ajuste manual: define a quantidade física como o valor informado.
     */
    public MovimentacaoResponseDTO ajuste(Long produtoId, Long novaQuantidade, String motivo) {
        Produto produto = buscarProduto(produtoId);
        long anterior = produto.getQuantidadeEstoque();
        produto.setQuantidadeEstoque(novaQuantidade);
        produtoRepository.save(produto);
        long diferenca = novaQuantidade - anterior;
        return registrar(produto, MovimentacaoEstoque.TipoMovimentacao.AJUSTE, diferenca, anterior, novaQuantidade, motivo, null);
    }

    public Long consultarSaldo(Long produtoId) {
        return buscarProduto(produtoId).getQuantidadeEstoque();
    }

    public List<MovimentacaoResponseDTO> historico(Long produtoId) {
        return movimentacaoRepository.findByProdutoIdOrderByDataMovimentacaoDesc(produtoId)
            .stream().map(this::toResponse).toList();
    }

    public List<MovimentacaoResponseDTO> historicoGeral() {
        return movimentacaoRepository.findAll(
                org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Direction.DESC, "dataMovimentacao"))
            .stream().map(this::toResponse).toList();
    }

    private MovimentacaoResponseDTO registrar(Produto produto, MovimentacaoEstoque.TipoMovimentacao tipo,
                                              Long quantidade, long anterior, long nova, String motivo, Long vendaId) {
        MovimentacaoEstoque mov = MovimentacaoEstoque.builder()
            .produto(produto)
            .tipo(tipo)
            .quantidade(quantidade)
            .quantidadeAnterior(anterior)
            .quantidadeNova(nova)
            .motivo(motivo)
            .usuarioId(usuarioLogadoId())
            .vendaId(vendaId)
            .build();
        mov = movimentacaoRepository.save(mov);

        auditLogService.registrar("MOVIMENTACAO_" + tipo.name(), "Estoque", produto.getId(),
            String.valueOf(anterior), String.valueOf(nova));

        applicationLogService.negocio("MOVIMENTACAO", tipo.name() + " produto=" + produto.getCodigo()
            + " " + anterior + " -> " + nova);

        log.info("Movimentação {} produto={} qtd={} -> {}", tipo, produto.getId(), anterior, nova);
        return toResponse(mov);
    }

    private MovimentacaoResponseDTO toResponse(MovimentacaoEstoque mov) {
        return MovimentacaoResponseDTO.builder()
            .id(mov.getId())
            .produtoId(mov.getProduto().getId())
            .produtoCodigo(mov.getProduto().getCodigo())
            .produtoNome(mov.getProduto().getNome())
            .tipo(mov.getTipo().name())
            .quantidade(mov.getQuantidade())
            .quantidadeAnterior(mov.getQuantidadeAnterior())
            .quantidadeNova(mov.getQuantidadeNova())
            .motivo(mov.getMotivo())
            .vendaId(mov.getVendaId())
            .dataMovimentacao(mov.getDataMovimentacao())
            .build();
    }

    private Produto buscarProduto(Long id) {
        return produtoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + id));
    }

    private Long usuarioLogadoId() {
        try {
            String login = SecurityContextHolder.getContext().getAuthentication().getName();
            return usuarioRepository.findByLogin(login).map(u -> u.getId()).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
}

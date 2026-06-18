package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.VendaRequestDTO;
import com.semijoiaserp.dto.response.VendaResponseDTO;
import com.semijoiaserp.entity.Cliente;
import com.semijoiaserp.entity.Produto;
import com.semijoiaserp.entity.Venda;
import com.semijoiaserp.entity.VendaItem;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.mapper.VendaMapper;
import com.semijoiaserp.repository.ClienteRepository;
import com.semijoiaserp.repository.ProdutoRepository;
import com.semijoiaserp.repository.VendaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
public class VendaService {

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private VendaMapper vendaMapper;

    @Autowired
    private EstoqueService estoqueService;

    @Autowired
    private LancamentoFinanceiroService lancamentoService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private com.semijoiaserp.log.ApplicationLogService applicationLogService;

    public VendaResponseDTO criar(VendaRequestDTO dto) {
        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new RuntimeException("A venda deve conter ao menos um item");
        }

        Venda venda = new Venda();
        venda.setDataVenda(LocalDateTime.now());
        venda.setFormaPagamento(dto.getFormaPagamento());
        venda.setObservacoes(dto.getObservacoes());
        venda.setStatus(Venda.StatusVenda.CONFIRMADA);

        // Cliente é opcional (venda avulsa / sem cliente identificado)
        if (dto.getClienteId() != null) {
            Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + dto.getClienteId()));
            venda.setCliente(cliente);
        }

        List<VendaItem> itens = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (VendaRequestDTO.VendaItemRequestDTO itemDto : dto.getItens()) {
            Produto produto = produtoRepository.findById(itemDto.getProdutoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + itemDto.getProdutoId()));

            VendaItem item = VendaItem.builder()
                .venda(venda)
                .produto(produto)
                .quantidade(itemDto.getQuantidade())
                .valorUnitario(itemDto.getValorUnitario())
                .desconto(itemDto.getDesconto() != null ? itemDto.getDesconto() : BigDecimal.ZERO)
                .build();

            total = total.add(item.calcularSubtotal());
            itens.add(item);
        }

        venda.setItens(itens);
        venda.setValorTotal(total);
        venda = vendaRepository.save(venda);

        // Baixa automática de estoque (RF14) + registro de movimentação
        for (VendaItem item : venda.getItens()) {
            estoqueService.saida(item.getProduto().getId(), item.getQuantidade(),
                "Venda #" + venda.getId(), venda.getId());
        }

        // Registra a entrada financeira da venda
        lancamentoService.registrarVenda(venda);

        auditLogService.registrar("INSERT", "Venda", venda.getId(), null,
            "Total: " + total + " | itens: " + itens.size());

        applicationLogService.negocio("VENDA", "Venda #" + venda.getId() + " registrada. Total=" + total
            + ", itens=" + itens.size());

        log.info("Venda {} criada. Total={} itens={}", venda.getId(), total, itens.size());
        return vendaMapper.toResponse(venda);
    }

    public VendaResponseDTO obterPorId(Long id) {
        return vendaMapper.toResponse(buscar(id));
    }

    public Page<VendaResponseDTO> listar(Pageable pageable) {
        return vendaRepository.findAll(pageable).map(vendaMapper::toResponse);
    }

    public VendaResponseDTO cancelar(Long id) {
        Venda venda = buscar(id);
        if (venda.getStatus() == Venda.StatusVenda.CANCELADA) {
            throw new RuntimeException("Venda já está cancelada");
        }

        // Estorna o estoque dos itens
        for (VendaItem item : venda.getItens()) {
            estoqueService.entrada(item.getProduto().getId(), item.getQuantidade(),
                "Estorno da venda #" + venda.getId(), venda.getId());
        }

        venda.setStatus(Venda.StatusVenda.CANCELADA);
        venda = vendaRepository.save(venda);

        // Estorna a entrada financeira da venda
        lancamentoService.estornarVenda(venda.getId());

        auditLogService.registrar("CANCELAMENTO", "Venda", venda.getId(),
            "CONFIRMADA", "CANCELADA");

        log.info("Venda {} cancelada e estoque estornado", id);
        return vendaMapper.toResponse(venda);
    }

    private Venda buscar(Long id) {
        return vendaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada: " + id));
    }
}

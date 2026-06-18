package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.ContagemItemDTO;
import com.semijoiaserp.dto.request.InventarioRequestDTO;
import com.semijoiaserp.dto.response.InventarioResponseDTO;
import com.semijoiaserp.entity.Inventario;
import com.semijoiaserp.entity.InventarioItem;
import com.semijoiaserp.entity.Produto;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.repository.InventarioItemRepository;
import com.semijoiaserp.repository.InventarioRepository;
import com.semijoiaserp.repository.ProdutoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@Transactional
public class InventarioService {

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private InventarioItemRepository itemRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private EstoqueService estoqueService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private com.semijoiaserp.log.ApplicationLogService applicationLogService;

    public InventarioResponseDTO criar(InventarioRequestDTO dto) {
        Inventario inv = Inventario.builder()
            .descricao(dto.getDescricao())
            .status(Inventario.StatusInventario.ABERTO)
            .build();
        inv = inventarioRepository.save(inv);
        auditLogService.registrar("INSERT", "Inventario", inv.getId(), null, dto.getDescricao());
        return toResponse(inv);
    }

    public List<InventarioResponseDTO> listar() {
        return inventarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    public InventarioResponseDTO obterPorId(Long id) {
        return toResponse(buscar(id));
    }

    /**
     * Registra a contagem física de um produto no inventário (compara com o estoque do sistema).
     */
    public InventarioResponseDTO registrarContagem(Long inventarioId, ContagemItemDTO dto) {
        Inventario inv = buscar(inventarioId);
        if (inv.getStatus() != Inventario.StatusInventario.ABERTO) {
            throw new RuntimeException("Inventário não está aberto para contagem");
        }
        Produto produto = produtoRepository.findById(dto.getProdutoId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + dto.getProdutoId()));

        long sistema = produto.getQuantidadeEstoque();
        long fisica = dto.getQuantidadeFisica();

        // Se já houver contagem desse produto, atualiza
        InventarioItem item = itemRepository.findByInventarioId(inventarioId).stream()
            .filter(i -> i.getProduto().getId().equals(produto.getId()))
            .findFirst()
            .orElse(InventarioItem.builder().inventario(inv).produto(produto).build());

        item.setQuantidadeSistema(sistema);
        item.setQuantidadeFisica(fisica);
        item.setDiferenca(fisica - sistema);
        item.setJustificativa(dto.getJustificativa());
        itemRepository.save(item);

        return toResponse(buscar(inventarioId));
    }

    /**
     * Conclui o inventário gerando ajustes automáticos de estoque para as divergências.
     */
    public InventarioResponseDTO concluir(Long inventarioId) {
        Inventario inv = buscar(inventarioId);
        if (inv.getStatus() != Inventario.StatusInventario.ABERTO) {
            throw new RuntimeException("Inventário já foi finalizado");
        }

        List<InventarioItem> itens = itemRepository.findByInventarioId(inventarioId);
        int ajustes = 0;
        for (InventarioItem item : itens) {
            if (item.getDiferenca() != null && item.getDiferenca() != 0) {
                estoqueService.ajuste(item.getProduto().getId(), item.getQuantidadeFisica(),
                    "Ajuste de inventário #" + inv.getId()
                        + (item.getJustificativa() != null ? " - " + item.getJustificativa() : ""));
                ajustes++;
            }
        }

        inv.setStatus(Inventario.StatusInventario.CONCLUIDO);
        inv.setDataConclusao(LocalDateTime.now());
        inv = inventarioRepository.save(inv);

        auditLogService.registrar("CONCLUSAO", "Inventario", inv.getId(), "ABERTO",
            "CONCLUIDO (" + ajustes + " ajustes)");
        applicationLogService.negocio("INVENTARIO", "Inventário #" + inv.getId()
            + " concluído com " + ajustes + " ajustes de estoque");
        log.info("Inventário {} concluído com {} ajustes", inventarioId, ajustes);
        return toResponse(inv);
    }

    public InventarioResponseDTO cancelar(Long inventarioId) {
        Inventario inv = buscar(inventarioId);
        inv.setStatus(Inventario.StatusInventario.CANCELADO);
        inv = inventarioRepository.save(inv);
        auditLogService.registrar("CANCELAMENTO", "Inventario", inv.getId(), null, "CANCELADO");
        return toResponse(inv);
    }

    private Inventario buscar(Long id) {
        return inventarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Inventário não encontrado: " + id));
    }

    private InventarioResponseDTO toResponse(Inventario inv) {
        List<InventarioResponseDTO.InventarioItemResponseDTO> itens =
            itemRepository.findByInventarioId(inv.getId()).stream()
                .map(i -> InventarioResponseDTO.InventarioItemResponseDTO.builder()
                    .id(i.getId())
                    .produtoId(i.getProduto().getId())
                    .produtoCodigo(i.getProduto().getCodigo())
                    .produtoNome(i.getProduto().getNome())
                    .quantidadeSistema(i.getQuantidadeSistema())
                    .quantidadeFisica(i.getQuantidadeFisica())
                    .diferenca(i.getDiferenca())
                    .justificativa(i.getJustificativa())
                    .build())
                .toList();

        return InventarioResponseDTO.builder()
            .id(inv.getId())
            .descricao(inv.getDescricao())
            .status(inv.getStatus().name())
            .dataCriacao(inv.getDataCriacao())
            .dataConclusao(inv.getDataConclusao())
            .itens(itens)
            .build();
    }
}

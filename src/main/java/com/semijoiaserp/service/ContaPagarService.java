package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.ContaPagarRequestDTO;
import com.semijoiaserp.dto.response.ContaPagarResponseDTO;
import com.semijoiaserp.entity.ContaPagar;
import com.semijoiaserp.entity.Fornecedor;
import com.semijoiaserp.entity.LancamentoFinanceiro;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.repository.ContaPagarRepository;
import com.semijoiaserp.repository.FornecedorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Transactional
public class ContaPagarService {

    @Autowired
    private ContaPagarRepository repository;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private LancamentoFinanceiroService lancamentoService;

    @Autowired
    private AuditLogService auditLogService;

    public ContaPagarResponseDTO criar(ContaPagarRequestDTO dto) {
        Fornecedor fornecedor = fornecedorRepository.findById(dto.getFornecedorId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado: " + dto.getFornecedorId()));

        ContaPagar c = ContaPagar.builder()
            .descricao(dto.getDescricao())
            .fornecedor(fornecedor)
            .valor(dto.getValor())
            .vencimento(dto.getVencimento())
            .status(ContaPagar.StatusConta.PENDENTE)
            .observacoes(dto.getObservacoes())
            .build();
        c = repository.save(c);
        auditLogService.registrar("INSERT", "ContaPagar", c.getId(), null, dto.getDescricao() + " - " + dto.getValor());
        return toResponse(c);
    }

    public List<ContaPagarResponseDTO> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public ContaPagarResponseDTO obterPorId(Long id) {
        return toResponse(buscar(id));
    }

    public ContaPagarResponseDTO atualizar(Long id, ContaPagarRequestDTO dto) {
        ContaPagar c = buscar(id);
        Fornecedor fornecedor = fornecedorRepository.findById(dto.getFornecedorId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado: " + dto.getFornecedorId()));
        c.setDescricao(dto.getDescricao());
        c.setFornecedor(fornecedor);
        c.setValor(dto.getValor());
        c.setVencimento(dto.getVencimento());
        c.setObservacoes(dto.getObservacoes());
        c = repository.save(c);
        auditLogService.registrar("UPDATE", "ContaPagar", id, null, dto.getDescricao());
        return toResponse(c);
    }

    /**
     * Baixa de pagamento: marca como PAGA e gera o lançamento financeiro de saída.
     */
    public ContaPagarResponseDTO baixar(Long id) {
        ContaPagar c = buscar(id);
        if (c.getStatus() == ContaPagar.StatusConta.PAGA) {
            throw new RuntimeException("Conta já está paga");
        }
        c.setStatus(ContaPagar.StatusConta.PAGA);
        c.setDataPagamento(LocalDate.now());
        c = repository.save(c);

        lancamentoService.registrarSaida(LancamentoFinanceiro.CategoriaLancamento.COMPRA,
            "Pagamento: " + c.getDescricao(), c.getValor(), c.getDataPagamento(), c.getId());

        auditLogService.registrar("BAIXA_PAGAMENTO", "ContaPagar", id, "PENDENTE", "PAGA");
        log.info("Conta a pagar {} baixada", id);
        return toResponse(c);
    }

    public void deletar(Long id) {
        ContaPagar c = buscar(id);
        c.setStatus(ContaPagar.StatusConta.CANCELADA);
        repository.save(c);
        auditLogService.registrar("CANCELAMENTO", "ContaPagar", id, null, "CANCELADA");
    }

    private ContaPagar buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Conta a pagar não encontrada: " + id));
    }

    private ContaPagarResponseDTO toResponse(ContaPagar c) {
        return ContaPagarResponseDTO.builder()
            .id(c.getId())
            .descricao(c.getDescricao())
            .fornecedorId(c.getFornecedor() != null ? c.getFornecedor().getId() : null)
            .fornecedorNome(c.getFornecedor() != null ? c.getFornecedor().getNome() : null)
            .valor(c.getValor())
            .vencimento(c.getVencimento())
            .dataPagamento(c.getDataPagamento())
            .status(c.getStatus().name())
            .observacoes(c.getObservacoes())
            .build();
    }
}

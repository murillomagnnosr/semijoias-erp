package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.ContaReceberRequestDTO;
import com.semijoiaserp.dto.response.ContaReceberResponseDTO;
import com.semijoiaserp.entity.Cliente;
import com.semijoiaserp.entity.ContaReceber;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.repository.ClienteRepository;
import com.semijoiaserp.repository.ContaReceberRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Transactional
public class ContaReceberService {

    @Autowired
    private ContaReceberRepository repository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private LancamentoFinanceiroService lancamentoService;

    @Autowired
    private AuditLogService auditLogService;

    public ContaReceberResponseDTO criar(ContaReceberRequestDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + dto.getClienteId()));

        ContaReceber c = ContaReceber.builder()
            .descricao(dto.getDescricao())
            .cliente(cliente)
            .valor(dto.getValor())
            .vencimento(dto.getVencimento())
            .status(ContaReceber.StatusConta.PENDENTE)
            .observacoes(dto.getObservacoes())
            .build();
        c = repository.save(c);
        auditLogService.registrar("INSERT", "ContaReceber", c.getId(), null, dto.getDescricao() + " - " + dto.getValor());
        return toResponse(c);
    }

    public List<ContaReceberResponseDTO> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public ContaReceberResponseDTO obterPorId(Long id) {
        return toResponse(buscar(id));
    }

    public ContaReceberResponseDTO atualizar(Long id, ContaReceberRequestDTO dto) {
        ContaReceber c = buscar(id);
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + dto.getClienteId()));
        c.setDescricao(dto.getDescricao());
        c.setCliente(cliente);
        c.setValor(dto.getValor());
        c.setVencimento(dto.getVencimento());
        c.setObservacoes(dto.getObservacoes());
        c = repository.save(c);
        auditLogService.registrar("UPDATE", "ContaReceber", id, null, dto.getDescricao());
        return toResponse(c);
    }

    /**
     * Baixa de recebimento: marca como RECEBIDA e gera o lançamento financeiro de entrada.
     */
    public ContaReceberResponseDTO baixar(Long id) {
        ContaReceber c = buscar(id);
        if (c.getStatus() == ContaReceber.StatusConta.RECEBIDA) {
            throw new RuntimeException("Conta já está recebida");
        }
        c.setStatus(ContaReceber.StatusConta.RECEBIDA);
        c.setDataRecebimento(LocalDate.now());
        c = repository.save(c);

        lancamentoService.registrarRecebimento("Recebimento: " + c.getDescricao(),
            c.getValor(), c.getDataRecebimento(), c.getId());

        auditLogService.registrar("BAIXA_RECEBIMENTO", "ContaReceber", id, "PENDENTE", "RECEBIDA");
        log.info("Conta a receber {} baixada", id);
        return toResponse(c);
    }

    public void deletar(Long id) {
        ContaReceber c = buscar(id);
        c.setStatus(ContaReceber.StatusConta.CANCELADA);
        repository.save(c);
        auditLogService.registrar("CANCELAMENTO", "ContaReceber", id, null, "CANCELADA");
    }

    private ContaReceber buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Conta a receber não encontrada: " + id));
    }

    private ContaReceberResponseDTO toResponse(ContaReceber c) {
        return ContaReceberResponseDTO.builder()
            .id(c.getId())
            .descricao(c.getDescricao())
            .clienteId(c.getCliente() != null ? c.getCliente().getId() : null)
            .clienteNome(c.getCliente() != null ? c.getCliente().getNome() : null)
            .valor(c.getValor())
            .vencimento(c.getVencimento())
            .dataRecebimento(c.getDataRecebimento())
            .status(c.getStatus().name())
            .observacoes(c.getObservacoes())
            .build();
    }
}

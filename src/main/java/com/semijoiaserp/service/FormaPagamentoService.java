package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.FormaPagamentoRequestDTO;
import com.semijoiaserp.dto.response.FormaPagamentoResponseDTO;
import com.semijoiaserp.entity.FormaPagamento;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.mapper.FormaPagamentoMapper;
import com.semijoiaserp.repository.FormaPagamentoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
public class FormaPagamentoService {

    @Autowired
    private FormaPagamentoRepository repository;

    @Autowired
    private FormaPagamentoMapper mapper;

    @Autowired
    private AuditLogService auditLogService;

    public List<FormaPagamentoResponseDTO> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public List<FormaPagamentoResponseDTO> listarAtivas() {
        return repository.findByAtivoTrueOrderByNome().stream().map(mapper::toResponse).toList();
    }

    public FormaPagamentoResponseDTO obterPorId(Long id) {
        return mapper.toResponse(buscar(id));
    }

    public FormaPagamentoResponseDTO criar(FormaPagamentoRequestDTO dto) {
        if (repository.existsByNome(dto.getNome())) {
            throw new RuntimeException("Forma de pagamento já existe: " + dto.getNome());
        }
        FormaPagamento entity = mapper.toEntity(dto);
        entity = repository.save(entity);
        auditLogService.registrar("INSERT", "FormaPagamento", entity.getId(), null, dto.getNome());
        return mapper.toResponse(entity);
    }

    public FormaPagamentoResponseDTO atualizar(Long id, FormaPagamentoRequestDTO dto) {
        FormaPagamento entity = buscar(id);
        String anterior = entity.getNome();
        entity.setNome(dto.getNome());
        entity.setAtivo(dto.getAtivo());
        entity = repository.save(entity);
        auditLogService.registrar("UPDATE", "FormaPagamento", id, anterior, dto.getNome());
        return mapper.toResponse(entity);
    }

    public void deletar(Long id) {
        FormaPagamento entity = buscar(id);
        entity.setAtivo(false);
        repository.save(entity);
        auditLogService.registrar("DELETE", "FormaPagamento", id, entity.getNome(), null);
    }

    private FormaPagamento buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Forma de pagamento não encontrada: " + id));
    }
}

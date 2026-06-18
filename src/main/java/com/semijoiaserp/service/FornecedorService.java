package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.FornecedorRequestDTO;
import com.semijoiaserp.dto.response.FornecedorResponseDTO;
import com.semijoiaserp.entity.Fornecedor;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.mapper.FornecedorMapper;
import com.semijoiaserp.repository.FornecedorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class FornecedorService {

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private FornecedorMapper fornecedorMapper;

    @Autowired
    private AuditLogService auditLogService;

    public FornecedorResponseDTO criar(FornecedorRequestDTO dto) {
        log.info("Criando novo fornecedor: {}", dto.getNome());

        if (dto.getCnpj() != null && fornecedorRepository.existsByCnpj(dto.getCnpj())) {
            throw new RuntimeException("CNPJ já existe: " + dto.getCnpj());
        }

        if (dto.getEmail() != null && fornecedorRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já existe: " + dto.getEmail());
        }

        Fornecedor fornecedor = fornecedorMapper.toEntity(dto);
        fornecedor = fornecedorRepository.save(fornecedor);

        auditLogService.registrar("INSERT", "Fornecedor", fornecedor.getId(), null,
            fornecedorMapper.toResponse(fornecedor).toString());

        log.info("Fornecedor criado com sucesso: {}", fornecedor.getId());
        return fornecedorMapper.toResponse(fornecedor);
    }

    public FornecedorResponseDTO obterPorId(Long id) {
        Fornecedor fornecedor = fornecedorRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado: " + id));
        return fornecedorMapper.toResponse(fornecedor);
    }

    public Page<FornecedorResponseDTO> listar(Pageable pageable) {
        return fornecedorRepository.findByAtivoTrue(pageable)
            .map(fornecedorMapper::toResponse);
    }

    public Page<FornecedorResponseDTO> buscarPorNome(String nome, Pageable pageable) {
        return fornecedorRepository.findByNomeContainingIgnoreCaseAndAtivoTrue(nome, pageable)
            .map(fornecedorMapper::toResponse);
    }

    public FornecedorResponseDTO atualizar(Long id, FornecedorRequestDTO dto) {
        log.info("Atualizando fornecedor: {}", id);

        Fornecedor fornecedor = fornecedorRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado: " + id));

        String fornecedorAnterior = fornecedor.toString();

        if (dto.getCnpj() != null && !fornecedor.getCnpj().equals(dto.getCnpj()) && fornecedorRepository.existsByCnpj(dto.getCnpj())) {
            throw new RuntimeException("CNPJ já existe: " + dto.getCnpj());
        }

        if (dto.getEmail() != null && !fornecedor.getEmail().equals(dto.getEmail()) && fornecedorRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já existe: " + dto.getEmail());
        }

        fornecedor.setNome(dto.getNome());
        fornecedor.setCnpj(dto.getCnpj());
        fornecedor.setTelefone(dto.getTelefone());
        fornecedor.setEmail(dto.getEmail());
        fornecedor.setEndereco(dto.getEndereco());
        fornecedor.setCidade(dto.getCidade());
        fornecedor.setEstado(dto.getEstado());
        fornecedor.setCep(dto.getCep());
        fornecedor.setAtivo(dto.getAtivo());

        fornecedor = fornecedorRepository.save(fornecedor);

        auditLogService.registrar("UPDATE", "Fornecedor", fornecedor.getId(), fornecedorAnterior,
            fornecedor.toString());

        log.info("Fornecedor atualizado com sucesso: {}", id);
        return fornecedorMapper.toResponse(fornecedor);
    }

    public void deletar(Long id) {
        log.info("Deletando fornecedor: {}", id);

        Fornecedor fornecedor = fornecedorRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor não encontrado: " + id));

        fornecedor.setAtivo(false);
        fornecedorRepository.save(fornecedor);

        auditLogService.registrar("DELETE", "Fornecedor", id, fornecedor.toString(), null);

        log.info("Fornecedor deletado com sucesso: {}", id);
    }
}

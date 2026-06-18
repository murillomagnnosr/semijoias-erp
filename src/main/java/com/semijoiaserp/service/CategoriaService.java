package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.CategoriaRequestDTO;
import com.semijoiaserp.dto.response.CategoriaResponseDTO;
import com.semijoiaserp.entity.Categoria;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.mapper.CategoriaMapper;
import com.semijoiaserp.repository.CategoriaRepository;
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
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private CategoriaMapper categoriaMapper;

    @Autowired
    private AuditLogService auditLogService;

    public CategoriaResponseDTO criar(CategoriaRequestDTO dto) {
        log.info("Criando nova categoria: {}", dto.getNome());

        if (categoriaRepository.existsByNome(dto.getNome())) {
            throw new RuntimeException("Categoria já existe: " + dto.getNome());
        }

        Categoria categoria = categoriaMapper.toEntity(dto);
        categoria = categoriaRepository.save(categoria);

        auditLogService.registrar("INSERT", "Categoria", categoria.getId(), null,
            categoriaMapper.toResponse(categoria).toString());

        log.info("Categoria criada com sucesso: {}", categoria.getId());
        return categoriaMapper.toResponse(categoria);
    }

    public CategoriaResponseDTO obterPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada: " + id));
        return categoriaMapper.toResponse(categoria);
    }

    public Page<CategoriaResponseDTO> listar(Pageable pageable) {
        return categoriaRepository.findByAtivoTrue(pageable)
            .map(categoriaMapper::toResponse);
    }

    public List<CategoriaResponseDTO> listarTodas() {
        return categoriaRepository.findByAtivoTrue().stream()
            .map(categoriaMapper::toResponse)
            .toList();
    }

    public CategoriaResponseDTO atualizar(Long id, CategoriaRequestDTO dto) {
        log.info("Atualizando categoria: {}", id);

        Categoria categoria = categoriaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada: " + id));

        String categoriaAnterior = categoria.toString();

        if (!categoria.getNome().equals(dto.getNome()) && categoriaRepository.existsByNome(dto.getNome())) {
            throw new RuntimeException("Categoria já existe: " + dto.getNome());
        }

        categoria.setNome(dto.getNome());
        categoria.setDescricao(dto.getDescricao());
        categoria.setAtivo(dto.getAtivo());

        categoria = categoriaRepository.save(categoria);

        auditLogService.registrar("UPDATE", "Categoria", categoria.getId(), categoriaAnterior,
            categoria.toString());

        log.info("Categoria atualizada com sucesso: {}", id);
        return categoriaMapper.toResponse(categoria);
    }

    public void deletar(Long id) {
        log.info("Deletando categoria: {}", id);

        Categoria categoria = categoriaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada: " + id));

        categoria.setAtivo(false);
        categoriaRepository.save(categoria);

        auditLogService.registrar("DELETE", "Categoria", id, categoria.toString(), null);

        log.info("Categoria deletada com sucesso: {}", id);
    }
}

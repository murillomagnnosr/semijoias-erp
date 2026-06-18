package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.ClienteRequestDTO;
import com.semijoiaserp.dto.response.ClienteResponseDTO;
import com.semijoiaserp.entity.Cliente;
import com.semijoiaserp.exception.RecursoNaoEncontradoException;
import com.semijoiaserp.mapper.ClienteMapper;
import com.semijoiaserp.repository.ClienteRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ClienteMapper clienteMapper;

    @Autowired
    private AuditLogService auditLogService;

    public ClienteResponseDTO criar(ClienteRequestDTO dto) {
        log.info("Criando novo cliente: {}", dto.getNome());

        if (dto.getCpf() != null && clienteRepository.existsByCpf(dto.getCpf())) {
            throw new RuntimeException("CPF já existe: " + dto.getCpf());
        }

        if (dto.getEmail() != null && clienteRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já existe: " + dto.getEmail());
        }

        Cliente cliente = clienteMapper.toEntity(dto);
        cliente = clienteRepository.save(cliente);

        auditLogService.registrar("INSERT", "Cliente", cliente.getId(), null,
            clienteMapper.toResponse(cliente).toString());

        log.info("Cliente criado com sucesso: {}", cliente.getId());
        return clienteMapper.toResponse(cliente);
    }

    public ClienteResponseDTO obterPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + id));
        return clienteMapper.toResponse(cliente);
    }

    public Page<ClienteResponseDTO> listar(Pageable pageable) {
        return clienteRepository.findByAtivoTrue(pageable)
            .map(clienteMapper::toResponse);
    }

    public Page<ClienteResponseDTO> buscarPorNome(String nome, Pageable pageable) {
        return clienteRepository.findByNomeContainingIgnoreCaseAndAtivoTrue(nome, pageable)
            .map(clienteMapper::toResponse);
    }

    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO dto) {
        log.info("Atualizando cliente: {}", id);

        Cliente cliente = clienteRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + id));

        String clienteAnterior = cliente.toString();

        if (dto.getCpf() != null && !cliente.getCpf().equals(dto.getCpf()) && clienteRepository.existsByCpf(dto.getCpf())) {
            throw new RuntimeException("CPF já existe: " + dto.getCpf());
        }

        if (dto.getEmail() != null && !cliente.getEmail().equals(dto.getEmail()) && clienteRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já existe: " + dto.getEmail());
        }

        cliente.setNome(dto.getNome());
        cliente.setCpf(dto.getCpf());
        cliente.setTelefone(dto.getTelefone());
        cliente.setWhatsapp(dto.getWhatsapp());
        cliente.setInstagram(dto.getInstagram());
        cliente.setEmail(dto.getEmail());
        cliente.setEndereco(dto.getEndereco());
        cliente.setCidade(dto.getCidade());
        cliente.setEstado(dto.getEstado());
        cliente.setCep(dto.getCep());
        cliente.setAtivo(dto.getAtivo());

        cliente = clienteRepository.save(cliente);

        auditLogService.registrar("UPDATE", "Cliente", cliente.getId(), clienteAnterior,
            cliente.toString());

        log.info("Cliente atualizado com sucesso: {}", id);
        return clienteMapper.toResponse(cliente);
    }

    public void deletar(Long id) {
        log.info("Deletando cliente: {}", id);

        Cliente cliente = clienteRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + id));

        cliente.setAtivo(false);
        clienteRepository.save(cliente);

        auditLogService.registrar("DELETE", "Cliente", id, cliente.toString(), null);

        log.info("Cliente deletado com sucesso: {}", id);
    }
}

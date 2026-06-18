package com.semijoiaserp.mapper;

import com.semijoiaserp.dto.request.ClienteRequestDTO;
import com.semijoiaserp.dto.response.ClienteResponseDTO;
import com.semijoiaserp.entity.Cliente;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    ClienteResponseDTO toResponse(Cliente cliente);

    Cliente toEntity(ClienteRequestDTO dto);
}

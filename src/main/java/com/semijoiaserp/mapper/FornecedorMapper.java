package com.semijoiaserp.mapper;

import com.semijoiaserp.dto.request.FornecedorRequestDTO;
import com.semijoiaserp.dto.response.FornecedorResponseDTO;
import com.semijoiaserp.entity.Fornecedor;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FornecedorMapper {

    FornecedorResponseDTO toResponse(Fornecedor fornecedor);

    Fornecedor toEntity(FornecedorRequestDTO dto);
}

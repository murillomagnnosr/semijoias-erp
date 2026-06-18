package com.semijoiaserp.mapper;

import com.semijoiaserp.dto.request.CategoriaRequestDTO;
import com.semijoiaserp.dto.response.CategoriaResponseDTO;
import com.semijoiaserp.entity.Categoria;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {

    CategoriaResponseDTO toResponse(Categoria categoria);

    Categoria toEntity(CategoriaRequestDTO dto);
}

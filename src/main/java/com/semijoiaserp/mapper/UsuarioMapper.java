package com.semijoiaserp.mapper;

import com.semijoiaserp.dto.request.UsuarioRequestDTO;
import com.semijoiaserp.dto.response.UsuarioResponseDTO;
import com.semijoiaserp.entity.Usuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioResponseDTO toResponse(Usuario usuario);

    Usuario toEntity(UsuarioRequestDTO dto);
}

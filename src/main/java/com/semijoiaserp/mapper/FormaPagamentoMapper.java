package com.semijoiaserp.mapper;

import com.semijoiaserp.dto.request.FormaPagamentoRequestDTO;
import com.semijoiaserp.dto.response.FormaPagamentoResponseDTO;
import com.semijoiaserp.entity.FormaPagamento;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FormaPagamentoMapper {

    FormaPagamentoResponseDTO toResponse(FormaPagamento entity);

    FormaPagamento toEntity(FormaPagamentoRequestDTO dto);
}

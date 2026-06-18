package com.semijoiaserp.mapper;

import com.semijoiaserp.dto.request.VendaRequestDTO;
import com.semijoiaserp.dto.response.VendaResponseDTO;
import com.semijoiaserp.entity.Venda;
import com.semijoiaserp.entity.VendaItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ClienteMapper.class, ProdutoMapper.class})
public interface VendaMapper {

    @Mapping(source = "cliente", target = "cliente")
    VendaResponseDTO toResponse(Venda venda);

    Venda toEntity(VendaRequestDTO dto);

    @Mapping(source = "produto", target = "produto")
    @Mapping(target = "subtotal", expression = "java(item.calcularSubtotal())")
    VendaResponseDTO.VendaItemResponseDTO itemToResponse(VendaItem item);
}

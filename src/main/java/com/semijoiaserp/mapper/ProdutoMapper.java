package com.semijoiaserp.mapper;

import com.semijoiaserp.dto.request.ProdutoRequestDTO;
import com.semijoiaserp.dto.response.ProdutoResponseDTO;
import com.semijoiaserp.entity.Produto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CategoriaMapper.class, FornecedorMapper.class})
public interface ProdutoMapper {

    @Mapping(source = "categoria", target = "categoria")
    @Mapping(source = "fornecedor", target = "fornecedor")
    @Mapping(target = "lucroUnitario", expression = "java(produto.calcularLucroUnitario())")
    ProdutoResponseDTO toResponse(Produto produto);

    Produto toEntity(ProdutoRequestDTO dto);
}

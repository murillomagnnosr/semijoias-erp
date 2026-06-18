package com.semijoiaserp.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FornecedorRequestDTO {

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 3, max = 200)
    private String nome;

    @Size(min = 14, max = 14)
    private String cnpj;

    @Size(max = 20)
    private String telefone;

    @Email(message = "Email inválido")
    private String email;

    @Size(max = 500)
    private String endereco;

    @Size(max = 100)
    private String cidade;

    @Size(max = 50)
    private String estado;

    @Size(min = 8, max = 8)
    private String cep;

    private Boolean ativo = true;
}

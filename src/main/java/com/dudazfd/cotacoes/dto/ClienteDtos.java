package com.dudazfd.cotacoes.dto;

import com.dudazfd.cotacoes.domain.Cliente;
import com.dudazfd.cotacoes.domain.Cnpj;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ClienteDtos {

    private ClienteDtos() {
    }

    public record ClienteRequest(
            @NotBlank @Size(max = 150) String razaoSocial,
            @NotBlank String cnpj,
            @NotBlank @Email @Size(max = 120) String email) {
    }

    public record ClienteResponse(Long id, String razaoSocial, String cnpj, String email) {

        public static ClienteResponse de(Cliente c) {
            return new ClienteResponse(c.getId(), c.getRazaoSocial(), Cnpj.formatar(c.getCnpj()),
                    c.getEmail());
        }
    }
}

package com.dudazfd.cotacoes.dto;

import com.dudazfd.cotacoes.domain.Categoria;
import com.dudazfd.cotacoes.domain.Produto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class ProdutoDtos {

    private ProdutoDtos() {
    }

    public record ProdutoRequest(
            @NotBlank @Size(max = 40) String sku,
            @NotBlank @Size(max = 150) String nome,
            @NotBlank @Size(max = 60) String fabricante,
            @NotNull Categoria categoria,
            @NotNull @DecimalMin(value = "0.01") @Digits(integer = 13, fraction = 2) BigDecimal precoCusto) {
    }

    public record ProdutoResponse(
            Long id, String sku, String nome, String fabricante, Categoria categoria,
            BigDecimal precoCusto, boolean ativo) {

        public static ProdutoResponse de(Produto p) {
            return new ProdutoResponse(p.getId(), p.getSku(), p.getNome(), p.getFabricante(),
                    p.getCategoria(), p.getPrecoCusto(), p.isAtivo());
        }
    }
}

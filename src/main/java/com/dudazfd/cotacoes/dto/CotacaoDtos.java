package com.dudazfd.cotacoes.dto;

import com.dudazfd.cotacoes.domain.CalculadoraCotacao;
import com.dudazfd.cotacoes.domain.Cotacao;
import com.dudazfd.cotacoes.domain.ItemCotacao;
import com.dudazfd.cotacoes.domain.StatusCotacao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class CotacaoDtos {

    private CotacaoDtos() {
    }

    public record ItemRequest(@NotNull Long produtoId, @NotNull @Min(1) Integer quantidade) {
    }

    public record CotacaoRequest(
            @NotNull Long clienteId,
            @NotNull @DecimalMin("0") @DecimalMax("500") BigDecimal margemPercentual,
            @NotNull @DecimalMin("0") @DecimalMax("99.99") BigDecimal descontoPercentual,
            @NotNull @Future LocalDate validade,
            @NotEmpty List<@Valid ItemRequest> itens) {
    }

    public record StatusRequest(@NotNull StatusCotacao status) {
    }

    public record ItemResponse(
            Long produtoId, String sku, String nome, int quantidade,
            BigDecimal custoUnitario, BigDecimal precoUnitarioVenda, BigDecimal totalLinha) {

        static ItemResponse de(ItemCotacao item, BigDecimal margem) {
            CalculadoraCotacao.LinhaCalculada calc = CalculadoraCotacao.calcularLinha(item.comoLinha(), margem);
            return new ItemResponse(item.getProduto().getId(), item.getProduto().getSku(),
                    item.getProduto().getNome(), item.getQuantidade(), item.getCustoUnitario(),
                    calc.precoUnitarioVenda(), calc.totalLinha());
        }
    }

    public record CotacaoResponse(
            Long id,
            Long clienteId,
            String cliente,
            StatusCotacao status,
            BigDecimal margemPercentual,
            BigDecimal descontoPercentual,
            LocalDate validade,
            LocalDateTime criadaEm,
            List<ItemResponse> itens,
            CalculadoraCotacao.Resumo resumo) {

        public static CotacaoResponse de(Cotacao c) {
            List<ItemResponse> itens = c.getItens().stream()
                    .map(i -> ItemResponse.de(i, c.getMargemPercentual()))
                    .toList();
            return new CotacaoResponse(c.getId(), c.getCliente().getId(), c.getCliente().getRazaoSocial(),
                    c.getStatus(), c.getMargemPercentual(), c.getDescontoPercentual(), c.getValidade(),
                    c.getCriadaEm(), itens, c.calcularResumo());
        }
    }
}

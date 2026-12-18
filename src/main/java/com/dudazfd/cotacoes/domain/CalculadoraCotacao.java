package com.dudazfd.cotacoes.domain;

import com.dudazfd.cotacoes.exception.RegraNegocioException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Regras de preço de uma cotação. Classe sem dependência do Spring,
 * para ser testada de forma isolada.
 *
 * <ul>
 *   <li>Preço de venda unitário = custo x (1 + margem%)</li>
 *   <li>Subtotal = soma de (preço de venda x quantidade)</li>
 *   <li>Desconto = subtotal x desconto%</li>
 *   <li>Total = subtotal - desconto</li>
 *   <li>Lucro bruto = total - custo total. Não pode ser negativo.</li>
 * </ul>
 */
public final class CalculadoraCotacao {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);
    private static final int ESCALA = 2;
    private static final RoundingMode ARREDONDAMENTO = RoundingMode.HALF_EVEN;

    private CalculadoraCotacao() {
    }

    public record Linha(BigDecimal custoUnitario, int quantidade) {
    }

    public record LinhaCalculada(BigDecimal precoUnitarioVenda, BigDecimal totalLinha) {
    }

    public record Resumo(
            BigDecimal custoTotal,
            BigDecimal subtotal,
            BigDecimal valorDesconto,
            BigDecimal total,
            BigDecimal lucroBruto,
            BigDecimal margemEfetivaPercentual) {
    }

    public static LinhaCalculada calcularLinha(Linha linha, BigDecimal margemPercentual) {
        validarPercentual(margemPercentual, "margem");
        if (linha.quantidade() <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero");
        }
        BigDecimal fator = BigDecimal.ONE.add(margemPercentual.divide(CEM));
        BigDecimal preco = linha.custoUnitario().multiply(fator).setScale(ESCALA, ARREDONDAMENTO);
        BigDecimal total = preco.multiply(BigDecimal.valueOf(linha.quantidade()))
                .setScale(ESCALA, ARREDONDAMENTO);
        return new LinhaCalculada(preco, total);
    }

    public static Resumo calcular(List<Linha> linhas, BigDecimal margemPercentual,
                                  BigDecimal descontoPercentual) {
        validarPercentual(descontoPercentual, "desconto");
        if (descontoPercentual.compareTo(CEM) >= 0) {
            throw new RegraNegocioException("O desconto deve ser menor que 100%");
        }
        if (linhas.isEmpty()) {
            throw new RegraNegocioException("A cotação precisa ter pelo menos um item");
        }

        BigDecimal custoTotal = BigDecimal.ZERO;
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Linha linha : linhas) {
            LinhaCalculada calc = calcularLinha(linha, margemPercentual);
            custoTotal = custoTotal.add(linha.custoUnitario()
                    .multiply(BigDecimal.valueOf(linha.quantidade())));
            subtotal = subtotal.add(calc.totalLinha());
        }
        custoTotal = custoTotal.setScale(ESCALA, ARREDONDAMENTO);

        BigDecimal desconto = subtotal.multiply(descontoPercentual)
                .divide(CEM, ESCALA, ARREDONDAMENTO);
        BigDecimal total = subtotal.subtract(desconto);
        BigDecimal lucro = total.subtract(custoTotal);

        if (lucro.signum() < 0) {
            throw new RegraNegocioException(
                    "O desconto de " + descontoPercentual.stripTrailingZeros().toPlainString()
                            + "% deixa a cotação abaixo do custo (prejuízo de R$ "
                            + lucro.negate().toPlainString() + ")");
        }

        BigDecimal margemEfetiva = total.signum() == 0
                ? BigDecimal.ZERO
                : lucro.multiply(CEM).divide(total, ESCALA, ARREDONDAMENTO);

        return new Resumo(custoTotal, subtotal, desconto, total, lucro, margemEfetiva);
    }

    private static void validarPercentual(BigDecimal valor, String nome) {
        if (valor == null || valor.signum() < 0) {
            throw new RegraNegocioException("O percentual de " + nome + " não pode ser negativo");
        }
    }
}

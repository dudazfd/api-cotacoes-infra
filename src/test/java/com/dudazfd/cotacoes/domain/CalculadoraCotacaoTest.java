package com.dudazfd.cotacoes.domain;

import com.dudazfd.cotacoes.domain.CalculadoraCotacao.Linha;
import com.dudazfd.cotacoes.domain.CalculadoraCotacao.Resumo;
import com.dudazfd.cotacoes.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalculadoraCotacaoTest {

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void calculaPrecoDeVendaComMargem() {
        var linha = CalculadoraCotacao.calcularLinha(new Linha(bd("1000.00"), 3), bd("20"));
        assertThat(linha.precoUnitarioVenda()).isEqualByComparingTo("1200.00");
        assertThat(linha.totalLinha()).isEqualByComparingTo("3600.00");
    }

    @Test
    void calculaResumoComDesconto() {
        Resumo r = CalculadoraCotacao.calcular(
                List.of(new Linha(bd("1000.00"), 2), new Linha(bd("500.00"), 1)),
                bd("20"), bd("10"));

        assertThat(r.custoTotal()).isEqualByComparingTo("2500.00");
        assertThat(r.subtotal()).isEqualByComparingTo("3000.00");
        assertThat(r.valorDesconto()).isEqualByComparingTo("300.00");
        assertThat(r.total()).isEqualByComparingTo("2700.00");
        assertThat(r.lucroBruto()).isEqualByComparingTo("200.00");
        assertThat(r.margemEfetivaPercentual()).isEqualByComparingTo("7.41");
    }

    @Test
    void semDescontoTotalIgualAoSubtotal() {
        Resumo r = CalculadoraCotacao.calcular(List.of(new Linha(bd("100.00"), 1)), bd("15"), BigDecimal.ZERO);
        assertThat(r.total()).isEqualByComparingTo(r.subtotal());
    }

    @Test
    void bloqueiaDescontoQueGeraPrejuizo() {
        assertThatThrownBy(() -> CalculadoraCotacao.calcular(
                List.of(new Linha(bd("1000.00"), 1)), bd("10"), bd("15")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("abaixo do custo");
    }

    @Test
    void bloqueiaCotacaoSemItens() {
        assertThatThrownBy(() -> CalculadoraCotacao.calcular(List.of(), bd("10"), bd("0")))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void bloqueiaPercentualNegativo() {
        assertThatThrownBy(() -> CalculadoraCotacao.calcular(
                List.of(new Linha(bd("10"), 1)), bd("-1"), bd("0")))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void bloqueiaQuantidadeZero() {
        assertThatThrownBy(() -> CalculadoraCotacao.calcularLinha(new Linha(bd("10"), 0), bd("10")))
                .isInstanceOf(RegraNegocioException.class);
    }
}

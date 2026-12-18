package com.dudazfd.cotacoes.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CnpjTest {

    @ParameterizedTest
    @ValueSource(strings = {"11.222.333/0001-81", "11222333000181", "12345678000195"})
    void aceitaCnpjValido(String cnpj) {
        assertThat(Cnpj.valido(cnpj)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"11.222.333/0001-82", "00000000000000", "123", ""})
    void rejeitaCnpjInvalido(String cnpj) {
        assertThat(Cnpj.valido(cnpj)).isFalse();
    }

    @Test
    void rejeitaNulo() {
        assertThat(Cnpj.valido(null)).isFalse();
    }

    @Test
    void formata() {
        assertThat(Cnpj.formatar("12345678000195")).isEqualTo("12.345.678/0001-95");
    }
}

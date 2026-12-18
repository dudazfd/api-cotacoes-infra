package com.dudazfd.cotacoes.domain;

import org.junit.jupiter.api.Test;

import static com.dudazfd.cotacoes.domain.StatusCotacao.APROVADA;
import static com.dudazfd.cotacoes.domain.StatusCotacao.CANCELADA;
import static com.dudazfd.cotacoes.domain.StatusCotacao.ENVIADA;
import static com.dudazfd.cotacoes.domain.StatusCotacao.RASCUNHO;
import static com.dudazfd.cotacoes.domain.StatusCotacao.RECUSADA;
import static org.assertj.core.api.Assertions.assertThat;

class StatusCotacaoTest {

    @Test
    void fluxoPrincipal() {
        assertThat(RASCUNHO.podeMudarPara(ENVIADA)).isTrue();
        assertThat(ENVIADA.podeMudarPara(APROVADA)).isTrue();
        assertThat(ENVIADA.podeMudarPara(RECUSADA)).isTrue();
    }

    @Test
    void naoPulaEtapas() {
        assertThat(RASCUNHO.podeMudarPara(APROVADA)).isFalse();
    }

    @Test
    void statusFinaisNaoMudam() {
        for (StatusCotacao finalizado : new StatusCotacao[]{APROVADA, RECUSADA, CANCELADA}) {
            assertThat(finalizado.proximosPermitidos()).isEmpty();
        }
    }
}

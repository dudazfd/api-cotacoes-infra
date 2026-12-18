package com.dudazfd.cotacoes.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Ciclo de vida de uma cotação:
 * RASCUNHO -> ENVIADA -> APROVADA | RECUSADA
 * RASCUNHO | ENVIADA -> CANCELADA
 */
public enum StatusCotacao {
    RASCUNHO,
    ENVIADA,
    APROVADA,
    RECUSADA,
    CANCELADA;

    public Set<StatusCotacao> proximosPermitidos() {
        return switch (this) {
            case RASCUNHO -> EnumSet.of(ENVIADA, CANCELADA);
            case ENVIADA -> EnumSet.of(APROVADA, RECUSADA, CANCELADA);
            case APROVADA, RECUSADA, CANCELADA -> EnumSet.noneOf(StatusCotacao.class);
        };
    }

    public boolean podeMudarPara(StatusCotacao novo) {
        return proximosPermitidos().contains(novo);
    }
}

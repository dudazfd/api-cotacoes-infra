package com.dudazfd.cotacoes.exception;

/** Violação de uma regra de negócio. Vira HTTP 422. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}

package com.equipamento.ms_equipamento.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exceção customizada para quando uma bicicleta não é encontrada.
 * A anotação @ResponseStatus(HttpStatus.NOT_FOUND) diz ao Spring
 * para automaticamente retornar um erro 404 quando esta exceção é lançada.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class BicicletaException extends RuntimeException {
    public BicicletaException(String message) {
        super(message);
    }
}
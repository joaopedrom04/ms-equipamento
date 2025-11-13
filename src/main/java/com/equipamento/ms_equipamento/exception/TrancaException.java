package com.equipamento.ms_equipamento.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exceção customizada para quando uma tranca não é encontrada (Erro 404).
 * (UC13)
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class TrancaException extends RuntimeException {
    public TrancaException(String message) {
        super(message);
    }
}
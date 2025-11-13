package com.equipamento.ms_equipamento.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exceção customizada para quando um totem não é encontrado (Erro 404).
 * (UC14)
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class TotemException extends RuntimeException {
    public TotemException(String message) {
        super(message);
    }
}
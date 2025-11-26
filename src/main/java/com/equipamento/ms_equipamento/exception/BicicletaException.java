package com.equipamento.ms_equipamento.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(HttpStatus.NOT_FOUND)
public class BicicletaException extends RuntimeException {
    public BicicletaException(String message) {
        super(message);
    }
}
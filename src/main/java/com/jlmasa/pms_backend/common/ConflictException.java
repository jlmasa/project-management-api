package com.jlmasa.pms_backend.common;

import org.springframework.http.HttpStatus;

public class ConflictException extends BusinessException {
    public ConflictException(String errorCode, String message){
        super(errorCode, HttpStatus.CONFLICT, message);
    }
}

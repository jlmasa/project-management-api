package com.jlmasa.pms_backend.assignment.service;

import com.jlmasa.pms_backend.common.ConflictException;

public class InvalidTimerOperationException extends ConflictException {

    public InvalidTimerOperationException(String message){
        super("INVALID_TIMER_OPERATION", message);
    }
}
package com.mediqueue.common.exception;

import java.util.HashMap;
import java.util.Map;

import lombok.Getter;

@Getter
public class ValidationException extends BusinessException {

    private final Map<String, String> errors;

    public ValidationException(String message) {
        super(ErrorCode.VALIDATION_ERROR, message);
        this.errors = new HashMap<>();
    }

    public ValidationException(Map<String, String> errors) {
        super(ErrorCode.VALIDATION_ERROR);
        this.errors = errors;
    }

    public ValidationException(String field, String message) {
        super(ErrorCode.VALIDATION_ERROR, message);
        this.errors = new HashMap<>();
        this.errors.put(field, message);
    }

}

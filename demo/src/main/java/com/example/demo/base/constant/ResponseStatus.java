package com.example.demo.base.constant;

import lombok.Getter;

@Getter
public enum ResponseStatus {

    OK(200, "OK"),
    BAD_REQUEST(400, "Bad Request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    SYSTEM_ERROR(500, "System Error");


    private final Integer code;
    private final String message;
    ResponseStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

}

package com.example.demo.base;

import cn.hutool.core.util.StrUtil;
import com.example.demo.base.constant.ResponseStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;


@EqualsAndHashCode(callSuper = true)
public class BaseException extends RuntimeException {
    @Getter
    private Integer code;
    private final String message;
    @Getter
    private Object details;

    public BaseException(ResponseStatus responseStatus, Object details) {
        super(responseStatus.getMessage());
        if (details instanceof BaseException) {
            this.code = responseStatus.getCode();
            this.message = responseStatus.getMessage();
            this.details = details;
        }else {
            this.code = responseStatus.getCode();
            this.message = responseStatus.getMessage();
            this.details = details;
        }

    }

    public BaseException(Integer code, String message, Object details) {
        super(message);
        this.code = code;
        this.message = message;
        this.details = details;
    }

    @Override
    public String toString() {
        return StrUtil.format("[{}]: code:{}, message:{}, details:{}",
                this.getClass().getSimpleName(),  code, message, details);
    }
    @Override
    public String getMessage() {
        return toString();
    }

}
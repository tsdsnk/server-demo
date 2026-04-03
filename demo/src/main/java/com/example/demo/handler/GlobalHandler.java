package com.example.demo.handler;

import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.exception.JsonException;
import com.example.demo.vo.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice
@Slf4j
public class GlobalHandler {

    @ExceptionHandler(JsonException.class)
    @ResponseBody
    public Response jsonExceptionHandler(JsonException exception){
        log.error(exception.toString());
        return Response.ofException(exception);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    public Response methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException exception){
        BindingResult bindingResult = exception.getBindingResult();
        StringBuilder sb = new StringBuilder();
        sb.append("参数格式错误:");
        if (bindingResult.hasErrors()){
            for (ObjectError error : bindingResult.getAllErrors()){
                sb.append(error.getDefaultMessage()).append(";");
            }
        }else {
            sb.append("暂无详细信息");
        }
        String message = sb.toString();
        log.error(message);
        return Response.ofException(new JsonException(ResponseStatus.BAD_REQUEST, message));
    }

}

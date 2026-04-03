package com.example.demo.vo.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class LoginRequest {
    @NotBlank(message = "用户名不能为空") @Size(min = 1, max = 32) @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字、下划线")
    private String userAccountName;
    @NotBlank(message = "密码不能为空") @Size(min = 1, max = 32) @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "密码只能包含字母、数字、下划线")
    private String userPassword;

    private Boolean rememberMe = false;

}

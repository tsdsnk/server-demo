package com.example.demo.vo.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class UpdateAccountRequest {

    @Size(min = 1, max = 32, message = "显示名称最小为1字符，最大为32字符")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "密码只能包含字母、数字、下划线")
    private String userPassword;

    @Size(min = 1, max = 32, message = "显示名称最小为1字符，最大为32字符")
    private String displayName;
}

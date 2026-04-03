package com.example.demo.vo;

import com.example.demo.base.constant.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAccount {
    @NotBlank @Size(min = 1, max = 32)  @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字、下划线")
    private String userAccountName;
    @NotBlank @Size(min = 1, max = 32) @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "密码只能包含字母、数字、下划线")
    private String userPassword;
    private Role role;
    @NotBlank @Size(min = 1, max = 32)
    private String displayName;
}

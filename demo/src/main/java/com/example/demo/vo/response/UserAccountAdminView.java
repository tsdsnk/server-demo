package com.example.demo.vo.response;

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
public class UserAccountAdminView {
    private String userAccountName;
    private Role role;
    private String displayName;
}


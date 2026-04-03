package com.example.demo.vo.response;

import com.example.demo.base.constant.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Login {
    String jwt;
    String displayName;
    Role role;
}

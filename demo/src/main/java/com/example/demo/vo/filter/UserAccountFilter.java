package com.example.demo.vo.filter;

import com.example.demo.base.constant.Role;
import lombok.Data;

@Data
public class UserAccountFilter {
    private String accountName;
    private String name;
    private Role role;
}

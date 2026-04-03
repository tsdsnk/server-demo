package com.example.demo.vo.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Jwt {
    private String userAccountName;
    private String jwt;
    private Date expireTime;
}

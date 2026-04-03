package com.example.demo.dao.impl.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.demo.vo.security.Jwt;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_jwt")
public class JwtEntity {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String userAccountName;
    private String jwt;
    private Date expireTime;

    public JwtEntity(String accountName, String jwt, Date expireTime) {
        this.userAccountName = accountName;
        this.jwt = jwt;
        this.expireTime = expireTime;
    }

    public Jwt toJwt() {
        return new Jwt(userAccountName, jwt, expireTime);
    }
}
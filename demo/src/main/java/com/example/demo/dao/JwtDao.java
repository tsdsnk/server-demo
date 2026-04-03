package com.example.demo.dao;

import com.example.demo.base.BaseException;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.security.Jwt;
import com.example.demo.vo.security.UserPrincipal;

import java.util.Date;

public interface JwtDao {
    void saveJwt(String userAccountName, String jwt, Date expireTime) throws BaseException;
    Jwt getJwt(String userAccountName) throws BaseException;
    void deleteJwt(String userAccountName) throws BaseException;
}

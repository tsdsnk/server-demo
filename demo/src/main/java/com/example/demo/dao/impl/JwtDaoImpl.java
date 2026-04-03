package com.example.demo.dao.impl;

import com.example.demo.base.BaseException;
import com.example.demo.dao.JwtDao;
import com.example.demo.dao.impl.entity.JwtEntity;
import com.example.demo.dao.impl.mapper.JwtMapper;
import com.example.demo.vo.security.Jwt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtDaoImpl implements JwtDao {
    @Autowired
    JwtMapper jwtMapper;

    @Override
    public void saveJwt(String userAccountName, String jwt, Date expireTime) throws BaseException {
        JwtEntity jwtEntity = jwtMapper.selectByUserAccountName(userAccountName);
        if (jwtEntity == null) {
            jwtEntity = new JwtEntity(userAccountName, jwt, expireTime);
            jwtMapper.insert(jwtEntity);
        }else {
            jwtMapper.updateByUserAccountName(userAccountName, jwt, expireTime);
        }
    }

    @Override
    public Jwt getJwt(String userAccountName) throws BaseException {
        return jwtMapper.selectByUserAccountName(userAccountName).toJwt();
    }

    @Override
    public void deleteJwt(String userAccountName) throws BaseException {
        jwtMapper.deleteByUserAccountName(userAccountName);
    }
}

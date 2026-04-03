package com.example.demo.dao.impl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.dao.impl.entity.JwtEntity;
import org.apache.ibatis.annotations.*;

import java.util.Date;

@Mapper
public interface JwtMapper extends BaseMapper<JwtEntity> {

    @Select("select * from t_jwt where user_account_name = #{userAccountName}")
    JwtEntity selectByUserAccountName(@Param("userAccountName") String userAccountName);


    @Update("update t_jwt set jwt=#{jwt}, expire_time=#{expireTime} where user_account_name=#{userAccountName}")
    void updateByUserAccountName(@Param("userAccountName") String userAccountName, @Param("jwt") String jwt, @Param("expireTime") Date expireTime);


    @Delete("delete from t_jwt where user_account_name = #{userAccountName}")
    void deleteByUserAccountName(@Param("userAccountName") String userAccountName);
}
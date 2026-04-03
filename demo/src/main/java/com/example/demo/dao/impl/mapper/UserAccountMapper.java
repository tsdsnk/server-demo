package com.example.demo.dao.impl.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.example.demo.dao.impl.entity.UserAccountEntity;
import com.example.demo.vo.UserAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.security.core.parameters.P;

import java.util.List;

@Mapper
public interface UserAccountMapper extends BaseMapper<UserAccountEntity> {
    @Select("select * from t_user_account where user_account_name = #{userAccountName}")
    UserAccountEntity selectByUserAccountName(@Param("userAccountName") String userAccountName);

    List<UserAccountEntity> selectList(@Param(Constants.WRAPPER) LambdaQueryWrapper<UserAccountEntity> queryWrapper);

    @Update("update t_user_account set display_name = #{displayName} where user_account_name = #{userAccountName}")
    void updateDisplayName(@Param("userAccountName") String userAccountName, @Param("displayName") String displayName);

    @Update("update t_user_account set user_password = #{userPassword} where user_account_name = #{userAccountName}")
    void updatePassword(@Param("userAccountName") String userAccountName, @Param("userPassword") String userPassword);

    @Update("update t_user_account set user_password = #{userPassword}, display_name=#{displayName} where user_account_name = #{userAccountName}")
    void updateAccount(@Param("userAccountName") String userAccountName, @Param("userPassword") String userPassword, @Param("displayName") String displayName);

    @Select("select * from t_user_account u where u.user_account_name in (" +
            "select a.user_account_name from t_application a where " +
            "a.ip = #{ip} and a.host_account_name = #{hostAccountName} and a.status = #{status}" +
            ")")
    UserAccountEntity selectUserByHostAccount(String ip, String hostAccountName, Integer status);
}

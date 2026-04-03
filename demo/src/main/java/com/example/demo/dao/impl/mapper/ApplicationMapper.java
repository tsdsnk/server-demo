package com.example.demo.dao.impl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.dao.impl.entity.ApplicationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ApplicationMapper extends BaseMapper<ApplicationEntity> {
    @Update("update t_application set status = #{status} where user_account_name = #{userAccountName} and ip = #{ip}")
    void updateStatus(@Param("userAccountName") String userAccountName, @Param("ip") String ip, @Param("status") int status);

    @Update("update t_application set status = #{status}, host_account_name = #{hostAccountName}, host_assword = #{hostPassword} where user_account_name = #{userAccountName} and ip = #{ip}")
    void updateApplication(@Param("userAccountName") String userAccountName, @Param("ip") String ip, @Param("status") Integer status, @Param("hostAccountName") String hostAccountName, @Param("hostPassword") String hostPassword);


    @Select("select count(*) from t_application where ip=#{ip} and status=#{status}")
    Integer cntApplicationOfHost(@Param("ip") String ip, @Param("status") Integer status);

    @Select("select count(*) from t_application where user_account_name=#{userAccountName} and status=#{status}")
    Integer cntApplicationOfUser(@Param("userAccountName") String userAccountName, @Param("status") Integer status);

}

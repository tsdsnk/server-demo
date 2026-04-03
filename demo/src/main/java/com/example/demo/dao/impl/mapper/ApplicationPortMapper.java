package com.example.demo.dao.impl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.dao.impl.entity.ApplicationPortEntity;
import com.example.demo.vo.ApplicationDockerPortMapping;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ApplicationPortMapper extends BaseMapper<ApplicationPortEntity> {
    @Select("select * from t_application_port where application_id = #{applicationId}")
    List<ApplicationPortEntity> findEntityByApplicationId(@Param("applicationId") String applicationId);


    @Select("select * from t_application_port where application_id = #{applicationId}")
    @Results({
            @Result(column = "port_in_docker", property = "inPort"),
            @Result(column = "port_out_docker", property = "outPort")
    })
    List<ApplicationDockerPortMapping> findByApplicationId(@Param("applicationId") String applicationId);
}

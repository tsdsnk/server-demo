package com.example.demo.dao.impl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.vo.response.HostUserView;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.type.EnumOrdinalTypeHandler;

import java.util.List;

@Mapper
public interface HostInUserViewMapper extends BaseMapper<HostUserView> {

    @Select("select h.ip, h.display_name, h.gpu_type, h.gpu_memory, h.gpu_number, h.disk_memory, h.cuda_version, h.description, " +
            "a.application_id ,a.status, a.host_account_name, a.host_password, " +
            "a2.user_number " +
            "from t_host h " +
            "left join (select * from t_application where user_account_name = #{userAccountName}) as a on a.ip = h.ip " +
            "left join (select ip, count(*) as user_number from t_application as app2 where status = 1 group by ip) as a2 on a.ip = a2.ip")

    @Results({
            @Result(property = "ip", column = "ip"),
            @Result(property = "displayName", column = "display_name"),
            @Result(property = "gpuType", column = "gpu_type"),
            @Result(property = "gpuMemory", column = "gpu_memory"),
            @Result(property = "gpuNumber", column = "gpu_number"),
            @Result(property = "diskMemory", column = "disk_memory"),
            @Result(property = "cudaVersion", column = "cuda_version"),
            @Result(property = "description", column = "description"),
            @Result(property = "status", column = "status"),
            @Result(property = "hostAccountName", column = "host_account_name"),
            @Result(property = "hostPassword", column = "host_password"),
            @Result(property = "numberOfUsers", column = "user_number"),
            @Result(property = "ports", column = "application_id",
                    many = @Many(select = "com.example.demo.dao.impl.mapper.ApplicationPortMapper.findByApplicationId"))
    })
    List<HostUserView> selectAllHosts(@Param("userAccountName") String userAccountName);


}

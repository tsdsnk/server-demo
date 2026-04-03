package com.example.demo.dao.impl.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.example.demo.dao.impl.entity.HostEntity;
import com.example.demo.vo.Host;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface HostMapper extends BaseMapper<HostEntity> {

    @Update("update t_host set display_name=#{displayName}, gpu_type=#{gpuType}, gpu_memory=#{gpuMemory}, gpu_number=#{gpuNumber}, disk_memory=#{diskMemory}, cuda_version=#{cudaVersion}, description=#{description} where ip = #{ip}")
    void updateHostInfo(@Param("ip") String ip, @Param("displayName") String displayName,
                        @Param("gpuType") String gpuType, @Param("gpuMemory") Integer gpuMemory, @Param("gpuNumber") Integer gpuNumber, @Param("diskMemory") Integer diskMemory, @Param("cudaVersion") String cudaVersion,
                        @Param("description") String description);

    @Update("update t_host set admin_host_account_port=#{port}, admin_host_account_name=#{accountName}, admin_host_password=#{password} where ip=#{ip}")
    void updateHostAdminAccount(@Param("ip") String ip, @Param("port") Integer port, @Param("accountName") String accountName, @Param("password") String password);

    @Update("update t_host set display_name=#{displayName}, gpu_type=#{gpuType}, gpu_memory=#{gpuMemory}, gpu_number=#{gpuNumber}, disk_memory=#{diskMemory}, cuda_version=#{cudaVersion}, description=#{description}, admin_host_account_port=#{port}, admin_host_account_name=#{accountName}, admin_host_password=#{password} where ip=#{ip}")
    void updateHost(@Param("ip") String ip, @Param("displayName") String displayName,
                    @Param("gpuType") String gpuType, @Param("gpuMemory") Integer gpuMemory, @Param("gpuNumber") Integer gpuNumber, @Param("diskMemory") Integer diskMemory, @Param("cudaVersion") String cudaVersion,
                    @Param("description") String description, @Param("port") Integer port, @Param("accountName") String accountName, @Param("password") String password);


    List<HostEntity> selectList(@Param(Constants.WRAPPER) LambdaQueryWrapper<HostEntity> queryWrapper);

    @Select("select * from t_host where ip = #{ip}")
    HostEntity selectByIp(String ip);

}

package com.example.demo.dao.impl.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.exception.JsonException;
import com.example.demo.vo.Host;
import com.example.demo.vo.HostAdminAccount;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_host")
public class HostEntity {
    @TableId(type = IdType.INPUT)
    String ip;

    String displayName;
    String gpuType;
    Integer gpuMemory;
    Integer gpuNumber;
    Integer diskMemory;
    String cudaVersion;
    String description;
    Integer adminHostAccountPort;
    String adminHostAccountName;
    String adminHostPassword;

    public HostEntity(Host host, HostAdminAccount hostAdminAccount) {
        ip = host.getIp();
        displayName = host.getDisplayName();
        gpuType = host.getGpuType();
        gpuMemory = host.getGpuMemory();
        gpuNumber = host.getGpuNumber();
        diskMemory = host.getDiskMemory();
        cudaVersion = host.getCudaVersion();
        description = host.getDescription();
        adminHostAccountPort = hostAdminAccount.getPort();
        adminHostAccountName = hostAdminAccount.getAdminHostAccountName();
        adminHostPassword = hostAdminAccount.getAdminHostPassword();
    }

    public Host toHost(){
        return new Host(ip, displayName, gpuType, gpuMemory, gpuNumber, diskMemory, cudaVersion, description);
    }

    public HostAdminAccount toHostAdminAccount(){
        return new HostAdminAccount(ip, adminHostAccountPort, adminHostAccountName, adminHostPassword);
    }
}

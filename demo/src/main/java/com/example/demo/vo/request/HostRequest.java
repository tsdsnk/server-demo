package com.example.demo.vo.request;

import com.example.demo.vo.Host;
import com.example.demo.vo.HostAdminAccount;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;
import org.hibernate.validator.internal.engine.ValidatorContextImpl;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HostRequest {
    @NotBlank
    @Pattern(message = "IP地址格式错误", regexp = "^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$|^(?:(?:(?:[0-9A-Fa-f]{1,4}:){7}[0-9A-Fa-f]{1,4})|(?:(?:[0-9A-Fa-f]{1,4}:){1,7}:)|(?:(?:[0-9A-Fa-f]{1,4}:){1,6}:[0-9A-Fa-f]{1,4})|(?:(?:[0-9A-Fa-f]{1,4}:){1,5}(?::[0-9A-Fa-f]{1,4}){1,2})|(?:(?:[0-9A-Fa-f]{1,4}:){1,4}(?::[0-9A-Fa-f]{1,4}){1,3})|(?:(?:[0-9A-Fa-f]{1,4}:){1,3}(?::[0-9A-Fa-f]{1,4}){1,4})|(?:(?:[0-9A-Fa-f]{1,4}:){1,2}(?::[0-9A-Fa-f]{1,4}){1,5})|(?:[0-9A-Fa-f]{1,4}:(?::[0-9A-Fa-f]{1,4}){1,6})|(?::(?::[0-9A-Fa-f]{1,4}){1,7}|:))$")
    String ip;

    @NotBlank @Size(min = 1, max = 32, message = "显示名字最小为1字符，最大为32字符")
    String displayName;

    @NotNull
    Integer diskMemory;

    @NotBlank @Size(min = 1, max = 64, message = "GPU型号最小为1字符，最大为64字符")
    String gpuType;

    @NotNull @Min(0)
    Integer gpuMemory;

    @NotNull @Min(1)
    Integer gpuNumber;

    @NotBlank @Size(min = 1, max = 16, message = "Nvidia驱动版本最小为1字符，最大为16字符")
    String cudaVersion;

    @Size(max = 512, message = "详情最多输入512字符")
    String description;

    @NotNull @Min(0) @Max(65535)
    Integer adminHostAccountPort;

    @NotBlank @Size(min = 1, max = 32, message = "服务器账户名最小为1字符，最大为32字符")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字、下划线")
    String adminHostAccountName;

    @NotBlank @Size(min = 1, max = 32, message = "服务器密码最小为1字符，最大为32字符")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "密码只能包含字母、数字、下划线")
    String adminHostPassword;

    public Host toHost(){
        return new Host(
                ip, displayName, gpuType, gpuMemory, gpuNumber, diskMemory,
                cudaVersion, description
        );
    }
    public HostAdminAccount toHostAdminAccount(){
        return new HostAdminAccount(
                ip, adminHostAccountPort, adminHostAccountName, adminHostPassword
        );
    }

}

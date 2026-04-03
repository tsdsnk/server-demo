package com.example.demo.vo.response;

import com.example.demo.base.constant.ApplicationStatus;
import com.example.demo.vo.ApplicationDockerPortMapping;
import com.example.demo.vo.Host;
import com.example.demo.vo.HostAccount;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HostUserView {

    String ip;
    String displayName;
    String gpuType;
    Integer gpuMemory;
    Integer gpuNumber;
    Integer diskMemory;
    String cudaVersion;
    String description;


    private ApplicationStatus status;
    private String hostAccountName;
    private String hostPassword;
    private List<ApplicationDockerPortMapping> ports;

    private Integer numberOfUsers;
}

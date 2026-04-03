package com.example.demo.vo;

import com.example.demo.base.constant.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Application {
    String userAccountName;
    String ip;
    String hostAccountName;
    String hostPassword;
    List<ApplicationDockerPortMapping> ports;

    ApplicationStatus applicationStatus;
    Date lastUpdate;
}

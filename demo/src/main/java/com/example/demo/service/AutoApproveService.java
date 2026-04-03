package com.example.demo.service;

import com.example.demo.base.constant.ApplicationStatus;
import com.example.demo.exception.RejectException;
import com.example.demo.exception.UnprocessableException;
import com.example.demo.service.strategy.Strategy;
import com.example.demo.vo.Application;
import com.example.demo.vo.ApplicationDockerPortMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AutoApproveService {
    @Autowired
    List<Strategy> strategies;
    @Autowired
    HostService hostService;

    public Application apply(String userAccountName, String ip, String hostAccountName, String hostPassword, List<Integer> portsInDocker) throws UnprocessableException, RejectException {
        for (Strategy strategy : strategies) {
            strategy.checkApply(userAccountName, ip, hostAccountName, hostPassword, portsInDocker);
        }
        Application application = new Application(userAccountName, ip, hostAccountName, hostPassword,
                portsInDocker.stream().map(inDocker -> new ApplicationDockerPortMapping(inDocker, null)).collect(Collectors.toList()),
                ApplicationStatus.APPROVED, null);
        return hostService.execApprove(application);
    }
}

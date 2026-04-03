package com.example.demo.service.strategy;

import com.example.demo.exception.RejectException;
import com.example.demo.exception.UnprocessableException;
import com.example.demo.service.HostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ValidParamStrategy implements Strategy {
    @Autowired
    private HostService hostService;

    @Override
    public void checkApply(String userAccountName, String ip, String hostAccountName, String hostPassword, List<Integer> portsInDocker) throws UnprocessableException, RejectException {
        for(Integer port : portsInDocker){
            if (port == 22){
                if (hostService.ifHostAccountExist(ip, hostAccountName)){
                    throw new RejectException("Host account name already exist");
                }
                return;
            }
        }
        throw new RejectException("Ports must include 22");
    }
}

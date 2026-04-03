package com.example.demo.service.strategy;

import com.example.demo.exception.RejectException;
import com.example.demo.exception.UnprocessableException;
import com.example.demo.dao.ApplicationDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ApplicationNumStrategy implements Strategy{

    @Value("${application.strategy.max-application}")
    private int maxApplicationNum;

    @Autowired
    private ApplicationDao applicationDao;

    @Override
    public void checkApply(String userAccountName, String ip, String hostAccountName, String hostPassword, List<Integer> portsInDocker) throws UnprocessableException, RejectException {
        Integer approvedCnt = applicationDao.cntUserApproved(userAccountName);
        Integer applyingCnt = applicationDao.cntUserApplying(userAccountName);
        if ((approvedCnt + applyingCnt) >= maxApplicationNum) {
            throw new RejectException("Maximum number of user application ("+ maxApplicationNum +") has been reached");
        }
    }
}

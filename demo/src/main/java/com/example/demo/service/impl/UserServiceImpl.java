package com.example.demo.service.impl;

import cn.hutool.core.util.StrUtil;
import com.example.demo.base.constant.ApplicationStatus;
import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.dao.ApplicationDao;
import com.example.demo.dao.HostDao;
import com.example.demo.dao.UserAccountDao;
import com.example.demo.exception.JsonException;
import com.example.demo.exception.RejectException;
import com.example.demo.exception.UnprocessableException;
import com.example.demo.service.UserService;
import com.example.demo.service.AutoApproveService;
import com.example.demo.service.HostService;
import com.example.demo.vo.Application;
import com.example.demo.vo.ApplicationDockerPortMapping;
import com.example.demo.vo.UserProfile;
import com.example.demo.vo.response.HostUserView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private HostDao hostDao;
    @Autowired
    private ApplicationDao applicationDao;
    @Autowired
    private UserAccountDao userAccountDao;

    @Autowired
    private AutoApproveService autoApproveService;

    @Autowired
    private HostService hostService;


    @Override
    public void updateUserAccountPassword(String userAccountName, String userPassword) {
        try {
            userAccountDao.updateUserPassword(userAccountName, userPassword);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateDisplayName(String userAccountName, String displayName) {
        try {
            userAccountDao.updateUserDisplayName(userAccountName, displayName);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateAccount(String userAccountName, String userPassword, String displayName) {
        try{
            userAccountDao.updateUserAccount(userAccountName, userPassword, displayName);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public List<HostUserView> hostInfo(String username) {
        return applicationDao.hostInUserView(username);
    }

    @Override
    public String apply(String userAccountName, String ip, String hostAccountName, String hostPassword, List<Integer> portsInDocker) {
        Application application = applicationDao.selectApplication(userAccountName, ip);
        String response;
        boolean isNewApplication = application == null;
        if (isNewApplication || application.getApplicationStatus() == ApplicationStatus.REJECTED) {
            try{
                application = autoApproveService.apply(userAccountName, ip, hostAccountName, hostPassword, portsInDocker);
                response = "success";
            } catch (RejectException e) {
                application = new Application(userAccountName, ip, hostAccountName, hostPassword,
                        portsInDocker.stream().map(inDocker -> new ApplicationDockerPortMapping(inDocker, null)).collect(Collectors.toList()),
                        ApplicationStatus.REJECTED, null);
                response = "Reject: " + e.getMessage();
            } catch (UnprocessableException e){
                application = new Application(userAccountName, ip, hostAccountName, hostPassword,
                        portsInDocker.stream().map(inDocker -> new ApplicationDockerPortMapping(inDocker, null)).collect(Collectors.toList()),
                        ApplicationStatus.APPLYING, null);
                response = "Unprocessable: " + e.getMessage();
            } finally {
                if(isNewApplication){
                    applicationDao.addApplication(application);
                }else {
                    applicationDao.updateApplication(application);
                }
            }
            return response;
        }
        return "Already Apply";
    }


    @Override
    public void revoke(String userAccountName, String ip) {
        Application application = applicationDao.selectApplication(userAccountName, ip);
        if (application == null) {
            throw new JsonException(ResponseStatus.BAD_REQUEST, StrUtil.format("No such application: <user_account_name: {}, ip: {}>", userAccountName, ip));
        }
        try{
            if (application.getApplicationStatus() == ApplicationStatus.APPROVED) {
                hostService.execRevoke(application);
            }
            applicationDao.deleteApplication(userAccountName, ip);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.SYSTEM_ERROR, e.getMessage());
        }
    }
}

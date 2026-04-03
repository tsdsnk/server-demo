package com.example.demo.service.impl;

import cn.hutool.core.util.StrUtil;
import com.example.demo.base.constant.ApplicationStatus;
import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.dao.ApplicationDao;
import com.example.demo.dao.HostDao;
import com.example.demo.dao.UserAccountDao;
import com.example.demo.exception.JsonException;
import com.example.demo.exception.UnprocessableException;
import com.example.demo.service.AdminService;
import com.example.demo.service.HostService;
import com.example.demo.vo.Application;
import com.example.demo.vo.Host;
import com.example.demo.vo.HostAdminAccount;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.filter.ApplicationFilter;
import com.example.demo.vo.filter.HostFilter;
import com.example.demo.vo.filter.UserAccountFilter;
import com.example.demo.vo.response.UserAccountAdminView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserAccountDao userAccountDao;
    @Autowired
    private ApplicationDao applicationDao;
    @Autowired
    private HostDao hostDao;
    @Autowired
    private HostService hostService;


    @Override
    public List<Application> getApplications(ApplicationFilter filter) {
        return applicationDao.selectApplications(filter);
    }

    @Override
    public void approve(String userAccountName, String ip) {
        Application application = applicationDao.selectApplication(userAccountName, ip);
        if (application == null) {
            throw new JsonException(ResponseStatus.BAD_REQUEST, StrUtil.format("No such application: <user_account_name: {}, ip: {}>", userAccountName, ip));
        }
        try{
            application.setApplicationStatus(ApplicationStatus.APPROVED);
            application = hostService.execApprove(application);
            applicationDao.updateApplication(application);
        }catch (UnprocessableException e){
            throw new JsonException(ResponseStatus.SYSTEM_ERROR, e.getMessage());
        }
    }

    @Override
    public void reject(String userAccountName, String ip) {
        Application application = applicationDao.selectApplication(userAccountName, ip);
        if (application == null) {
            throw new JsonException(ResponseStatus.BAD_REQUEST, StrUtil.format("No such application: <user_account_name: {}, ip: {}>", userAccountName, ip));
        }
        application.setApplicationStatus(ApplicationStatus.REJECTED);
        applicationDao.updateApplication(application);
    }

    @Override
    public void deleteApplication(String userAccountName, String ip) {
        Application application = applicationDao.selectApplication(userAccountName, ip);
        if (application == null) {
            throw new JsonException(ResponseStatus.BAD_REQUEST, StrUtil.format("No such application: <user_account_name: {}, ip: {}>", userAccountName, ip));
        }
        try {
            hostService.execRevoke(application);
            applicationDao.deleteApplication(application);
        }catch (UnprocessableException e){
            throw new JsonException(ResponseStatus.SYSTEM_ERROR, e.getMessage());
        }
    }

    @Override
    public List<Host> getHosts(HostFilter filter) {
        try{
            return hostDao.selectHost(filter);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.SYSTEM_ERROR, e.getMessage());
        }
    }

    @Override
    public void addHost(Host host, HostAdminAccount hostAdminAccount) {
        try{
            hostDao.addHost(host, hostAdminAccount);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void deleteHost(String ip) {
        try{
            hostDao.deleteHostAndAdminAccount(ip);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateHost(Host host, HostAdminAccount hostAdminAccount) {
        try{
            hostDao.updateHost(host, hostAdminAccount);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public List<UserAccountAdminView> getUsers(UserAccountFilter filter) {
        try {
            return userAccountDao.select(filter).stream().map(acc -> new UserAccountAdminView(acc.getUserAccountName(), acc.getRole(), acc.getDisplayName())).collect(Collectors.toList());
        }catch (Exception e){
            throw new JsonException(ResponseStatus.SYSTEM_ERROR, e.getMessage());
        }
    }

    @Override
    public void addUser(UserAccount userAccount) {
        try {
            userAccountDao.addUserAccount(userAccount);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void deleteUser(String userAccountName) {
        try {
            userAccountDao.deleteUserAccount(userAccountName);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateUser(UserAccount userAccount) {
        try {
            userAccountDao.updateUserAccount(userAccount);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }
}

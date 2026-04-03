package com.example.demo.dao;

import com.example.demo.base.BaseException;
import com.example.demo.base.constant.ApplicationStatus;
import com.example.demo.vo.Application;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.filter.ApplicationFilter;
import com.example.demo.vo.response.HostUserView;

import java.util.List;

public interface ApplicationDao {
    void addApplication(Application application) throws BaseException;
    void updateApplication(Application application) throws BaseException;
    void updateApplication(String userAccountName, String ip, ApplicationStatus status) throws BaseException;
    void deleteApplication(Application application) throws BaseException;
    void deleteApplication(String userAccountName, String ip) throws BaseException;
    List<Application> selectApplications(ApplicationFilter filter) throws BaseException;
    Application selectApplication(String accountName, String ip) throws BaseException;
    Integer cntHostUsers(String ip) throws BaseException;
    Integer cntUserApproved(String userAccountName) throws BaseException;
    Integer cntUserApplying(String userAccountName) throws BaseException;
    List<HostUserView> hostInUserView(String userAccountName) throws BaseException;
    UserAccount selectUserByHostAccount(String ip, String hostAccountName) throws BaseException;
}

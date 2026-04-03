package com.example.demo.service;

import com.example.demo.base.constant.Role;
import com.example.demo.vo.Application;
import com.example.demo.vo.Host;
import com.example.demo.vo.HostAdminAccount;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.filter.ApplicationFilter;
import com.example.demo.vo.filter.HostFilter;
import com.example.demo.vo.filter.UserAccountFilter;
import com.example.demo.vo.response.UserAccountAdminView;

import java.util.List;

public interface AdminService {
    List<Application> getApplications(ApplicationFilter filter);
    void approve(String userAccountName, String ip);
    void reject(String userAccountName, String ip);
    void deleteApplication(String userAccountName, String ip);

    List<Host> getHosts(HostFilter filter);
    void addHost(Host host, HostAdminAccount hostAdminAccount);
    void deleteHost(String ip);
    void updateHost(Host host, HostAdminAccount hostAdminAccount);

    List<UserAccountAdminView> getUsers(UserAccountFilter filter);
    void addUser(UserAccount userAccount);
    void deleteUser(String userAccountName);
    void updateUser(UserAccount userAccount);
}

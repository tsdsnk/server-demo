package com.example.demo.service;

import com.example.demo.vo.UserProfile;
import com.example.demo.vo.response.HostUserView;

import java.util.Date;
import java.util.List;

public interface UserService {
    public void updateUserAccountPassword(String userAccountName, String userPassword);
    public void updateDisplayName(String userAccountName, String displayName);
    public void updateAccount(String userAccountName, String userPassword, String displayName);
    public List<HostUserView> hostInfo(String username);
    public String apply(String userAccountName, String ip, String hostAccountName, String hostPassword, List<Integer> portsInDocker);
    public void revoke(String userAccountName, String ip);
}

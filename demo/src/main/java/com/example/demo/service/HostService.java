package com.example.demo.service;


import com.example.demo.vo.Application;
import com.example.demo.vo.response.HostStatusAdminView;
import com.example.demo.vo.response.HostStatusUserView;

public interface HostService {
    public HostStatusUserView getHostStatusInUserView(String ip);
    public HostStatusAdminView getHostStatusInAdminView(String ip);
    public Application execApprove(Application application);
    public boolean ifHostAccountExist(String ip, String hostAccountName);
    public void execRevoke(Application application);
}

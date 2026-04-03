package com.example.demo.dao;

import com.example.demo.base.BaseException;
import com.example.demo.vo.Host;
import com.example.demo.vo.HostAdminAccount;
import com.example.demo.vo.filter.HostFilter;

import java.util.List;

public interface HostDao {
    void addHost(Host host, HostAdminAccount adminAccount) throws BaseException;
    void updateHost(Host host) throws BaseException;
    void updateHost(Host host, HostAdminAccount hostAdminAccount) throws BaseException;
    void updateHostAdminAccount(HostAdminAccount hostAdminAccount) throws BaseException;
    Host selectHost(String ip) throws BaseException;
    List<Host> selectHost(HostFilter hostFilter) throws BaseException;
    HostAdminAccount selectHostAdminAccount(String ip) throws BaseException;
    List<Host> selectHostByDisplayName(String displayName) throws BaseException;
    void deleteHostAndAdminAccount(String ip) throws BaseException;

}

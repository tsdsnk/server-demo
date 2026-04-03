package com.example.demo.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.base.BaseException;
import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.dao.HostDao;
import com.example.demo.dao.impl.entity.HostEntity;
import com.example.demo.dao.impl.mapper.HostMapper;
import com.example.demo.exception.JsonException;
import com.example.demo.utils.EncryptionUtils;
import com.example.demo.vo.Host;
import com.example.demo.vo.HostAdminAccount;
import com.example.demo.vo.filter.HostFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class HostDaoImpl implements HostDao {
    @Autowired
    private HostMapper hostMapper;

    @Override
    public void addHost(Host host, HostAdminAccount adminAccount) throws BaseException {
        if (!host.getIp().equals(adminAccount.getIp())){
            throw new JsonException(ResponseStatus.BAD_REQUEST, "host ip and admin account ip should be same");
        }
        try{
            HostEntity hostEntity = new HostEntity(host, adminAccount);
            hostEntity.setAdminHostPassword(encryptionUtils.reversibleEncry(hostEntity.getAdminHostPassword()));
            hostMapper.insert(hostEntity);
        }catch (DuplicateKeyException e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, "host " + host.getIp() + " already exist");
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateHost(Host host) throws BaseException {
        try{
            hostMapper.updateHostInfo(
                    host.getIp(),
                    host.getDisplayName(),
                    host.getGpuType(),
                    host.getGpuMemory(),
                    host.getGpuNumber(),
                    host.getDiskMemory(),
                    host.getCudaVersion(),
                    host.getDescription()
            );
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateHost(Host host, HostAdminAccount hostAdminAccount) throws BaseException {
        try{
            hostMapper.updateHost(
                    host.getIp(),
                    host.getDisplayName(),
                    host.getGpuType(),
                    host.getGpuMemory(),
                    host.getGpuNumber(),
                    host.getDiskMemory(),
                    host.getCudaVersion(),
                    host.getDescription(),
                    hostAdminAccount.getPort(),
                    hostAdminAccount.getAdminHostAccountName(),
                    encryptionUtils.reversibleEncry(hostAdminAccount.getAdminHostPassword())
            );
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateHostAdminAccount(HostAdminAccount hostAdminAccount) throws BaseException {
        try{
            hostMapper.updateHostAdminAccount(
                    hostAdminAccount.getIp(),
                    hostAdminAccount.getPort(),
                    hostAdminAccount.getAdminHostAccountName(),
                    encryptionUtils.reversibleEncry(hostAdminAccount.getAdminHostPassword())
            );
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public Host selectHost(String ip) throws BaseException {
        try {
            return hostMapper.selectByIp(ip).toHost();
        } catch (Exception e) {
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public List<Host> selectHost(HostFilter hostFilter) throws BaseException {
        try {
            return hostMapper.selectList(buildQueryWrapper(hostFilter)).stream().map(HostEntity::toHost).collect(Collectors.toList());
        } catch (Exception e) {
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public HostAdminAccount selectHostAdminAccount(String ip) throws BaseException {
        try {
            HostAdminAccount adminAccount = hostMapper.selectByIp(ip).toHostAdminAccount();
            adminAccount.setAdminHostPassword(encryptionUtils.decrypt(adminAccount.getAdminHostPassword()));
            return adminAccount;
        } catch (Exception e) {
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public List<Host> selectHostByDisplayName(String displayName) throws BaseException {
        return selectHost(new HostFilter(null, displayName));
    }

    @Override
    public void deleteHostAndAdminAccount(String ip) throws BaseException {
        try {
            hostMapper.deleteById(ip);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Autowired
    private EncryptionUtils encryptionUtils;

    private LambdaQueryWrapper<HostEntity> buildQueryWrapper(HostFilter filter){
        LambdaQueryWrapper<HostEntity> queryWrapper = new LambdaQueryWrapper<>();
        if(filter!=null){
            if(filter.getIp()!=null){
                queryWrapper.eq(HostEntity::getIp,filter.getIp());
            }
            if(filter.getDisplayName()!=null){
                queryWrapper.eq(HostEntity::getDisplayName,filter.getDisplayName());
            }
        }
        return queryWrapper;
    }


}

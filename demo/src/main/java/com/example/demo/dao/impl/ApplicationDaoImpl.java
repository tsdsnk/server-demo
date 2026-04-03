package com.example.demo.dao.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo.base.BaseException;
import com.example.demo.base.constant.ApplicationStatus;
import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.dao.ApplicationDao;
import com.example.demo.dao.impl.entity.ApplicationEntity;
import com.example.demo.dao.impl.entity.ApplicationPortEntity;
import com.example.demo.dao.impl.mapper.ApplicationMapper;
import com.example.demo.dao.impl.mapper.ApplicationPortMapper;
import com.example.demo.dao.impl.mapper.HostInUserViewMapper;
import com.example.demo.dao.impl.mapper.UserAccountMapper;
import com.example.demo.exception.JsonException;
import com.example.demo.vo.Application;
import com.example.demo.vo.ApplicationDockerPortMapping;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.filter.ApplicationFilter;
import com.example.demo.vo.response.HostUserView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ApplicationDaoImpl implements ApplicationDao {

    @Autowired
    private ApplicationMapper applicationMapper;
    @Autowired
    private ApplicationPortMapper applicationPortMapper;
    @Autowired
    private UserAccountMapper userAccountMapper;
    @Autowired
    private HostInUserViewMapper hostInUserViewMapper;

    @Override
    public void addApplication(Application application) throws BaseException {
        try{
            ApplicationEntity applicationEntity = new ApplicationEntity(application);
            applicationMapper.insert(applicationEntity);
            Integer applicationId = applicationEntity.getApplicationId();
            for (ApplicationDockerPortMapping dockerPortMapping : application.getPorts()){
                ApplicationPortEntity portEntity = new ApplicationPortEntity(applicationId, dockerPortMapping.getInPort(), dockerPortMapping.getOutPort());
                applicationPortMapper.insert(portEntity);
            }
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateApplication(Application application) throws BaseException {
        try{
            ApplicationEntity applicationEntity = new ApplicationEntity(application);
            applicationMapper.update(applicationEntity, buildWrapper(applicationEntity.getIp(), applicationEntity.getUserAccountName()));
            applicationEntity = applicationMapper.selectOne(buildWrapper(applicationEntity.getIp(), applicationEntity.getUserAccountName()));
            Integer applicationId = applicationEntity.getApplicationId();
            applicationPortMapper.deleteById(applicationId);
            for (ApplicationDockerPortMapping dockerPortMapping : application.getPorts()){
                ApplicationPortEntity portEntity = new ApplicationPortEntity(applicationId, dockerPortMapping.getInPort(), dockerPortMapping.getOutPort());
                applicationPortMapper.insert(portEntity);
            }
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateApplication(String userAccountName, String ip, ApplicationStatus status) throws BaseException {
        try {
            applicationMapper.updateStatus(userAccountName, ip, status.getCode());
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void deleteApplication(Application application) throws BaseException {
        deleteApplication(application.getUserAccountName(), application.getIp());
    }

    @Override
    public void deleteApplication(String userAccountName, String ip) throws BaseException {
        try {
            applicationMapper.delete(buildWrapper(ip, userAccountName));
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public List<Application> selectApplications(ApplicationFilter filter) throws BaseException {
        try {
            List<ApplicationEntity> applicationEntities = applicationMapper.selectList(buildWrapper(filter));
            List<Application> applications = new ArrayList<>(applicationEntities.size());
            for(ApplicationEntity applicationEntity : applicationEntities){
                List<ApplicationDockerPortMapping> dockerPortMappings = applicationPortMapper.selectList(buildPortWrapper(applicationEntity.getApplicationId()))
                        .stream().map(entity -> new ApplicationDockerPortMapping(entity.getPortInDocker(), entity.getPortOutDocker())).collect(Collectors.toList());
                applications.add(new Application(applicationEntity.getUserAccountName(), applicationEntity.getIp(), applicationEntity.getHostAccountName(), applicationEntity.getHostPassword(), dockerPortMappings,
                        ApplicationStatus.findByCode(applicationEntity.getStatus()), applicationEntity.getLastUpdate()));
            }
            return applications;
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public Application selectApplication(String accountName, String ip) throws BaseException {
        ApplicationFilter filter = new ApplicationFilter();
        filter.setUserAccountName(accountName);
        filter.setIp(ip);
        List<Application> applications = selectApplications(filter);
        if(applications.isEmpty()){
            return null;
        }
        return applications.get(0);
    }

    @Override
    public Integer cntHostUsers(String ip) throws BaseException {
        try {
            return applicationMapper.cntApplicationOfHost(ip, ApplicationStatus.APPROVED.getCode());
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public Integer cntUserApproved(String userAccountName) throws BaseException {
        try {
            return applicationMapper.cntApplicationOfUser(userAccountName, ApplicationStatus.APPROVED.getCode());
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public Integer cntUserApplying(String userAccountName) throws BaseException {
        try {
            return applicationMapper.cntApplicationOfUser(userAccountName, ApplicationStatus.APPLYING.getCode());
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public List<HostUserView> hostInUserView(String userAccountName) throws BaseException {
        try {
            return hostInUserViewMapper.selectAllHosts(userAccountName);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public UserAccount selectUserByHostAccount(String ip, String hostAccountName) throws BaseException {
        return userAccountMapper.selectUserByHostAccount(ip, hostAccountName, ApplicationStatus.APPROVED.getCode()).toUserAccount();
    }

    private Wrapper<ApplicationEntity> buildWrapper(String ip, String userAccountName) {
        LambdaQueryWrapper<ApplicationEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ApplicationEntity::getIp, ip).eq(ApplicationEntity::getUserAccountName, userAccountName);
        return lambdaQueryWrapper;
    }

    private Wrapper<ApplicationEntity> buildWrapper(ApplicationFilter filter) {
        LambdaQueryWrapper<ApplicationEntity> queryWrapper = new LambdaQueryWrapper<>();
        if (filter != null) {
            if(filter.getFrom()!=null){
                queryWrapper.ge(ApplicationEntity::getLastUpdate, filter.getFrom());
            }
            if(filter.getTo()!=null){
                queryWrapper.le(ApplicationEntity::getLastUpdate, filter.getTo());
            }
            if(filter.getStatus()!=null){
                queryWrapper.eq(ApplicationEntity::getStatus, filter.getStatus().getCode());
            }
            if(filter.getUserAccountName()!=null){
                queryWrapper.eq(ApplicationEntity::getUserAccountName, filter.getUserAccountName());
            }
            if(filter.getIp()!=null){
                queryWrapper.eq(ApplicationEntity::getIp, filter.getIp());
            }
        }
        return queryWrapper;
    }
    private Wrapper<ApplicationPortEntity> buildPortWrapper(Integer applicationId){
        LambdaQueryWrapper<ApplicationPortEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApplicationPortEntity::getApplicationId, applicationId);
        return queryWrapper;
    }
}

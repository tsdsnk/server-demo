package com.example.demo.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.base.BaseException;
import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.dao.UserAccountDao;
import com.example.demo.dao.impl.entity.UserAccountEntity;
import com.example.demo.dao.impl.mapper.UserAccountMapper;
import com.example.demo.exception.JsonException;
import com.example.demo.utils.EncryptionUtils;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.UserProfile;
import com.example.demo.vo.filter.UserAccountFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserAccountDaoImpl implements UserAccountDao {

    @Autowired
    private UserAccountMapper userAccountMapper;
    @Autowired
    private EncryptionUtils encryptionUtils;

    @Override
    public void addUserAccount(UserAccount userAccount) throws BaseException {
        UserAccountEntity entity = new UserAccountEntity(userAccount);
        entity.setUserPassword(encryptionUtils.irreversibleEncry(userAccount.getUserPassword()));
        try {
            userAccountMapper.insert(entity);
        }catch (DuplicateKeyException e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, "User " + userAccount.getUserAccountName() + " already exist");
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateUserAccount(UserAccount userAccount) throws BaseException {
        UserAccountEntity entity = new UserAccountEntity(userAccount);
        entity.setUserPassword(encryptionUtils.irreversibleEncry(userAccount.getUserPassword()));
        try {
            userAccountMapper.updateById(entity);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateUserAccount(String userAccountName, String userPassword, String displayName) throws BaseException {
        try {
            userAccountMapper.updateAccount(userAccountName, encryptionUtils.irreversibleEncry(userPassword), displayName);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateUserDisplayName(String userAccountName, String displayName) throws BaseException {
        try {
            userAccountMapper.updateDisplayName(userAccountName, displayName);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void updateUserPassword(String userAccountName, String userAccountPassword) throws BaseException {
        try {
            userAccountMapper.updatePassword(userAccountName, encryptionUtils.irreversibleEncry(userAccountPassword));
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void deleteUserAccount(String userAccountName) throws BaseException {
        try {
            userAccountMapper.deleteById(userAccountName);
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public void deleteUserAccount(UserAccount userAccount) throws BaseException {
        deleteUserAccount(userAccount.getUserAccountName());
    }

    @Override
    public List<UserAccount> select(UserAccountFilter filter) throws BaseException {
        try {
            return userAccountMapper.selectList(buildQueryWrapper(filter)).stream().map(UserAccountEntity::toUserAccount).collect(Collectors.toList());
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    public UserAccount selectByName(String userAccountName) throws BaseException {
        try{
            return userAccountMapper.selectById(userAccountName).toUserAccount();
        }catch (Exception e){
            throw new JsonException(ResponseStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private LambdaQueryWrapper<UserAccountEntity> buildQueryWrapper(UserAccountFilter filter){
        LambdaQueryWrapper<UserAccountEntity> queryWrapper = new LambdaQueryWrapper<>();
        if(filter!=null){
            if(filter.getAccountName() != null && !filter.getAccountName().isEmpty()){
                queryWrapper.eq(UserAccountEntity::getUserAccountName, filter.getAccountName());
            }
            if(filter.getName() != null && !filter.getName().isEmpty()){
                queryWrapper.like(UserAccountEntity::getDisplayName, filter.getName());
            }
            if(filter.getRole() != null){
                queryWrapper.eq(UserAccountEntity::getRole, filter.getRole().getCode());
            }
        }
        return queryWrapper;
    }
}

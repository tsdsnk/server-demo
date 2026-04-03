package com.example.demo.dao;

import com.example.demo.base.BaseException;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.UserProfile;
import com.example.demo.vo.filter.UserAccountFilter;

import java.util.List;

public interface UserAccountDao {
    void addUserAccount(UserAccount userAccount) throws BaseException;
    void updateUserAccount(UserAccount userAccount) throws BaseException;
    void updateUserAccount(String userAccountName, String userPassword, String displayName) throws BaseException;
    void updateUserDisplayName(String userAccountName, String displayName) throws BaseException;
    void updateUserPassword(String userAccountName, String userAccountPassword) throws BaseException;
    void deleteUserAccount(String userAccountName) throws BaseException;
    void deleteUserAccount(UserAccount userAccount) throws BaseException;
    List<UserAccount> select(UserAccountFilter filter) throws BaseException;
    UserAccount selectByName(String userAccountName) throws BaseException;
}

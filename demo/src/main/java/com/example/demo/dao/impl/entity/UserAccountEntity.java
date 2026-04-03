package com.example.demo.dao.impl.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.demo.base.constant.Role;
import com.example.demo.vo.UserAccount;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_user_account")
public class UserAccountEntity {
    @TableId(type = IdType.INPUT)
    private String userAccountName;
    private String userPassword;
    private Integer role;
    private String displayName;

    public UserAccountEntity(UserAccount  userAccount) {
        this.userAccountName = userAccount.getUserAccountName();
        this.userPassword = userAccount.getUserPassword();
        this.role = userAccount.getRole().getCode();
        this.displayName = userAccount.getDisplayName();
    }

    public UserAccount toUserAccount() {
        return new UserAccount(userAccountName, userPassword, Role.findByCode(role), displayName);
    }

}

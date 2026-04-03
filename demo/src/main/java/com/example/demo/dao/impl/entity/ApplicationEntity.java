package com.example.demo.dao.impl.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.demo.vo.Application;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_application")
public class ApplicationEntity {
    @TableId(type = IdType.AUTO)
    Integer applicationId;

    String userAccountName;
    String ip;

    Integer status;
    String hostAccountName;
    String hostPassword;
    Date lastUpdate;

    public ApplicationEntity(Application application) {
        userAccountName = application.getUserAccountName();
        ip = application.getIp();
        status = application.getApplicationStatus().getCode();
        hostAccountName = application.getHostAccountName();
        hostPassword = application.getHostPassword();
    }

}

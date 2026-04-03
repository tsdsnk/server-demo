package com.example.demo.dao.impl.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.demo.vo.Application;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_application_port")
public class ApplicationPortEntity {
    @TableId(type = IdType.INPUT)
    private Integer applicationId;
    private Integer portInDocker;
    private Integer portOutDocker;
}

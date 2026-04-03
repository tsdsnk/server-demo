package com.example.demo.base.constant;


import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;


@Getter
public enum ApplicationStatus {

    APPLYING("APPLYING", 0),
    APPROVED("APPROVED", 1),
    REJECTED("REJECTED", 2),
    ;
    private static final Map<Integer, ApplicationStatus> map = new HashMap<>();
    static {
        for(ApplicationStatus applicationStatus : ApplicationStatus.values()){
            map.put(applicationStatus.code, applicationStatus);
        }
    }


    ApplicationStatus(String status, Integer code){
        this.status = status;
        this.code = code;
    }
    @JsonValue
    final
    String status;
    @EnumValue
    final Integer code;


    public static ApplicationStatus findByCode(Integer code){
        return map.get(code);
    }

}
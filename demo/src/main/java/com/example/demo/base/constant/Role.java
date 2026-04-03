package com.example.demo.base.constant;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

public enum Role {
    ADMIN("ADMIN", 0),
    USER("USER", 1)
    ;
    private static final Map<Integer, Role> map = new HashMap<>();
    static {
        for(Role role : Role.values()){
            map.put(role.code, role);
        }
    }

    Role(String role, Integer code){
        this.role = role;
        this.code = code;
    }
    @Getter
    @JsonValue
    private final String role;

    @Getter
    @EnumValue
    private final Integer code;



    public static Role findByCode(Integer code){
        return map.get(code);
    }
}

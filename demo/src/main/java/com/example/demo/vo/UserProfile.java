package com.example.demo.vo;

import com.example.demo.base.BaseProfile;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProfile implements BaseProfile {
    Date lastLogin;
}

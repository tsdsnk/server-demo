package com.example.demo.vo.filter;

import com.example.demo.base.constant.ApplicationStatus;
import lombok.Data;

import java.util.Date;

@Data
public class ApplicationFilter {
    Date from;
    Date to;
    String userAccountName;
    String ip;
    ApplicationStatus status;
}

package com.example.demo.service.strategy;

import com.example.demo.exception.RejectException;
import com.example.demo.exception.UnprocessableException;

import java.util.List;

public interface Strategy {
    void checkApply(String userAccountName, String ip, String hostAccountName, String hostPassword, List<Integer> portsInDocker) throws UnprocessableException, RejectException;
}

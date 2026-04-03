package com.example.demo.service.strategy;

import com.example.demo.exception.RejectException;
import com.example.demo.exception.UnprocessableException;

import java.util.List;

public interface Strategy {
    /**
     *
     * @param userAccountName   用户名，唯一
     * @param ip                申请的IP
     * @param hostAccountName   申请的主机账户名
     * @param hostPassword      申请的主机密码
     * @param portsInDocker     申请的docker内端口号
     * @throws UnprocessableException   无法自动处理时抛出此异常，其构建参数为返回给用户的错误信息
     * @throws RejectException  拒绝申请时抛出此异常，其构建参数为返回给用户的错误信息
     */
    void checkApply(String userAccountName, String ip, String hostAccountName, String hostPassword, List<Integer> portsInDocker) throws UnprocessableException, RejectException;
}

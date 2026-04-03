package com.example.demo.service.message;

import com.example.demo.service.AbstractExternalService;
import com.example.demo.exception.ExternalServiceException;

/**
 * 消息通知服务（以qq、微信机器人服务为主），包括：
 * 将程序消息转发至聊天界面
 * 处理用户的请求
 */

public abstract class AbstractMessageService extends AbstractExternalService {
    public abstract void sendMessage(String message) throws ExternalServiceException;
    public abstract String awaitMessage();
}

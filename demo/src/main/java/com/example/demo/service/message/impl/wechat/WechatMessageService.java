package com.example.demo.service.message.impl.wechat;

import com.example.demo.exception.ExternalServiceException;
import com.example.demo.service.message.AbstractMessageService;

/**
 * 基于开源项目<a href="https://github.com/littlecodersh/ItChat?tab=readme-ov-file">ItChat</a>
 */
//@Service
public class WechatMessageService extends AbstractMessageService {
    @Override
    public void sendMessage(String message) throws ExternalServiceException {

    }

    @Override
    public String awaitMessage() {
        return "";
    }

    @Override
    protected void execStart() throws ExternalServiceException {

    }

    @Override
    protected void execStop() throws ExternalServiceException {

    }
}

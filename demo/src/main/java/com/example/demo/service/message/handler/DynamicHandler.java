package com.example.demo.service.message.handler;

import com.example.demo.service.message.MessageException;

/**
 * 此类用于处理一些只有运行时才能确定的命令，以便简化一些常用的命令
 * 如可以使用主机名称直接查询其状态，而不用输入命令前缀
 * 但此类命令可能会导致同一命令有不同的执行方式
 */
public interface DynamicHandler extends Handler{
    public Boolean canHandle(String[] args);
}

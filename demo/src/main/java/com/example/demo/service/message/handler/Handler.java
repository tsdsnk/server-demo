package com.example.demo.service.message.handler;

import org.springframework.lang.Nullable;

import java.util.Collection;

public interface Handler {
    public String getHelpMessage();
    public Collection<String> getPrefix();
    public String handleMessage(String[] args);
}

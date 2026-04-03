package com.example.demo.service.message;

import com.example.demo.exception.ExternalServiceException;
import com.example.demo.service.message.handler.DynamicHandler;
import com.example.demo.service.message.handler.Handler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
public class MessageHandler {
    private final Map<String, Handler> handlerMap = new HashMap<>();;
    private final String helpMessage;
    private List<DynamicHandler> dynamicHandlers;

    public MessageHandler(@Autowired List<Handler> handlers, @Autowired List<DynamicHandler> dynamicHandlers, @Autowired List<AbstractMessageService> messageServices) {
        helpMessage = buildHelpMessage(handlers);
        this.dynamicHandlers = dynamicHandlers;
        registerHandler(handlers);
        startListening(messageServices);

    }

    private void registerHandler(List<Handler> handlers){
        for(Handler handler : handlers){
            for(String prefix : handler.getPrefix()){
                if (handlerMap.containsKey(prefix)){
                    throw new RuntimeException("Duplicate prefix: " + prefix);
                }
                handlerMap.put(prefix, handler);
            }
        }
    }

    private void startListening(List<AbstractMessageService> messageServices){
        for (AbstractMessageService messageService : messageServices){
            Thread t = new Thread(() -> {
                while (true){
                    if(messageService.isOnline()){
                        String message = messageService.awaitMessage();
                        String response = handleMessage(message);
                        if(response != null){
                            messageService.sendMessage(response);
                        }
                    }else{
                        try{
                            messageService.start();
                        } catch (ExternalServiceException e) {
                            try{
                                TimeUnit.MINUTES.sleep(10);
                            }catch (InterruptedException ignored){}
                        }
                    }
                }
            });
            t.start();
        }
    }
    private String handleMessage(String message){
        String[] args = splitMessage(message);
        if (args == null || args.length == 0){
            return helpMessage;
        }
        Handler handler = handlerMap.get(args[0]);
        if (handler == null){
            return dynamicHandle(args);
        }
        return handler.handleMessage(args);
    }

    private String dynamicHandle(String[] args){
        List<DynamicHandler> handlers = new LinkedList<>();
        for (DynamicHandler dynamicHandler : dynamicHandlers){
            if (dynamicHandler.canHandle(args)){
                handlers.add(dynamicHandler);
            }
        }
        if (handlers.isEmpty()){
            return helpMessage;
        }
        if (handlers.size() > 1){
            StringBuilder response = new StringBuilder();
            response.append("命令冲突，当前输入可以对应如下命令：\n");
            for (DynamicHandler dynamicHandler : handlers){
                response.append(dynamicHandler.getHelpMessage()).append("\n");
            }
            response.append("请输入完整命令以继续");
            return response.toString();
        }
        DynamicHandler dynamicHandler = handlers.get(0);
        String[] newArgs = new String[args.length + 1];
        newArgs[0] = dynamicHandler.getPrefix().stream().findFirst().get();
        System.arraycopy(args, 0, newArgs, 1, args.length);
        return dynamicHandler.handleMessage(newArgs);
    }

    private String[] splitMessage(String message){
        if (message == null || message.isEmpty()){
            return null;
        }
        return message.trim().split("\\s+");
    }

    private String buildHelpMessage(List<Handler> handlers){
        StringBuilder message = new StringBuilder();
        handlers.sort((h1, h2)->{
            String prefix1 = h1.getPrefix().stream().findFirst().get().toLowerCase();
            String prefix2 = h2.getPrefix().stream().findFirst().get().toLowerCase();
            return prefix1.compareTo(prefix2);
        });
        message.append("指令格式：Prefix Body\n可选指令前缀(Prefix)及帮助：\n");
        handlers.forEach(handler -> message.append(handler.getHelpMessage()).append("\n"));
        return message.toString();
    }
}



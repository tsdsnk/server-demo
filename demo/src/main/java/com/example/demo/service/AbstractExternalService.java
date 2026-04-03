package com.example.demo.service;

import com.example.demo.base.constant.ServiceStatus;
import com.example.demo.exception.ExternalServiceException;


/**
 * 服务由外部程序提供，随时可能离线
 */
public abstract class AbstractExternalService {

    private ServiceStatus status = ServiceStatus.OFFLINE;
    private final Object statusLock = new Object();
    private ExternalServiceException lastException = null;



    public void start() throws ExternalServiceException {
        synchronized (statusLock){
            while(status == ServiceStatus.STARTING){
                try {
                    statusLock.wait();
                } catch (InterruptedException ignored) {}
                if (status == ServiceStatus.OFFLINE && lastException != null) {
                    throw lastException;
                }
            }
            if(status == ServiceStatus.STOPPING){
                // 以防不断开启关闭服务
                throw new ExternalServiceException("Another thread is trying to stop this service.");
            }
            if(status == ServiceStatus.ONLINE){
                return;
            }
            status = ServiceStatus.STARTING;
        }
        try {
            execStart();
        }catch (ExternalServiceException e){
            synchronized (statusLock){
                status = ServiceStatus.OFFLINE;
                lastException = e;
                statusLock.notifyAll();
            }
            throw e;
        }
        synchronized (statusLock){
            status = ServiceStatus.ONLINE;
            lastException = null;
            statusLock.notifyAll();
        }

    }
    public void stop() throws ExternalServiceException {
        synchronized (statusLock){
            while(status == ServiceStatus.STOPPING){
                try {
                    statusLock.wait();
                } catch (InterruptedException ignored) {}
                if (status == ServiceStatus.ONLINE && lastException != null) {
                    throw lastException;
                }
            }
            if (status == ServiceStatus.STARTING){
                throw new ExternalServiceException("Another thread is trying to start this service.");
            }
            if (status == ServiceStatus.OFFLINE){
                return;
            }
            status = ServiceStatus.STOPPING;
        }
        try{
            execStop();
        }catch (ExternalServiceException e){
            synchronized (statusLock){
                status = ServiceStatus.ONLINE;
                lastException = e;
                statusLock.notifyAll();
            }
            throw e;
        }
        synchronized (statusLock){
            status = ServiceStatus.OFFLINE;
            lastException = null;
            statusLock.notifyAll();
        }
    }
    public boolean isOnline(){
        return status == ServiceStatus.ONLINE;
    }

    protected abstract void execStart() throws ExternalServiceException;
    protected abstract void execStop() throws ExternalServiceException;
    protected void updateStatus(Boolean isOnline){
        synchronized (statusLock){
            while(status == ServiceStatus.STARTING || status == ServiceStatus.STOPPING){
                try {
                    statusLock.wait();
                } catch (InterruptedException ignored) {}
            }
            if(status == ServiceStatus.OFFLINE && isOnline == Boolean.TRUE){
                status = ServiceStatus.ONLINE;
            }else if(status == ServiceStatus.ONLINE && isOnline == Boolean.FALSE){
                status = ServiceStatus.OFFLINE;
            }
        }
    }

}

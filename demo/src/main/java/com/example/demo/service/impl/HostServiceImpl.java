package com.example.demo.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.ssh.JschUtil;
import com.example.demo.base.BaseException;
import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.dao.ApplicationDao;
import com.example.demo.dao.HostDao;
import com.example.demo.exception.JsonException;
import com.example.demo.exception.UnprocessableException;
import com.example.demo.service.HostService;
import com.example.demo.vo.Application;
import com.example.demo.vo.ApplicationDockerPortMapping;
import com.example.demo.vo.HostAdminAccount;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.response.HostStatusAdminView;
import com.example.demo.vo.response.HostStatusUserView;
import com.jcraft.jsch.Session;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HostServiceImpl implements HostService {

    @Override
    public Application execApprove(Application application) {
        throw new UnprocessableException("Unimplemented execApprove()");
    }

    @Override
    public boolean ifHostAccountExist(String ip, String hostAccountName) {
        throw new UnprocessableException("Unimplemented ifHostAccountExist()");
    }

    @Override
    public void execRevoke(Application application) {
        throw new UnprocessableException("Unimplemented execRevoke()");
    }

    @Override
    public HostStatusUserView getHostStatusInUserView(String ip) {
        try{
            List<String> commands = new ArrayList<>();
            List<GPUStatusQueryOptions> gpuOptions = Arrays.asList(GPUStatusQueryOptions.NAME, GPUStatusQueryOptions.MEMORY_TOTAL, GPUStatusQueryOptions.MEMORY_USED, GPUStatusQueryOptions.POWER_DRAW);
            List<DiskStatusQueryOptions> diskOptions = Arrays.asList(DiskStatusQueryOptions.TOTAL_SIZE, DiskStatusQueryOptions.USED_SIZE);

            commands.add(GPUStatusQueryOptions.buildCommand(gpuOptions));
            commands.add(DiskStatusQueryOptions.buildCommand(diskOptions));
            List<String> results = exec(ip, commands);
            List<List<String>> gpuResults = GPUStatusQueryOptions.parseGPUResults(results.get(0));
            List<String> diskResults = DiskStatusQueryOptions.parseDiskResults(results.get(1), diskOptions);
            return new HostStatusUserView(
                    diskResults.get(0),
                    diskResults.get(1),
                    gpuResults.stream().map(l->new HostStatusUserView.gpuStatus(l.get(0),l.get(1),l.get(2),l.get(3))).collect(Collectors.toList())
            );
        }catch (Exception e){
            throw new JsonException(ResponseStatus.SYSTEM_ERROR, e.getMessage());
        }
    }

    @Override
    public HostStatusAdminView getHostStatusInAdminView(String ip) {
        List<GPUStatusQueryOptions> gpuStatusQueryOptions = Arrays.asList(GPUStatusQueryOptions.INDEX, GPUStatusQueryOptions.NAME, GPUStatusQueryOptions.TEMPERATURE_GPU, GPUStatusQueryOptions.TEMPERATURE_MEMORY,
                GPUStatusQueryOptions.FAN_SPEED, GPUStatusQueryOptions.MEMORY_TOTAL, GPUStatusQueryOptions.MEMORY_USED, GPUStatusQueryOptions.UTILIZATION_GPU, GPUStatusQueryOptions.UTILIZATION_MEMORY,
                GPUStatusQueryOptions.POWER_DRAW, GPUStatusQueryOptions.POWER_MIN_LIMIT, GPUStatusQueryOptions.POWER_MAX_LIMIT);
        List<GPUProcessQueryOptions> gpuProcessQueryOptions = Arrays.asList(GPUProcessQueryOptions.PROCESS_PID, GPUProcessQueryOptions.PROCESS_NAME, GPUProcessQueryOptions.PROCESS_MEMORY);
        List<CPUProcessQueryOptions> cpuProcessQueryOptions = Arrays.asList(CPUProcessQueryOptions.USER, CPUProcessQueryOptions.PID, CPUProcessQueryOptions.CPU, CPUProcessQueryOptions.MEM, CPUProcessQueryOptions.STAT,
                CPUProcessQueryOptions.START, CPUProcessQueryOptions.COMMAND);
        List<DiskStatusQueryOptions> diskStatusQueryOptions = Arrays.asList(DiskStatusQueryOptions.TOTAL_SIZE, DiskStatusQueryOptions.USED_SIZE, DiskStatusQueryOptions.AVAILABLE_SIZE, DiskStatusQueryOptions.USAGE);
        List<MemoryStatusQueryOptions> memoryStatusQueryOptions = Arrays.asList(MemoryStatusQueryOptions.MEM_TOTAL, MemoryStatusQueryOptions.MEM_FREE, MemoryStatusQueryOptions.MEM_AVAILABLE,
                MemoryStatusQueryOptions.SWAP_TOTAL, MemoryStatusQueryOptions.SWAP_FREE);
        List<ProcessInfoQueryOptions> processInfoQueryOptions = Arrays.asList(ProcessInfoQueryOptions.USER, ProcessInfoQueryOptions.TIME, ProcessInfoQueryOptions.PCPU, ProcessInfoQueryOptions.PMEM, ProcessInfoQueryOptions.COMMAND);

        Session session = null;
        try{
            session = connect(ip);
            HostStatusAdminView hostStatusAdminView = new HostStatusAdminView();
            List<List<String>> gpuStatus = GPUStatusQueryOptions.parseGPUResults(exec(session, GPUStatusQueryOptions.buildCommand(gpuStatusQueryOptions)));
            hostStatusAdminView.setGpuStatuses(new ArrayList<>(gpuStatus.size()));
            for(int i=0;i<gpuStatus.size();i++){
                List<String> gstatus = gpuStatus.get(i);
                List<List<String>> gpuProcessStatusesInGPU = GPUProcessQueryOptions.parseProcessResults(exec(session, GPUProcessQueryOptions.buildCommand(i, gpuProcessQueryOptions)));
                List<List<String>> gpuProcessStatusesInCPU = ProcessInfoQueryOptions.parseProcessResults(exec(session, ProcessInfoQueryOptions.buildCommand(
                        gpuProcessStatusesInGPU.stream().map(l-> {return l.get(0);}).collect(Collectors.toList()), processInfoQueryOptions
                )), processInfoQueryOptions);
                List<HostStatusAdminView.GPUProcessStatus> gpuProcessStatuses = new ArrayList<>(gpuProcessStatusesInGPU.size());

                int lengthOfCPUProcessStatuses = gpuProcessStatusesInCPU.size();
                int idxOfCPU = 0;

                for (int j=0; j<gpuProcessStatusesInGPU.size(); j++){
                    List<String> gpuProcessStatusInGPU = gpuProcessStatusesInGPU.get(j);
                    List<String> gpuProcessStatusInCPU;
                    if (lengthOfCPUProcessStatuses <= j || !Objects.equals(gpuProcessStatusesInCPU.get(j).get(1), gpuProcessStatusInGPU.get(0))){
                        gpuProcessStatusInCPU = Arrays.asList("?", "?", "?", "?", "?");
                    }else{
                        gpuProcessStatusInCPU = gpuProcessStatusesInCPU.get(idxOfCPU);
                        idxOfCPU++;
                    }

//                    List<String> gpuProcessStatusInCPU = gpuProcessStatusesInCPU.get(j);
                    gpuProcessStatuses.add(new HostStatusAdminView.GPUProcessStatus(gpuProcessStatusInGPU.get(0), gpuProcessStatusInCPU.get(0), gpuProcessStatusInCPU.get(1), gpuProcessStatusInCPU.get(2), gpuProcessStatusInCPU.get(3),
                            gpuProcessStatusInGPU.get(2), gpuProcessStatusInCPU.get(4)));
                }
                hostStatusAdminView.getGpuStatuses().add(new HostStatusAdminView.GPUStatus(gstatus.get(0), gstatus.get(1), gstatus.get(2), gstatus.get(3), gstatus.get(4), gstatus.get(5), gstatus.get(6), gstatus.get(7),
                        gstatus.get(8), gstatus.get(9), gstatus.get(10), gstatus.get(11), gpuProcessStatuses));
            }
            hostStatusAdminView.setMemoryProcessStatuses(CPUProcessQueryOptions.parseResults(exec(session, CPUProcessQueryOptions.buildCommandSelectByMem(20, cpuProcessQueryOptions)), cpuProcessQueryOptions).stream()
                    .map(l->new HostStatusAdminView.ProcessStatus(l.get(0), l.get(1), l.get(2), l.get(3), l.get(4), l.get(5), l.get(6))).collect(Collectors.toList()));
            hostStatusAdminView.setCpuProcessStatuses(CPUProcessQueryOptions.parseResults(exec(session, CPUProcessQueryOptions.buildCommandSelectByCpu(20, cpuProcessQueryOptions)), cpuProcessQueryOptions).stream()
                    .map(l->new HostStatusAdminView.ProcessStatus(l.get(0), l.get(1), l.get(2), l.get(3), l.get(4), l.get(5), l.get(6))).collect(Collectors.toList()));
            List<String> diskStatus = DiskStatusQueryOptions.parseDiskResults(exec(session, DiskStatusQueryOptions.buildCommand(diskStatusQueryOptions)), diskStatusQueryOptions);
            hostStatusAdminView.setDiskStatus(new HostStatusAdminView.DiskStatus(diskStatus.get(0), diskStatus.get(1), diskStatus.get(2), diskStatus.get(3)));
            List<String> memoryStatus = MemoryStatusQueryOptions.parseMemoryResults(exec(session, MemoryStatusQueryOptions.buildCommand(memoryStatusQueryOptions)), memoryStatusQueryOptions);
            hostStatusAdminView.setMemoryStatus(new HostStatusAdminView.MemoryStatus(memoryStatus.get(0), memoryStatus.get(1), memoryStatus.get(2), memoryStatus.get(3), memoryStatus.get(4)));
            return hostStatusAdminView;
        } catch (Exception e) {
            throw new JsonException(ResponseStatus.SYSTEM_ERROR, e.getMessage());
        }finally {
            try{
                close(session);
            }catch (Exception ignored){}
        }

    }


    @Autowired
    private HostDao hostDao;

    @Autowired
    private ApplicationDao applicationDao;
    private UserAccount selectUserByHostAccount(String ip, String hostAccountName) throws BaseException {
        return applicationDao.selectUserByHostAccount(ip, hostAccountName);
    }

    private Session connect(String ip) {
        HostAdminAccount adminAccount = hostDao.selectHostAdminAccount(ip);
        if (adminAccount == null){
            throw new JsonException(ResponseStatus.BAD_REQUEST, StrUtil.format("No such host: <ip: {}>", ip));
        }
        return JschUtil.getSession(
                adminAccount.getIp(),
                adminAccount.getPort(),
                adminAccount.getAdminHostAccountName(),
                adminAccount.getAdminHostPassword()
        );
    }
    private String exec(Session session, String command) {
        return JschUtil.exec(session, command, Charset.defaultCharset());
    }
    private void close(Session session) {
        JschUtil.close(session);
    }

    private List<String> exec(String ip, List<String> commands){
        Session session = connect(ip);
        try{
            return commands.stream().map(c->exec(session,c)).collect(Collectors.toList());
        }catch (Exception e){
            throw new UnprocessableException(e.getMessage());
        }finally {
            close(session);
        }
    }

}



enum GPUStatusQueryOptions{
    COUNT("count"),                                                 // GPU数量
    DRIVER_VERSION("driver_version"),                               // 驱动版本
    INDEX("index"),                                                 // 显卡索引
    NAME("name"),                                                   // 显卡名称
    TEMPERATURE_GPU("temperature.gpu"),                             // GPU温度
    TEMPERATURE_MEMORY("temperature.memory"),                       // 显存温度
    FAN_SPEED("fan.speed"),                                         // 风扇转速百分比

    MEMORY_TOTAL("memory.total"),                                   // 总显存大小
    MEMORY_USED("memory.used"),                                     // 已使用显存大小
    MEMORY_FREE("memory.free"),                                     // 空闲显存大小
    MEMORY_RESERVED("memory.reserved"),                             // 预留显存

    UTILIZATION_GPU("utilization.gpu"),                             // GPU计算单元使用率
    UTILIZATION_MEMORY("utilization.memory"),                       // 显存带宽使用率
    UTILIZATION_ENCODER("utilization.encoder"),                     // 编码器使用率
    UTILIZATION_DECODER("utilization.decoder"),                     // 解码器使用率

    POWER_DRAW("power.draw"),                                       // 当前功耗
    POWER_LIMIT("power.limit"),                                     // 功耗限制
    ENFORCED_POWER_LIMIT("enforced.power.limit"),                   // 强制功耗限制
    POWER_DEFAULT_LIMIT("power.default_limit"),                     // 默认功耗限制
    POWER_MIN_LIMIT("power.min_limit"),                             // 最小功耗限制
    POWER_MAX_LIMIT("power.max_limit"),                             // 最大功耗限制

    ;
    GPUStatusQueryOptions(String cmd) {
        this.cmd = cmd;
    }
    private final String cmd;

    static String buildCommand(List<GPUStatusQueryOptions> options){
        StringBuilder sb = new StringBuilder();
        sb.append("nvidia-smi --query-gpu=");
        for (GPUStatusQueryOptions option : options){
            sb.append(option.cmd).append(",");
        }
        sb.deleteCharAt(sb.length() - 1);
        sb.append(" --format=csv");
        return sb.toString();
    }

    // csv格式
    static List<List<String>> parseGPUResults(String result){
        String[] lines = result.split("\n");
        List<List<String>> list = new ArrayList<>();
        for(int i=1; i<lines.length; i++){
            String singleGPULine = lines[i];
            list.add(Arrays.stream(singleGPULine.split(",")).map(String::trim).collect(Collectors.toList()));
        }
        return list;
    }

}

enum GPUProcessQueryOptions{
    PROCESS_PID("pid"),
    PROCESS_NAME("process_name"),
    PROCESS_MEMORY("used_memory"),
    ;
    GPUProcessQueryOptions(String cmd) {
        this.cmd = cmd;
    }
    private final String cmd;

    static String buildCommand(Integer gpuIndex, List<GPUProcessQueryOptions> options){
        StringBuilder sb = new StringBuilder();
        sb.append("nvidia-smi -i ").append(gpuIndex).append(" --query-compute-apps=");
        for (GPUProcessQueryOptions option : options){
            sb.append(option.cmd).append(",");
        }
        sb.deleteCharAt(sb.length() - 1);
        sb.append(" --format=csv");
        return sb.toString();
    }
    // csv格式
    static List<List<String>> parseProcessResults(String result){
        String[] lines = result.split("\n");
        List<List<String>> list = new ArrayList<>();
        for(int i=1; i<lines.length; i++){
            String singleProcessLine = lines[i];
            list.add(Arrays.stream(singleProcessLine.split(",")).map(String::trim).collect(Collectors.toList()));
        }
        return list;
    }
}

enum CPUProcessQueryOptions {
    USER(0),
    PID(1),
    CPU(2),
    MEM(3),
    STAT(7),
    START(8),
    TIME(9),
    COMMAND(10),
    ;
    static String buildCommandSelectByCpu(Integer topCpu, List<CPUProcessQueryOptions> options){
        return StrUtil.format("ps aux --sort=-%cpu | head -{}", topCpu);
    }
    static String buildCommandSelectByMem(Integer topMem, List<CPUProcessQueryOptions> options){
        return StrUtil.format("ps aux --sort=-%mem | head -{}", topMem);
    }

    static List<List<String>> parseResults(String result, List<CPUProcessQueryOptions> options){
        String[] lines = result.split("\n");
        List<List<String>> list = new ArrayList<>();
        for(int i=1; i<lines.length; i++){
            String l = lines[i];
            String[] splits = l.split("\\s+");
            List<String> processResult =  new ArrayList<>(options.size());
            for (CPUProcessQueryOptions option : options){
                if(option.equals(COMMAND)){
                    StringBuilder sb = new StringBuilder();
                    for(int j= COMMAND.index; j< splits.length; j++){
                        sb.append(splits[j]).append(" ");
                    }
                    sb.deleteCharAt(sb.length() - 1);
                    processResult.add(sb.toString());
                }else{
                    processResult.add(splits[option.index]);
                }

            }
            list.add(processResult);
        }
        return list;
    }

    private final Integer index; // ps aux对应的输出结果顺序
    CPUProcessQueryOptions(Integer index) {
        this.index = index;
    }
}

enum MemoryStatusQueryOptions{
    MEM_TOTAL("MemTotal"),                      // 所有可用内存（物理内存减去一些预留位和内核的二进制代码）
    MEM_FREE("MemFree"),                        // 系统层面未使用的内存
    MEM_AVAILABLE("MemAvailable"),              // 应用程序可用内存
    BUFFERS("Buffers"),                         // 用于文件缓冲
    CACHED("Cached"),                           // 被高速缓冲存储器（cache memory）用的内存的大小
    SWAP_CACHED("SwapCached"),                  // 被高速缓冲存储器（cache memory）用的swap的大小
    SWAP_TOTAL("SwapTotal"),                    // Swap大小
    SWAP_FREE("SwapFree"),                      // 未使用的Swap大小
    Dirty("Dirty"),                             // 等待被写回磁盘的内存大小
    WRITEBACK("Writeback"),                     // 正在被写回磁盘的内存大小
    ;
    static String buildCommand(List<MemoryStatusQueryOptions> options){
        return "cat /proc/meminfo";
    }

    static List<String> parseMemoryResults(String result, List<MemoryStatusQueryOptions> options){
        String[] lines = result.split("\n");
        String[] results = new String[options.size()];
        Map<String, Integer> map = new HashMap<>();
        for(int i=0; i<options.size(); i++){
            map.put(options.get(i).title, i);
        }
        for(int i=0; i<lines.length; i++){
            String[] line = lines[i].split(":\\s+");
            if (line.length != 2){
                continue;
            }
            Collection<String> keys = map.keySet();
            if(keys.contains(line[0])){
                results[map.get(line[0])] = line[1];
                map.remove(line[0]);
            }
            if(keys.isEmpty()){
                break;
            }
        }
        return Arrays.asList(results);
    }

    MemoryStatusQueryOptions(String title) {
        this.title = title;
    }
    private final String title;
}

enum DiskStatusQueryOptions{
    TOTAL_SIZE(1),
    USED_SIZE(2),
    AVAILABLE_SIZE(3),
    USAGE(4),
    ;
    DiskStatusQueryOptions(Integer index){
        this.index = index;
    }
    private final Integer index;

    static String buildCommand(List<DiskStatusQueryOptions> options){
        return "df -h /";
    }

    static List<String> parseDiskResults(String result, List<DiskStatusQueryOptions> options){
        String[] r = result.split("\n")[1].split("\\s+");
        List<String> list = new ArrayList<>();
        for(DiskStatusQueryOptions option : options){
            list.add(r[option.index]);
        }
        return list;
    }
}


enum ProcessInfoQueryOptions{
    USER("user"),
    COMMAND("command"),
    TIME("etime"),              // 运行时间
    CPUTIME("cputime"),         // cpu时间
    TTY("tty"),                 // 终端名
    PCPU("%cpu"),               // cpu使用率
    PMEM("%mem"),               // 内存使用率
    ;

    ProcessInfoQueryOptions(String name){
        this.name = name;
    }
    private final String name;

    static String buildCommand(List<String> pid, List<ProcessInfoQueryOptions> options){
        StringBuilder sb = new StringBuilder();
        sb.append("ps -p ");
        Boolean hasCommand = false;
        for(String p : pid){
            sb.append(p).append(",");
        }
        sb.deleteCharAt(sb.length()-1);
        sb.append(" -o ");
        for(ProcessInfoQueryOptions option : options){
            if(option.equals(ProcessInfoQueryOptions.COMMAND)){
                hasCommand = true;
                continue;
            }
            sb.append(option.name).append(",");
        }
        if(hasCommand){
            sb.append(ProcessInfoQueryOptions.COMMAND.name);
        }else{
            sb.deleteCharAt(sb.length()-1);
        }
        return sb.toString();
    }

    static List<List<String>> parseProcessResults(String result, List<ProcessInfoQueryOptions> options){
        int oriCommandIndex = options.indexOf(ProcessInfoQueryOptions.COMMAND);
        String[] lines = result.split("\n");
        List<List<String>> list = new ArrayList<>(lines.length-1);
        for(int i=1; i<lines.length; i++){
            String[] r = lines[i].split("\\s+");
            if(oriCommandIndex >= 0){
                StringBuilder sb = new StringBuilder();
                int commandStartIndex = options.size()-1;
                for(int j=commandStartIndex; j<r.length; j++){
                    sb.append(r[j]).append(" ");
                }
                sb.deleteCharAt(sb.length()-1);
                r[commandStartIndex] = sb.toString();
                String[] newArray = new String[commandStartIndex+1];
                System.arraycopy(r, 0, newArray, 0, oriCommandIndex);
                newArray[oriCommandIndex] = sb.toString();
                System.arraycopy(r, oriCommandIndex, newArray, oriCommandIndex+1, r.length-oriCommandIndex-2);
                r = newArray;

            }
            list.add(Arrays.asList(r));
        }
        return list;
    }
}

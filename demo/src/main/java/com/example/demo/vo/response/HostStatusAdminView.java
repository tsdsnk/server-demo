package com.example.demo.vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HostStatusAdminView {
    private List<GPUStatus> gpuStatuses;
    private List<ProcessStatus> memoryProcessStatuses;
    private List<ProcessStatus> cpuProcessStatuses;
    private DiskStatus diskStatus;
    private MemoryStatus memoryStatus;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class GPUStatus{
        String index;
        String name;
        String temperatureGPU;
        String temperatureMemory;
        String fanSpeed;
        String memoryTotal;
        String memoryUsed;
        String utilizationGPU;
        String utilizationMemory;
        String PowerDraw;
        String PowerMinLimit;
        String PowerMaxLimit;
        List<GPUProcessStatus> processes;
    }
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class GPUProcessStatus{
        private String pid;
        private String user;
        private String time;
        private String cpu;
        private String memory;
        private String gpuMemory;
        private String command;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProcessStatus{
        private String user;
        private String pid;
        private String cpu;
        private String memory;
        private String status;
        private String start;
        private String command;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DiskStatus{
        private String total;
        private String used;
        private String available;
        private String usage;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MemoryStatus{
        private String MemTotal;
        private String MemFree;
        private String MemAvailable;
        private String swapTotal;
        private String swapFree;
    }
}

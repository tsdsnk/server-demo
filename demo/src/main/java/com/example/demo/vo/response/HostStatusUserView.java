package com.example.demo.vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class HostStatusUserView {
    private String totalDiskSize;
    private String usedDiskSize;
    private List<gpuStatus> gpuStatuses;


    @Data
    @AllArgsConstructor
    public static class gpuStatus{
        private String gpuName;
        private String gpuMemoryTotal;
        private String gpuMemoryUsage;
        private String gpuPowerDraw;
    }
}

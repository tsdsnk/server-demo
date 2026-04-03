package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Host {
    String ip;
    String displayName;
    String gpuType;
    Integer gpuMemory;
    Integer gpuNumber;
    Integer diskMemory;
    String cudaVersion;
    String description;
}

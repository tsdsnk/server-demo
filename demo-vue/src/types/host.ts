export interface Host{
    ip: string;
    displayName: string;
    gpuType: string;
    gpuMemory: string;  // 单位: GB
    gpuNumber: string;
    diskMemory: string; // 单位: GB
    cudaVersion: string;
    description: string;
}

export interface HostStatusInUserView{
    totalDiskSize: string;
    usedDiskSize: string;
    gpuStatuses: gpuStatusInUserView[]
}

export interface gpuStatusInUserView{
    gpuName: string;
    gpuMemoryTotal: string;
    gpuMemoryUsage: string;
    gpuPowerDraw: string;
}


export interface HostStatusInAdminView{
    gpuStatuses: GPUStatus[];
    memoryProcessStatuses: ProcessStatus[];
    cpuProcessStatuses: ProcessStatus[];
    diskStatus: DiskStatus;
    memoryStatus: MemoryStatus;
}

export interface GPUProcessStatus {
    pid: string;              
    user: string;    
    time: string;
    cpu: string;
    memory: string;
    gpuMemory: string;
    command: string;       
}

export interface GPUStatus{
    index: string;            
    name: string;             

    temperatureGPU: string;   
    temperatureMemory: string; 
    fanSpeed: string;         
    
    memoryTotal: string;      
    memoryUsed: string;       
    
    utilizationGPU: string;   
    utilizationMemory: string; 
    
    powerDraw: string;        
    powerMinLimit: string;    
    powerMaxLimit: string;    
    
    processes: GPUProcessStatus[]; 
}

export interface ProcessStatus{
    user: string;
    pid: string;
    cpu: string;
    memory: string;
    status: string;
    start: string;
    command: string;
}

export interface DiskStatus{
    total: string;
    used: string;
    available: string;
    usage: string;
}

export interface MemoryStatus{
    memTotal: string;
    memFree: string;
    memAvailable: string;
    swapTotal: string;
    swapFree: string;
}
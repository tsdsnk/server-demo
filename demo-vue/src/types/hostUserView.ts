export interface HostUserView{
    ip: string;
    displayName: string;
    gpuType: string;
    gpuMemory: string;  // 单位: GB
    gpuNumber: string;
    diskMemory: string; // 单位: GB
    cudaVersion: string;
    description: string;

    status: string;
    hostAccountName: string;
    hostPassword: string;
    ports: PortMapping[];

    numberOfUser: string;
}

export interface PortMapping{
    inPort: string;
    outPort: string;
}
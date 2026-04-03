export interface HostRequest{
    ip: string;
    displayName: string;
    diskMemory: number;
    gpuType: string;
    gpuMemory: number;
    gpuNumber: number;
    cudaVersion: string;
    description: string | null;
    adminHostAccountPort: number;
    adminHostAccountName: string;
    adminHostPassword: string;
}
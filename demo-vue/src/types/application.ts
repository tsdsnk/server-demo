export interface Application{
    ip: string;
    hostAccountName: string;
    hostPassword: string;
    portsInDocker: number[];
}

export interface ApplicationInAdminView{
    userAccountName: string
    ip: string;
    hostAccountName: string;
    hostPassword: string;
    portsInDocker: PortMapping[];
    applicationStatus: string;
    lastUpdate: Date
}

export interface PortMapping{
    inPort: string;
    outPort: string;
}
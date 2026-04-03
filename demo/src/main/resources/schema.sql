drop database if exists db_server;
create database db_server character set utf8mb4 collate utf8mb4_unicode_ci;
use db_server;


create table t_user_account(
    user_account_name varchar(32) primary key ,
    user_password varchar(256) not null ,
    role int not null ,
    display_name varchar(32) not null
);

create table t_host(
    ip varchar(45) primary key ,
    display_name varchar(32) not null ,
    gpu_type varchar(64) not null ,
    gpu_memory int not null ,
    gpu_number int not null ,
    disk_memory int not null ,
    cuda_version varchar(16) not null ,
    description varchar(512) ,
    admin_host_account_port int not null ,
    admin_host_account_name varchar(32) not null ,
    admin_host_password varchar(256) not null
);

create table t_jwt(
    id int auto_increment primary key,
    user_account_name varchar(32) unique not null ,
    jwt varchar(512) not null ,
    expire_time timestamp not null ,

    constraint fk_jwt_user_account_name
        foreign key (user_account_name)
        references t_user_account(user_account_name)
        on delete cascade
        on update cascade
);


create table t_application(
    application_id int auto_increment primary key,
    user_account_name varchar(32) not null,
    ip varchar(45) not null ,
    status int not null ,
    host_account_name varchar(32) ,
    host_password varchar(32) ,
    last_update timestamp not null default current_timestamp on update current_timestamp ,

    unique key uk_account_ip (user_account_name, ip),

    constraint fk_application_account_name
        foreign key (user_account_name)
        references t_user_account(user_account_name)
        on delete cascade
        on update cascade ,

    constraint fk_ip
        foreign key (ip)
            references t_host(ip)
            on delete cascade
            on update cascade
);

create table t_application_port(
    application_id int not null ,
    port_in_docker int not null ,
    port_out_docker int ,
    unique key uk_application_port(application_id, port_in_docker),

    constraint fk_application_id
        foreign key (application_id)
        references t_application(application_id)
        on delete cascade
        on update cascade
);
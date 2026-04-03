use db_server;


-- 自动生成的admin账户，密码123456
insert into t_user_account(user_account_name, user_password, role, display_name) values
    ('admin', '$2a$10$nn/cW3ezkYnFbcgomdUOWOzdVV/y1IzV/LFMancE.UfTtl1AFoUJq', 0, 'default-admin');



insert into t_user_account(user_account_name, user_password, role, display_name) values
    ('user1', '$2a$10$nn/cW3ezkYnFbcgomdUOWOzdVV/y1IzV/LFMancE.UfTtl1AFoUJq', 1, 'user1'),
    ('user2', '$2a$10$nn/cW3ezkYnFbcgomdUOWOzdVV/y1IzV/LFMancE.UfTtl1AFoUJq', 1, 'user2');

-- insert into t_host(ip, display_name, gpu_type, gpu_memory, gpu_number, disk_memory, cuda_version, description, admin_host_account_port, admin_host_account_name, admin_host_account_password)



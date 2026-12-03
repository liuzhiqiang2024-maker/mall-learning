-- users 增加角色字段：USER 普通用户，ADMIN 管理员
ALTER TABLE users
    ADD COLUMN role varchar(20) NOT NULL  DEFAULT 'USER' COMMENT '角色：USER/ADMIN';
-- 把 tom 设为管理员，用于后续测试；jerry 保持默认的 USER
UPDATE users SET role ='ADMIN' WHERE username='tom';
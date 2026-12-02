DROP TABLE IF EXISTS login_fail;
CREATE TABLE login_fail(
    username    varchar(50) NOT NULL           COMMENT '账号，与user.username对齐',
    fail_count  int         NOT NULL DEFAULT 0 COMMENT '连续失败次数，登录成功后清零',
    lock_until  datetime    NULL               COMMENT '锁定到期时间，NULL 表示未锁定',
    update_time  datetime   NOT NULL DEFAULT CURRENT_TIMESTAMP
                                     ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (username)
)ENGINE =InnoDB DEFAULT CHARSET =utf8mb4 COMMENT='登录失败计数与锁定';
DESC login_fail;
-- DROP TABLE IF EXISTS vehicle_command;
CREATE TABLE vehicle_command
(
    id                     BIGINT            NOT NULL PRIMARY KEY COMMENT '主键（雪花算法），命令全局唯一标识，对应TSP后台数据库发送指令数据表中ID，该值重复时返回命令发送失败，因此成功保存数据到数据库后才发送命令给车辆）',
    vin                    CHAR(17)          NOT NULL COMMENT 'VIN;应符合GB16735的规定',
    command_id             INT               NOT NULL COMMENT '命令ID',
    command                VARBINARY(255)    NOT NULL COMMENT '参数项列表;根据不同命令ID分别定义',
    send_time              DATETIME COMMENT '云端命令发送时间',
    vehicle_receive_time   DATETIME COMMENT '车辆命令接收时间',
    vehicle_execute_time   DATETIME COMMENT '车辆命令执行时间',
    vehicle_execute_result INT COMMENT '车辆命令执行结果：0x00 收到命令；0x01 命令执行成功；0x02 命令执行失败；0x03 命令格式错误；0x04 命令不支持；0x05 车辆状态不满足；0x06 鉴权失败；0x07~0xfe 预留，根据需要扩展',
    create_time            DATETIME COMMENT '创建时间',
    update_time            DATETIME COMMENT '更新时间',
    revision               INT     DEFAULT 0 NOT NULL COMMENT '乐观锁',
    deleted                TINYINT DEFAULT 0 NOT NULL COMMENT '逻辑删除;（1 表示删除，0 表示未删除）'
) COMMENT = 'vehicle_command';

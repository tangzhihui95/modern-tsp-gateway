package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 基础实体对象
 */
@Data
public class BaseDO implements Serializable {
    /**
     * 主键（雪花算法）
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * VIN，应符合GB16735的规定
     */
    protected String vin;

    /**
     * 数据类型;（0x02实时数据，0x03补发数据）
     */
    protected Integer dataType;

    /**
     * 数据采集时间
     */
    protected LocalDateTime collectTime;

    /**
     * 数据插入数据库时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 逻辑删除;（1 表示删除，0 表示未删除）
     */
    @TableLogic
    private Boolean deleted;
}

package com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.BaseDO;
import lombok.*;

/**
 * 智源命令数据
 */
@TableName(value = "vehicle_zhiyuan_command")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ZhiYuanVehicleCommandDO extends BaseDO {
    private Integer dataType;
    private Integer ackType;

    private byte[] data;
}

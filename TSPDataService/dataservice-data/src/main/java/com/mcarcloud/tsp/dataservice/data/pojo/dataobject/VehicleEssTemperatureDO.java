package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * vehicle_ess_temperature;可充电储能装置温度数据
 *
 * @TableName vehicle_ess_temperature
 */
@TableName(value = "vehicle_ess_temperature")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleEssTemperatureDO extends BaseDO {
    /**
     * 可充电储能子系统个数;（N 个可充电储能装置，有效值范围：1～250，“0xFE”表示异常，“0xFF”表示无效。）
     */
    protected Integer totalNumber;

    /**
     * 可充电储能子系统号;（有效值范围：1～250）
     */
    protected Integer sequenceNumber;

    /**
     * 可充电储能温度探针个数N;（N 个温度探针，有效值范围：1～32766，“0xFF,0xFE”表示异常，“0xFF,0xFF”表示无效。）
     */
    protected Integer probeNumber;

    /**
     * 可充电储能子系统各温度探针监测到的温度值1*N;（有效值范围：0～250 （数值偏移量 40℃，表示-40℃～+210℃），最小计量单元：1℃， “0xFE”表示异常，“0xFF”表示无效。）
     */
    protected byte[] temperatures;

}
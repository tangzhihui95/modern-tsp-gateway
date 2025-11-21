package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * vehicle_extreme;极值数据
 *
 * @TableName vehicle_extreme
 */
@TableName(value = "vehicle_extreme")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleExtremeDO extends BaseDO {
    /**
     * 最高电压电池子系统号;（有效值范围：1～250，“0xFE”表示异常，“0xFF” 表示无效。）
     */
    protected Integer maxVoltageBatterySubsystem;

    /**
     * 最高电压电池单体代号;（有效值范围：1～250，“0xFE”表示异常，“0xFF” 表示无效。）
     */
    protected Integer maxVoltageBatteryCell;

    /**
     * 电池单体电压最高值;（有效值范围：0～15000（表示 0V～15V），最小计量单元： 0.001V ，“ 0xFF,0xFE ” 表示异常，“0xFF,0xFF”表示无效。）
     */
    protected Integer maxVoltageBattery;

    /**
     * 最低电压电池子系统号;（有效值范围：1～250，“0xFE”表示异常，“0xFF” 表示无效。）
     */
    protected Integer minVoltageBatterySubsystem;

    /**
     * 最低电压电池单体代号;（有效值范围：1～250，“0xFE”表示异常，“0xFF” 表示无效。）
     */
    protected Integer minVoltageBatteryCell;

    /**
     * 电池单体电压最低值;（有效值范围：0～15000（表示 0V～15V），最小计量单元： 0.001V ，“ 0xFF,0xFE ” 表示异常，“0xFF,0xFF”表示无效。）
     */
    protected Integer minVoltageBattery;

    /**
     * 最高温度子系统号;（有效值范围：1～250，“0xFE”表示异常，“0xFF” 表示无效。）
     */
    protected Integer maxTemperatureSubsystem;

    /**
     * 最高温度探针序号;（有效值范围：1～250，“0xFE”表示异常，“0xFF” 表示无效。）
     */
    protected Integer maxTemperatureProbe;

    /**
     * 最高温度值;（有效值范围：0～250（数值偏移量 40℃，表示40℃～+210 ℃），最小计量单元：1℃，“0xFE”表示异常，“0xFF”表示无效）
     */
    protected Integer maxTemperature;

    /**
     * 最低温度子系统号;（有效值范围：1～250，“0xFE”表示异常，“0xFF” 表示无效。）
     */
    protected Integer minTemperatureSubsystem;

    /**
     * 最低温度探针序号;（有效值范围：1～250，“0xFE”表示异常，“0xFF” 表示无效。）
     */
    protected Integer minTemperatureProbe;

    /**
     * 最低温度值;（有效值范围：0～250（数值偏移量 40℃，表示40℃～+210 ℃），最小计量单元：1℃，“0xFE”表示异常，“0xFF”表示无效。）
     */
    protected Integer minTemperature;

}
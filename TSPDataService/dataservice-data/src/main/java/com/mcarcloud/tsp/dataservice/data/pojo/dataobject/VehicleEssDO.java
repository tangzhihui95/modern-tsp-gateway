package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * vehicle_ess;可充电储能装置电压数
 *
 * @TableName vehicle_ess
 */
@TableName(value = "vehicle_ess")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleEssDO extends BaseDO {
    /**
     * 可充电储能子系统个数;（N 个可充电储能子系统，有效值范围：1～250，“0xFE”表示异常，“0xFF”表示无效。）
     */
    protected Integer totalNumber;

    /**
     * 可充电储能子系统号;（有效值范围：1～250）
     */
    protected Integer sequenceNumber;

    /**
     * 可充电储能子系统装置电压;（有效值范围：0～10000（表示 0V～1000V），最小计量单元：0.1V，“0xFF,0xFE”表示异常，“0xFF,0xFF”表示无效。 ）
     */
    protected Integer voltage;

    /**
     * 可充电储能子系统装置电流;（有 效 值 范 围 ： 0 ～ 20000 （ 数 值 偏 移 量1000A，表示-1000A～+1000A），最小计量单元：0.1 A，“0xFF,0xFE”表示异常，“0xFF,0xFF”表示无效。）
     */
    protected Integer current;

    /**
     * 单体电池总数;（N 个电池单体，有效值范围：1～65531，“0xFF,0xFE”表示异常，“0xFF,0xFF”表示无效。）
     */
    protected Integer batteryNumber;

    /**
     * 本帧起始电池序号;（当本帧单体个数超过 200 时，应拆分成多帧数据进行传输，有效值范围：1～65531）
     */
    protected Integer thisBatteryStartIndex;

    /**
     * 本帧单体电池总数M;（本帧单体总数 m;有效值范围：1～200）
     */
    protected Integer thisBatteryNumber;

    /**
     * 单体电池电压值2*M;（有效值范围：0～60000（表示 0V～60.000V），最小计量单元：0.001V，单体电池电压个数等于本帧单体电池总数 m，“0xFF,0xFE”表示异常，“0xFF,0xFF”表示无效 ）
     */
    protected byte[] thisBatteryVoltages;

}
package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.jetbrains.annotations.Nullable;

/**
 * vehicle_alert;报警数据
 *
 * @TableName vehicle_alert
 */
@TableName(value = "vehicle_alert")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleAlertDO extends BaseDO {
    /**
     * 最高报警等级;（在当前发生的通用报警中，级别最高的报警所处于的等级。有效值范围：0～3，“0”表示无故障；“1”表示 1 级故障，指代不影响车辆正常行驶的故障；“2”表示 2 级故障，指代影响车辆性能，需驾驶员限制行驶的故障；“3”表示 3 级故障，为最高级别故障，指代驾驶员应立即停车处理或请求救援的故障； “0xFE”表示异常，“0xFF”表示无效。）
     */
    protected Integer maxAlarmLevel;

    /**
     * 通用报警标志;（通用报警标志位定义见表 18）
     */
    protected Integer generalAlarmSign;

    /**
     * 可充电储能装置故障总数 N1;（N1 个可充电存储装置故障，有效值范围：0～252，“0xFE” 表示异常，“0xFF”表示无效。）
     */
    protected Integer essTotalFault;

    /**
     * 可充电储能装置故障代码列表4×N1;（可充电储能装置故障个数等于可充电储能装置故障总数 N1。见可充电储能装置故障代码列表。）
     */
    @Nullable
    protected byte[] essFaultCodes;

    /**
     * 驱动电机故障总数N2;（N2个驱动电机故障，有效值范围：0～252，“0xFE”表示异常，“0xFF”表示无效。）
     */
    protected Integer driveMotorTotalFault;

    /**
     * 驱动电机故障代码列表4×N2;（电机故障个数等于电机故障总数N2。 见驱动电机故障代码列表。）
     */
    @Nullable
    protected byte[] driveMotorFaultCodes;

    /**
     * 发动机故障总数N3;（A2001 固定传 0。 因为汽车是电动汽车，无燃油发动机，所以无此项数据）
     */
    protected Integer engineTotalFault;

    /**
     * 发动机故障列表;（无数据，因为汽车是电动汽车，无燃油发动机，所以无此项数据）
     */
    @Nullable
    protected byte[] engineFaultCodes;


    /**
     * 其他故障总数N4;（N4个其他故障，有效值范围：0～252，“0xFE”表示异常，“0xFF”表示无效。）
     */
    protected Integer otherTotalFault;

    /**
     * 其他故障代码列表;（故障个数等于故障总数 N4 。见其他系统故障代码列表。）
     */
    @Nullable
    protected byte[] otherFaultCodes;

}
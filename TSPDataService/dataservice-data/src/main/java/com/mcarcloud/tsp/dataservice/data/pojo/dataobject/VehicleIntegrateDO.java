package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * vehicle_integrate;整车数据
 *
 * @TableName vehicle_integrate
 */
@TableName(value = "vehicle_integrate")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleIntegrateDO extends BaseDO {
    /**
     * 车辆状态;（0x01：车辆启动状态；0x02：熄火；0x03：其他状态；0xFE：表示异常，0xFF：表示无效。）
     */
    protected Integer vehicleState;

    /**
     * 充电状态;（0x01：停车充电；0x02：行使充电；0x03：未充电状态；0x04：充电完成；0xFE：表示异常，0xFF： 表示无效）
     */
    protected Integer chargeState;

    /**
     * 运行模式;（0x01: 纯电；0x02：混动；0x03：燃油；0xFE：表示异常；0xFF：表示无效）
     */
    protected Integer runMode;

    /**
     * 车速;（有效值范围：0～2200（表示 0 km/h～220 km/h），最小计量单元：0.1km/h，“0xFF,0xFE”表示异常，“0xFF,0xFF”表示无效。）
     */
    protected Integer speed;

    /**
     * 里程;（有效值范围：0～9999999（表示 0km～999999.9km），最小计量单元：0.1km。“0xFF, 0xFF, 0xFF,0xFE” 表示异常，“0xFF,0xFF,0 xFF,0xFF”表示无效。）
     */
    protected Integer mileage;

    /**
     * 总电压;（有效值范围：0～10000（表示 0 V～1000V），最小计量单元：0.1V，“0xFF,0xFE”表示异常，“0xFF,0xFF”表示无效。）
     */
    protected Integer totalVoltage;

    /**
     * 总电流;（有效值范围：0～20000（偏移量 1000A，表示1000A～+1000A），最小计量单元：0.1A，“0xFF,0xFE”表示异常，“0xFF,0xFF”表示无效。）
     */
    protected Integer totalCurrent;

    /**
     * 剩余电量;（有效值范围：0～100（表示 0%～100%），最小计量单元：1%，“0xFE”表示异常，“0xFF”表示无效。）
     */
    protected Integer soc;

    /**
     * DC-DC 状态;（0x01：工作；0x02：断开，0xFE：表示异常，0xFF： 表示无效。）
     */
    protected Integer dcDcState;

    /**
     * 档位
     */
    protected Integer gear;

    /**
     * 绝缘电阻;（有效范围 0~60000（表示 0KΩ~60000KΩ），最小计量单元：1KΩ ）
     */
    protected Integer insulationResistance;

    /**
     * 加速踏板状态;（有效值范围:0~100( 表示 0 %~100%)，最小计量单元:1%，"0xFE"表示异常，"0xFF"表示无效）
     */
    protected Integer acceleratorPedalPosition;

    /**
     * 制动踏板状态;（有效值范围:0-100 表示 0%-100%) ，最小计量单元:1% ,"0"表示制动关的状态;在无具体行程值情况下，用"0x55" 即"101"表示制动有效状态，"0xFE"表示异常， "0xFF"表示无效）
     */
    protected Integer brakePedalPosition;

}
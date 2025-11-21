package com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.BaseDO;
import lombok.*;

/**
 * 智源车身状态上报数据（0x11）
 */
@TableName(value = "vehicle_zhiyuan_status")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ZhiYuanVehicleStatusDO extends BaseDO {
    /**
     * 流水号;（WORD，从1开始）
     */
    private Integer sequenceNumber;
    /**
     * 参数项总数;（BYTE）
     */
    private Integer parameterCount;
    /**
     * 车辆状态;（BYTE；参数ID=0x01；0x00=熄火，0x01=启动）
     */
    private Integer runningState;
    /**
     * 车辆充电状态;车辆充电状态（BYTE；参数ID=0x02；0x00=未充电，0x01=充电中，0x02=充电完成）
     */
    private Integer chargingState;
    /**
     * 电量;电量（WORD；参数ID=0x03；精度1，单位%）
     */
    private Integer soc;
    /**
     * 续驶里程;续驶里程（WORD；参数ID=0x04；精度1，单位KM）
     */
    private Integer drivingRange;
    /**
     * 剩余充电时间;剩余充电时间（WORD；参数ID=0x05；精度1，单位min）
     */
    private Integer remainingChargingTime;
    /**
     * 累计里程;累计里程（DWORD；参数ID=0x06；数度0.1，单位KM）
     */
    private Integer accumulatedMileage;
    /**
     * 中控锁状态;中控锁状态（BYTE；参数ID=0x07；0x00=Unlocked，0x01=Single point Entry，0x02=Interior Locked，0x03=Exterior Locked，0x04-0x06=Reserved，0x07=Unknown）
     */
    private Integer centralLockingSystemState;
    /**
     * 左前门状态;左前门状态（BYTE；参数ID=0x08；0x00=CLose，0x01=Open）
     */
    private Integer leftFrontDoorState;
    /**
     * 右前门状态;右前门状态（BYTE；参数ID=0x09；0x00=CLose，0x01=Open）
     */
    private Integer rightFrontDoorState;
    /**
     * 左后门状态;左后门状态（BYTE；参数ID=0x0A；0x00=CLose，0x01=Open）
     */
    private Integer leftRearDoorState;
    /**
     * 右后门状态;右后门状态（BYTE；参数ID=0x0B；0x00=CLose，0x01=Open）
     */
    private Integer rightRearDoorState;
    /**
     * 发动机舱门状态;发动机舱门状态（BYTE；参数ID=0x0C；0x00=CLose，0x01=Open）
     */
    private Integer engineCompartmentDoorState;
    /**
     * 行李舱门状态;行李舱门状态（BYTE；参数ID=0x0D；0x00=CLose，0x01=Open）
     */
    private Integer luggageCompartmentDoorState;
    /**
     * 左前窗状态;左前窗状态（BYTE；参数ID=0x0E；0x00=全部关闭，0x01=开度25%，0x02=开度50%，0x03=开度75%，0x04=开度100%）
     */
    private Integer leftFrontWindowState;
    /**
     * 右前窗状态;右前窗状态（BYTE；参数ID=0x0F；0x00=全部关闭，0x01=开度25%，0x02=开度50%，0x03=开度75%，0x04=开度100%）
     */
    private Integer rightFrontWindowState;
    /**
     * 左后窗状态;左后窗状态（BYTE；参数ID=0x10；0x00=全部关闭，0x01=开度25%，0x02=开度50%，0x03=开度75%，0x04=开度100%）
     */
    private Integer leftRearWindowState;
    /**
     * 右后窗状态;右后窗状态（BYTE；参数ID=0x11；0x00=全部关闭，0x01=开度25%，0x02=开度50%，0x03=开度75%，0x04=开度100%）
     */
    private Integer rightRearWindowState;
    /**
     * 左前轮胎压状态;左前轮胎压状态（BYTE；参数ID=0x12；0x00=No Warning，0x01=Over High Warning，0x02=Over Low Warning，0x03=Quick Leakage，0x04=Lost Sensor，0x05=Sensor Battery Low，0x06=Sensor Fault）
     */
    private Integer leftFrontTirePressureState;
    /**
     * 右前轮胎压状态;右前轮胎压状态（BYTE；参数ID=0x13；0x00=No Warning，0x01=Over High Warning，0x02=Over Low Warning，0x03=Quick Leakage，0x04=Lost Sensor，0x05=Sensor Battery Low，0x06=Sensor Fault）
     */
    private Integer rightFrontTirePressureState;
    /**
     * 左后轮胎压状态;左后轮胎压状态（BYTE；参数ID=0x14；0x00=No Warning，0x01=Over High Warning，0x02=Over Low Warning，0x03=Quick Leakage，0x04=Lost Sensor，0x05=Sensor Battery Low，0x06=Sensor Fault）
     */
    private Integer leftRearTirePressureState;
    /**
     * 右后轮胎压状态;右后轮胎压状态（BYTE；参数ID=0x15；0x00=No Warning，0x01=Over High Warning，0x02=Over Low Warning，0x03=Quick Leakage，0x04=Lost Sensor，0x05=Sensor Battery Low，0x06=Sensor Fault）
     */
    private Integer rightRearTirePressureState;
    /**
     * 空调状态;空调状态（BYTE；参数ID=0x16；0x00=OFF，0x01=ON）
     */
    private Integer airConditinerState;
    /**
     * 空调目标温度;空调目标温度（BYTE；参数ID=0x17；精度0.5，单位°C）
     */
    private Integer airConditinerTargetTemperature;
    /**
     * 主驾座椅加热状态;主驾座椅加热状态（BYTE；参数ID=0x18；0x00=OFF，0x01=ON）
     */
    private Integer driverSeatHeaterState;
    /**
     * 副驾座椅加热状态;副驾座椅加热状态（BYTE；参数ID=0x19；0x00=OFF，0x01=ON）
     */
    private Integer passengerSeatState;
    /**
     * 12V蓄电池电压;12V蓄电池电压（BYTE；参数ID=0x1A；精度0.01，单位Ⅴ）
     */
    private Integer batteryVoltage;
    /**
     * 整车休眠状态;整车休眠状态（BYTE；参数ID=0x1B；0x00=未休眠，0x01=已休眠）
     */
    private Integer sleepingState;
}

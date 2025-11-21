package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * vehicle_login
 *
 * @TableName vehicle_login
 */
@TableName(value = "vehicle_login")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleLoginDO extends BaseDO {
    /**
     * 登入时间
     */
    protected LocalDateTime loginTime;

    /**
     * 登入流水号;（每次登入，流水号加1。从1开始循环累加，最大值为65531，循环周期为天）
     */
    protected Integer sequenceNumber;

    /**
     * SIM卡ICCID
     */
    protected String iccid;

    /**
     * 可充电储能子系统n
     */
    protected Integer essNumber;

    /**
     * 可充电储能系统编码长度m
     */
    protected Integer essCodeLength;

    /**
     * 可充电储能系统编码n*m
     */
    protected String essCodes;

}
package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * vehicle_logout
 *
 * @TableName vehicle_logout
 */
@TableName(value = "vehicle_logout")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleLogoutDO extends BaseDO {
    /**
     * 登出时间
     */
    protected LocalDateTime logoutTime;

    /**
     * 登出流水号;（登出流水号与当时登入流水号一致）
     */
    protected Integer sequenceNumber;
}
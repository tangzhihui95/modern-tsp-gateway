package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class PlatformLoginDO extends BaseDO {

    /**
     * (0-5)登入时间
     */
    protected LocalDateTime loginTime;

    /**
     * (6-7)下级平台每登入一次，登人流水号自动加1，从1开始循环累加，最大值为65531，循环周期为天
     */
    protected Integer sequenceNumber;

    /**
     * (40)数据加密方式(21),0x01：数据不加密；0x02：数据经过RSA算法加密；0x03:数据经过AES128位算法加；“0xFE”表示异常，“0xFF”表示无效，其他预留
     */
    protected Integer encryptionMethod;
}

package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class PlatformLogoutDO extends BaseDO {
    /**
     * (0-5)登出时间
     */
    protected LocalDateTime logoutTime;

    /**
     * (6-7)登出流水号（登出流水号与当时登入流水号一致）
     */
    protected Integer sequenceNumber;
}

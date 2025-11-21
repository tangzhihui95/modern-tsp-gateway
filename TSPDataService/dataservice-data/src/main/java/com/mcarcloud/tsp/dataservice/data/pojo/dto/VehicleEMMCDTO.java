package com.mcarcloud.tsp.dataservice.data.pojo.dto;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.nio.ByteOrder;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class VehicleEMMCDTO implements Serializable {
    private static final long serialVersionUID = 7683876321779849745L;

    /**
     * 存储容量数据更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 存储容量（字节）
     */
    private Integer capacity;

    /**
     * 已使用的存储容量（字节）
     */
    private Integer usedCapacity;

    /**
     * data解析错误可能会抛出异常
     * @param bytes
     */
    public VehicleEMMCDTO(byte[] bytes) {
//        Assert.isTrue(bytes != null && bytes.length == 14);

        this.updateTime = DataUtil.bytesToDate(bytes, 0);
        this.capacity = ByteUtil.bytesToInt(bytes, 6, ByteOrder.BIG_ENDIAN);
        this.usedCapacity = ByteUtil.bytesToInt(bytes, 10, ByteOrder.BIG_ENDIAN);
    }
}

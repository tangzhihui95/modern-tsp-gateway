package com.mcarcloud.tsp.dataservice.data.pojo;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleGpsDO;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.nio.ByteOrder;
import java.time.LocalDateTime;

@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
public class VehicleGps extends VehicleGpsDO {
    private static final long serialVersionUID = -3476494500740202642L;
    public static final int DATA_LENGTH = 9;

    /**
     * data解析错误可能会抛出异常
     *
     * @param data
     * @param offset
     * @param vin
     * @param dataType
     * @param collectTime
     */
    public VehicleGps(byte[] data, int offset, String vin, Integer dataType, LocalDateTime collectTime) {
//        assert null != data && data.length - offset >= DATA_LENGTH;

        this.vin = vin;
        this.dataType = dataType;
        this.collectTime = collectTime;

        this.gpsType = Byte.toUnsignedInt(data[offset]);
        this.longitude = ByteUtil.bytesToInt(data, offset + 1, ByteOrder.BIG_ENDIAN);
        this.latitude = ByteUtil.bytesToInt(data, offset + 5, ByteOrder.BIG_ENDIAN);

    }
}
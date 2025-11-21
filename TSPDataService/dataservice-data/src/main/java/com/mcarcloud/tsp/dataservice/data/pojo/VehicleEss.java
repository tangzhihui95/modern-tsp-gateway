package com.mcarcloud.tsp.dataservice.data.pojo;

import cn.hutool.core.util.ByteUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleEssDO;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.Nullable;

import java.nio.ByteOrder;
import java.time.LocalDateTime;
import java.util.Arrays;

@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
public class VehicleEss extends VehicleEssDO {
    private static final long serialVersionUID = -7141469240107263732L;
    public static final int DATA_MIN_LENGTH = 10;

    @JsonIgnore
    @Nullable
    public Integer getDataLength() {
        if (null == thisBatteryNumber || null == thisBatteryNumber) {
            return null;
        } else {
            return 10 + (2 * thisBatteryNumber);
        }
    }

    /**
     * data解析错误可能会抛出异常
     *
     * @param data
     * @param offset
     * @param vin
     * @param dataType
     * @param collectTime
     * @param totalNumber
     */
    public VehicleEss(byte[] data, int offset, String vin, Integer dataType, LocalDateTime collectTime, int totalNumber) {
//        assert null != data && data.length - offset >= DATA_MIN_LENGTH;

        this.vin = vin;
        this.dataType = dataType;
        this.collectTime = collectTime;

        this.totalNumber = totalNumber;

        this.sequenceNumber = Byte.toUnsignedInt(data[offset]);
        this.voltage = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 1, ByteOrder.BIG_ENDIAN));
        this.current = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 3, ByteOrder.BIG_ENDIAN));
        this.batteryNumber = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 5, ByteOrder.BIG_ENDIAN));
        this.thisBatteryStartIndex = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 7, ByteOrder.BIG_ENDIAN));
        this.thisBatteryNumber = Byte.toUnsignedInt(data[offset + 9]);
        this.thisBatteryVoltages = this.thisBatteryNumber > 0 ? Arrays.copyOfRange(data, offset + 10, offset + 10 + 2 * this.thisBatteryNumber) : null;
    }
}
package com.mcarcloud.tsp.dataservice.data.pojo;

import cn.hutool.core.util.ByteUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleEssTemperatureDO;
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
public class VehicleEssTemperature extends VehicleEssTemperatureDO {
    private static final long serialVersionUID = 9213851371311122090L;
    public static final int DATA_MIN_LENGTH = 3;

    @JsonIgnore
    @Nullable
    public Integer getDataLength() {
        if (null == probeNumber || null == temperatures) {
            return null;
        } else {
            return 3 + (1 * probeNumber);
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
    public VehicleEssTemperature(byte[] data, int offset, String vin, Integer dataType, LocalDateTime collectTime, int totalNumber) {
//        assert null != data && data.length - offset >= DATA_MIN_LENGTH;

        this.vin = vin;
        this.dataType = dataType;
        this.collectTime = collectTime;

        this.totalNumber = totalNumber;

        this.sequenceNumber = Byte.toUnsignedInt(data[offset]);
        this.probeNumber = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 1, ByteOrder.BIG_ENDIAN));
        this.temperatures = this.probeNumber > 0 ? Arrays.copyOfRange(data, offset + 3, offset + 3 + 1 * this.probeNumber) : null;
    }
}
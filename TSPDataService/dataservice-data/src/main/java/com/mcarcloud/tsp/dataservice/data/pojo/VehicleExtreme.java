package com.mcarcloud.tsp.dataservice.data.pojo;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleExtremeDO;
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
public class VehicleExtreme extends VehicleExtremeDO {
    private static final long serialVersionUID = 6422563650876972273L;
    public static final int DATA_LENGTH = 14;

    /**
     * data解析错误可能会抛出异常
     *
     * @param data
     * @param offset
     * @param vin
     * @param dataType
     * @param collectTime
     */
    public VehicleExtreme(byte[] data, int offset, String vin, Integer dataType, LocalDateTime collectTime) {
//        assert null != data && data.length - offset >= DATA_LENGTH;

        this.vin = vin;
        this.dataType = dataType;
        this.collectTime = collectTime;

        this.maxVoltageBatterySubsystem = Byte.toUnsignedInt(data[offset]);
        this.maxVoltageBatteryCell = Byte.toUnsignedInt(data[offset + 1]);
        this.maxVoltageBattery = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 2, ByteOrder.BIG_ENDIAN));
        this.minVoltageBatterySubsystem = Byte.toUnsignedInt(data[offset + 4]);
        this.minVoltageBatteryCell = Byte.toUnsignedInt(data[offset + 5]);
        this.minVoltageBattery = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 6, ByteOrder.BIG_ENDIAN));

        this.maxTemperatureSubsystem = Byte.toUnsignedInt(data[offset + 8]);
        this.maxTemperatureProbe = Byte.toUnsignedInt(data[offset + 9]);
        this.maxTemperature = Byte.toUnsignedInt(data[offset + 10]);
        this.minTemperatureSubsystem = Byte.toUnsignedInt(data[offset + 11]);
        this.minTemperatureProbe = Byte.toUnsignedInt(data[offset + 12]);
        this.minTemperature = Byte.toUnsignedInt(data[offset + 13]);

    }
}
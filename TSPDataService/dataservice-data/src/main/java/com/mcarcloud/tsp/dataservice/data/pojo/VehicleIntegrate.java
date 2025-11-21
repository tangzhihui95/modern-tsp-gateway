package com.mcarcloud.tsp.dataservice.data.pojo;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleIntegrateDO;
import lombok.*;

import java.nio.ByteOrder;
import java.time.LocalDateTime;

@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
public class VehicleIntegrate extends VehicleIntegrateDO {
    private static final long serialVersionUID = -7605237340006669920L;
    public static final int DATA_LENGTH = 20;

    /**
     * data解析错误可能会抛出异常
     * @param data
     * @param offset
     * @param vin
     * @param dataType
     * @param collectTime
     */
    public VehicleIntegrate(byte[] data, int offset, String vin, Integer dataType, LocalDateTime collectTime) {
//        assert null != data && data.length - offset >= DATA_LENGTH;

        this.vin = vin;
        this.dataType = dataType;
        this.collectTime = collectTime;

        this.vehicleState = Byte.toUnsignedInt(data[offset]);
        this.chargeState = Byte.toUnsignedInt(data[offset + 1]);
        this.runMode = Byte.toUnsignedInt(data[offset + 2]);
        this.speed = Short.toUnsignedInt(ByteUtil.bytesToShort(data,offset + 3, ByteOrder.BIG_ENDIAN));
        this.mileage = ByteUtil.bytesToInt(data,offset + 5, ByteOrder.BIG_ENDIAN);
        this.totalVoltage = Short.toUnsignedInt(ByteUtil.bytesToShort(data,offset + 9, ByteOrder.BIG_ENDIAN));
        this.totalCurrent = Short.toUnsignedInt(ByteUtil.bytesToShort(data,offset + 11, ByteOrder.BIG_ENDIAN));
        this.soc =  Byte.toUnsignedInt(data[offset + 13]);
        this.dcDcState =  Byte.toUnsignedInt(data[offset + 14]);
        this.gear =  Byte.toUnsignedInt(data[offset + 15]);
        this.insulationResistance = Short.toUnsignedInt(ByteUtil.bytesToShort(data,offset + 16, ByteOrder.BIG_ENDIAN));
        this.acceleratorPedalPosition =  Byte.toUnsignedInt(data[offset + 18]);
        this.brakePedalPosition =  Byte.toUnsignedInt(data[offset + 19]);
    }
}
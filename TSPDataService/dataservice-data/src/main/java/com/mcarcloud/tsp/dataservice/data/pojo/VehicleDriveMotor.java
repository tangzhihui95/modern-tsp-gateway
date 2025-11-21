package com.mcarcloud.tsp.dataservice.data.pojo;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleDriveMotorDO;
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
public class VehicleDriveMotor extends VehicleDriveMotorDO {
    private static final long serialVersionUID = -6100646464639032439L;
    public static final int DATA_LENGTH = 12;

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
    public VehicleDriveMotor(byte[] data, int offset, String vin, Integer dataType, LocalDateTime collectTime, int totalNumber) {
//        assert null != data && data.length - offset >= DATA_LENGTH;

        this.vin = vin;
        this.dataType = dataType;
        this.collectTime = collectTime;

        this.totalNumber = totalNumber;

        this.sequenceNumber = Byte.toUnsignedInt(data[offset]);
        this.state = Byte.toUnsignedInt(data[offset + 1]);
        this.controllerTemperature = Byte.toUnsignedInt(data[offset + 2]);
        this.rotateSpeed = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 3, ByteOrder.BIG_ENDIAN));
        this.torque = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 5, ByteOrder.BIG_ENDIAN));
        this.temperature = Byte.toUnsignedInt(data[offset + 7]);
        this.controllerInputVoltage = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 8, ByteOrder.BIG_ENDIAN));
        this.controllerDcBusCurrent = Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 10, ByteOrder.BIG_ENDIAN));
    }
}
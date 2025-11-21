package com.mcarcloud.tsp.dataservice.data.pojo;

import cn.hutool.core.util.ByteUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleAlertDO;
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
public class VehicleAlert extends VehicleAlertDO {
    private static final long serialVersionUID = 4326448685193837906L;
    public static final int DATA_MIN_LENGTH = 9;

    @JsonIgnore
    @Nullable
    public Integer getDataLength() {
        if (null == essTotalFault || null == driveMotorTotalFault || null == engineTotalFault || null == otherTotalFault) {
            return null;
        } else {
            return 9 + (4 * essTotalFault) + (4 * driveMotorTotalFault) + (4 * engineTotalFault) + (4 * otherTotalFault);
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
     */
    public VehicleAlert(byte[] data, int offset, String vin, Integer dataType, LocalDateTime collectTime) {
//        assert null != data && data.length - offset >= DATA_MIN_LENGTH;

        this.vin = vin;
        this.dataType = dataType;
        this.collectTime = collectTime;

        this.maxAlarmLevel = Byte.toUnsignedInt(data[offset]);
        this.generalAlarmSign = ByteUtil.bytesToInt(data, offset + 1, ByteOrder.BIG_ENDIAN);

        offset += 5;
        this.essTotalFault = Byte.toUnsignedInt(data[offset]);
        this.essFaultCodes = this.essTotalFault > 0 ? Arrays.copyOfRange(data, offset + 1, offset + 1 + (4 * this.essTotalFault)) : null;

        offset += 1 + (4 * this.essTotalFault);
        this.driveMotorTotalFault = Byte.toUnsignedInt(data[offset]);
        this.driveMotorFaultCodes = this.driveMotorTotalFault > 0 ? Arrays.copyOfRange(data, offset + 1, offset + 1 + (4 * this.driveMotorTotalFault)) : null;

        offset += 1 + (4 * this.driveMotorTotalFault);
        this.engineTotalFault = Byte.toUnsignedInt(data[offset]);
        this.engineFaultCodes = this.engineTotalFault > 0 ? Arrays.copyOfRange(data, offset + 1, offset + 1 + (4 * this.engineTotalFault)) : null;

        offset += 1 + (4 * this.engineTotalFault);
        this.otherTotalFault = Byte.toUnsignedInt(data[offset]);
        this.otherFaultCodes = this.otherTotalFault > 0 ? Arrays.copyOfRange(data, offset + 1, offset + 1 + (4 * this.otherTotalFault)) : null;
    }
}
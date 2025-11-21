package com.mcarcloud.tsp.dataservice.data.pojo;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleLoginDO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.*;

import java.nio.ByteOrder;
import java.time.LocalDateTime;

@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
//@JsonTypeInfo(use = JsonTypeInfo.Id.NONE)
public class VehicleLogin extends VehicleLoginDO {
    private static final long serialVersionUID = 7783882512168292695L;
    public static final int DATA_MIN_LENGTH = 30;

    /**
     * data解析错误可能会抛出异常
     * @param data
     * @param vin
     * @param dataType
     */
    public VehicleLogin(byte[] data, String vin, Integer dataType) {
//        assert null != data && data.length >= DATA_MIN_LENGTH;

        this.vin = vin;
        this.dataType = dataType;

        LocalDateTime collectTime = DataUtil.bytesToDate(data, 0);
        this.collectTime = collectTime;
        this.loginTime = collectTime;

        this.sequenceNumber = Short.toUnsignedInt(ByteUtil.bytesToShort(data, 6, ByteOrder.BIG_ENDIAN));
        this.iccid = new String(data, 8, 20);
        this.essNumber = Byte.toUnsignedInt(data[28]);
        this.essCodeLength = Byte.toUnsignedInt(data[29]);
        this.essCodes = data.length > 30 ? new String(data, 30, data.length - 30) : "";
    }

}
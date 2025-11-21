package com.mcarcloud.tsp.dataservice.data.pojo;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleLogoutDO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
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
public class VehicleLogout extends VehicleLogoutDO {
    private static final long serialVersionUID = -1623586528083103609L;
    public static final int DATA_LENGTH = 8;

    /**
     * data解析错误可能会抛出异常
     *
     * @param data
     * @param vin
     * @param dataType
     */
    public VehicleLogout(byte[] data, String vin, Integer dataType) {
//        assert null != data && data.length == DATA_LENGTH;

        this.vin = vin;
        this.dataType = dataType;

        LocalDateTime collectTime = DataUtil.bytesToDate(data, 0);
        this.collectTime = collectTime;
        this.logoutTime = collectTime;

        this.sequenceNumber = Short.toUnsignedInt(ByteUtil.bytesToShort(data, 6, ByteOrder.BIG_ENDIAN));
    }
}
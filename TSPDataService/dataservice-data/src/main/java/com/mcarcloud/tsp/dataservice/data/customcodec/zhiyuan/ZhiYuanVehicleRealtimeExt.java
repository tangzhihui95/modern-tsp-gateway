package com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleRealtimeExtDO;

import java.io.Serializable;
import java.nio.ByteOrder;
import java.time.LocalDateTime;

public class ZhiYuanVehicleRealtimeExt implements Serializable {
    private static final long serialVersionUID = 6524215654489656076L;

    private final ZhiYuanVehicleRealtimeExtDO objDO;

    public static ZhiYuanVehicleRealtimeExtDO decode(byte[] data, int offset, String vin, Integer dataType, LocalDateTime collectTime) {
        try {
            ZhiYuanVehicleRealtimeExtDO objDO = new ZhiYuanVehicleRealtimeExtDO();

            objDO.setVin(vin);
            objDO.setDataType(dataType);
            objDO.setCollectTime(collectTime);

            objDO.setDataLength(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset, ByteOrder.BIG_ENDIAN)));
            objDO.setDirection(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 2, ByteOrder.BIG_ENDIAN)));
            objDO.setGradient(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 4, ByteOrder.BIG_ENDIAN)));
            objDO.setDischargeEnergy(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 6, ByteOrder.BIG_ENDIAN)));
            objDO.setFeedbackEnergy(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 8, ByteOrder.BIG_ENDIAN)));

            return objDO;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ZhiYuanVehicleRealtimeExt(ZhiYuanVehicleRealtimeExtDO objDO) {
        this.objDO = objDO;
    }

    public int getDirection() {
        if (0xFFFE == this.objDO.getDirection()) {
            return 0xFFFE;  //表示异常
        } else if (0xFFFF == this.objDO.getDirection()) {
            return 0xFFFF;  //表示无效
        } else {
            return this.objDO.getDirection();
        }
    }

    public int getGradient() {
        if (0xFFFE == this.objDO.getDirection()) {
            return 0xFFFE;  //表示异常
        } else if (0xFFFF == this.objDO.getDirection()) {
            return 0xFFFF;  //表示无效
        } else {
            return this.objDO.getGradient() - 30;
        }
    }

    public double getDischargeEnergy() {
        if (0xFFFE == this.objDO.getDirection()) {
            return 0xFFFE;  //表示异常
        } else if (0xFFFF == this.objDO.getDirection()) {
            return 0xFFFF;  //表示无效
        } else {
            return this.objDO.getDischargeEnergy() * 0.1;
        }
    }

    public double getFeedbackEnergy() {
        if (0xFFFE == this.objDO.getDirection()) {
            return 0xFFFE;  //表示异常
        } else if (0xFFFF == this.objDO.getDirection()) {
            return 0xFFFF;  //表示无效
        } else {
            return this.objDO.getFeedbackEnergy() * 0.1;
        }
    }
}

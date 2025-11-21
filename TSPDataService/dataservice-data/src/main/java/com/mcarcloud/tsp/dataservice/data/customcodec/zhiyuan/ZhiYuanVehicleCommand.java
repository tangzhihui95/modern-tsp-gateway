package com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan;

import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleCommandDO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ZhiYuanVehicleCommand implements Serializable {

    private static final long serialVersionUID = 6525356893904684158L;

    private final ZhiYuanVehicleCommandDO objDO;

    public static ZhiYuanVehicleCommandDO decode(byte[] data, int offset, String vin, Integer dataType, Integer ackType) {
        try {
            ZhiYuanVehicleCommandDO objDO = new ZhiYuanVehicleCommandDO();

            objDO.setVin(vin);
            objDO.setDataType(dataType);
            objDO.setAckType(ackType);
            LocalDateTime collectTime = DataUtil.bytesToDate(data, offset);
            objDO.setCollectTime(collectTime);
            objDO.setData(data);

            return objDO;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ZhiYuanVehicleCommand(ZhiYuanVehicleCommandDO objDO) {
        this.objDO = objDO;
    }

}

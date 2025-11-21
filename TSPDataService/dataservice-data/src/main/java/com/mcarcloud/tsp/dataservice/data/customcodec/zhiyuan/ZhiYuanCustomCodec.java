package com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mcarcloud.tsp.dataservice.data.constant.DataCategoryEnum;
import com.mcarcloud.tsp.dataservice.data.constant.DataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.customcodec.BaseCustomCodec;
import com.mcarcloud.tsp.dataservice.data.customcodec.CustomObjectWrapper;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleRealtimeExtDO;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleStatusDO;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleTboxSettingsDO;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.ZhiYuanVehicleRealtimeExtService;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.ZhiYuanVehicleStatusService;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.ZhiYuanVehicleTboxSettingsService;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.impl.ZhiYuanVehicleRealtimeExtServiceImpl;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.impl.ZhiYuanVehicleStatusServiceImpl;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.impl.ZhiYuanVehicleTboxSettingsServiceImpl;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 智源自定义数据编解码器
 */
public class ZhiYuanCustomCodec extends BaseCustomCodec {
    public static final int X11 = 0x11;
    public static final int X92 = 0x92;
    public static final int X12 = 0x12;
    public static final int X08 = 0x08;
    public static final int X80 = 0x80;
    public static final int X81 = 0x81;
    public static final int X82 = 0x82;

    private static final ZhiYuanVehicleRealtimeExtService zhiYuanVehicleRealtimeExtService = new ZhiYuanVehicleRealtimeExtServiceImpl();
    private static final ZhiYuanVehicleStatusService zhiYuanVehicleStatusService = new ZhiYuanVehicleStatusServiceImpl();
    private static final ZhiYuanVehicleTboxSettingsService zhiYuanVehicleTboxSettingsService = new ZhiYuanVehicleTboxSettingsServiceImpl();

    /**
     * @param data        只包含数据单元
     * @param offset
     * @param vin
     * @param dataType
     * @param collectTime
     * @return
     */
    @Override
    public CustomObjectWrapper decode(byte[] data, int offset, String vin, Integer dataType, Integer ackType, LocalDateTime collectTime) {

        try {
            switch (dataType) {
                case DataTypeEnum.REAL_TIME_DATA:
                case DataTypeEnum.HISTORICAL_DATA: {
                    if (ackType == 0xFE) {
                        switch (data[offset]) {
                            case (byte) 0x80:  //智源车辆实时信息自定义数据
                            {
                                ZhiYuanVehicleRealtimeExtDO decodedObjectDO = ZhiYuanVehicleRealtimeExt.decode(data, offset + 1, vin, dataType, collectTime);
                                ZhiYuanVehicleRealtimeExt decodedObject = new ZhiYuanVehicleRealtimeExt(ZhiYuanVehicleRealtimeExt.decode(data, offset + 1, vin, dataType, collectTime));
                                byte[] encodedData = Arrays.copyOfRange(data, offset + 1, offset + 1 + (decodedObjectDO != null ? decodedObjectDO.getDataLength() + 2 : 0));
                                IService service = zhiYuanVehicleRealtimeExtService;

                                return new CustomObjectWrapper(DataCategoryEnum.STORE, vin, dataType, ackType, collectTime, encodedData, decodedObjectDO, decodedObject, service);
                            }
                            default: {
                                return null;
                            }
                        }
                    } else {
                        return null;
                    }
                }
                case X11:  //智源车辆实时信息自定义数据
                {
                    if (ackType == 0xFE) {
                        ZhiYuanVehicleStatusDO decodedObjectDO = ZhiYuanVehicleStatus.decode(data, offset, vin, dataType);
                        ZhiYuanVehicleStatus decodedObject = new ZhiYuanVehicleStatus(ZhiYuanVehicleStatus.decode(data, offset, vin, dataType));
                        byte[] encodedData = Arrays.copyOfRange(data, offset, offset + data.length);
                        IService service = zhiYuanVehicleStatusService;
                        return new CustomObjectWrapper(DataCategoryEnum.STORE, vin, dataType, ackType, collectTime, encodedData, decodedObjectDO, decodedObject, service);
                    } else {
                        return null;
                    }
                }

                case X80: {
                    if (ackType == 0x01) {
                        ZhiYuanVehicleTboxSettingsDO decodedObjectDO = ZhiYuanVehicleTboxSettings.decode(data, vin, dataType, ackType);
                        ZhiYuanVehicleTboxSettings decodedObject = new ZhiYuanVehicleTboxSettings(ZhiYuanVehicleTboxSettings.decode(data, vin, dataType, ackType));
                        byte[] encodedData = Arrays.copyOfRange(data, offset, offset + data.length);
                        IService service = zhiYuanVehicleTboxSettingsService;

                        return new CustomObjectWrapper(DataCategoryEnum.COMMAND, vin, dataType, ackType, collectTime, encodedData, decodedObjectDO, decodedObject, service);
                    } else {
                        return null;
                    }
                }
                case X81:
                case X92:
                case X12:
                case X08:
                case X82: {
                    byte[] encodedData = Arrays.copyOfRange(data, offset, offset + data.length);
                    return new CustomObjectWrapper(DataCategoryEnum.COMMAND, vin, dataType, ackType, collectTime, encodedData, null, null, null);
                }
                default:
                    return null;
            }
        } catch (Exception e) {
            e.printStackTrace();

            return null;
        }
    }
}

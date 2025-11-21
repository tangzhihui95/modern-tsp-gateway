package com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleTboxSettingsDO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;

import java.io.Serializable;
import java.nio.ByteOrder;
import java.time.LocalDateTime;

public class ZhiYuanVehicleTboxSettings implements Serializable {

    private static final long serialVersionUID = -2766101918017795106L;

    private final ZhiYuanVehicleTboxSettingsDO objDO;

    public static ZhiYuanVehicleTboxSettingsDO decode(byte[] data, String vin, Integer dataType, Integer ackType) {
        try {
            if (ackType == 0x01) {
                ZhiYuanVehicleTboxSettingsDO objDO = new ZhiYuanVehicleTboxSettingsDO();

                objDO.setVin(vin);
                objDO.setDataType(dataType);
                LocalDateTime collectTime = DataUtil.bytesToDate(data, 0);
                objDO.setCollectTime(collectTime);
                int count = ByteUtil.byteToUnsignedInt(data[6]);

                int index = 7;
                for (int i = 0; i < count && index < data.length; i++) {
                    if (data[index] == (byte) 0x01) {
                        objDO.setStoreCycle(Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN)));
                        index += 3;
                    } else if (data[index] == (byte) 0x02) {
                        objDO.setSendInterval(Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN)));
                        index += 3;
                    } else if (data[index] == (byte) 0x03) {
                        objDO.setSendIntervalDuringAlarm(Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN)));
                        index += 3;
                    } else if (data[index] == (byte) 0x04) {
                        objDO.setServerPlatformDomainNameLength(ByteUtil.byteToUnsignedInt(data[index + 1]));
                        index += 2;
                    } else if (data[index] == (byte) 0x05) {
                        if (objDO.getServerPlatformDomainNameLength() == null) {
                            throw new IllegalArgumentException("远程服务与管理平台域名长度未指定");
                        }
                        objDO.setServerPlatformDomainName(new String(data, index + 1, objDO.getServerPlatformDomainNameLength()));
                        index += objDO.getServerPlatformDomainNameLength() + 1;
                    } else if (data[index] == (byte) 0x06) {
                        objDO.setServerPlatformPort(Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN)));
                        index += 3;
                    } else if (data[index] == (byte) 0x07) {
                        objDO.setHardwareVersion(new String(data, index + 1, 5));
                        index += 6;
                    } else if (data[index] == (byte) 0x08) {
                        objDO.setFirmwareVersion(new String(data, index + 1, 5));
                        index += 6;
                    } else if (data[index] == (byte) 0x09) {
                        objDO.setHeartbeatInterval(ByteUtil.byteToUnsignedInt(data[index + 1]));
                        index += 2;
                    } else if (data[index] == (byte) 0x0A) {
                        objDO.setResponseTimeout(Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN)));
                        index += 3;
                    } else if (data[index] == (byte) 0x0B) {
                        objDO.setServerResponseTimeout(Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN)));
                        index += 3;
                    } else if (data[index] == (byte) 0x0C) {
                        objDO.setLoginIntervalAfterFailure(ByteUtil.byteToUnsignedInt(data[index + 1]));
                        index += 2;
                    } else if (data[index] == (byte) 0x0D) {
                        objDO.setNationalPlatformDomainNameLength(ByteUtil.byteToUnsignedInt(data[index + 1]));
                        index += 2;
                    } else if (data[index] == (byte) 0x0E) {
                        if (objDO.getNationalPlatformDomainNameLength() == null) {
                            throw new IllegalArgumentException("公共平台域名长度未指定");
                        }
                        objDO.setNationalPlatformDomainName(new String(data, index + 1, objDO.getNationalPlatformDomainNameLength()));
                        index += objDO.getNationalPlatformDomainNameLength() + 1;
                    } else if (data[index] == (byte) 0x0F) {
                        objDO.setNationalPlatformPort(Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN)));
                        index += 3;
                    } else if (data[index] == (byte) 0x10) {
                        objDO.setWhetherSamplingMonitoring(ByteUtil.byteToUnsignedInt(data[index + 1]));
                        index += 2;
                    } else if (data[index] == (byte) 0x80) {
                        objDO.setHttpServerDomainNameLength(ByteUtil.byteToUnsignedInt(data[index + 1]));
                        index += 2;
                    } else if (data[index] == (byte) 0x81) {
                        if (objDO.getHttpServerDomainNameLength() == null) {
                            throw new IllegalArgumentException("http服务器域名长度未指定");
                        }
                        objDO.setHttpServerDomainName(new String(data, index + 1, objDO.getHttpServerDomainNameLength()));
                        index += objDO.getHttpServerDomainNameLength() + 1;
                    } else if (data[index] == (byte) 0x82) {
                        objDO.setHttpServerPort(Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN)));
                        index += 3;
                    } else if (data[index] == (byte) 0x83) {
                        objDO.setDeviceRegisteredAddressLength(ByteUtil.byteToUnsignedInt(data[index + 1]));
                        index += 2;
                    } else if (data[index] == (byte) 0x84) {
                        if (objDO.getDeviceRegisteredAddressLength() == null) {
                            throw new IllegalArgumentException("设备注册接口连接地址长度未指定");
                        }
                        objDO.setDeviceRegisteredAddress(new String(data, index + 1, objDO.getDeviceRegisteredAddressLength()));
                        index += objDO.getDeviceRegisteredAddressLength() + 1;
                    } else if (data[index] == (byte) 0x85) {
                        objDO.setEnergyStorageEquipmentType(ByteUtil.byteToUnsignedInt(data[index + 1]));
                        index += 2;
                    } else if (data[index] == (byte) 0x86) {
                        objDO.setCoolingType(ByteUtil.byteToUnsignedInt(data[index + 1]));
                        index += 2;
                    } else {
                        throw new IllegalArgumentException("参数无法解析，ID=" + data[index]);
                    }
                }

                return objDO;
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();

            return null;
        }
    }

    public ZhiYuanVehicleTboxSettings(ZhiYuanVehicleTboxSettingsDO objDO) {
        this.objDO = objDO;
    }
}

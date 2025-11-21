package com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleStatusDO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;

import java.io.Serializable;
import java.nio.ByteOrder;
import java.time.LocalDateTime;

public class ZhiYuanVehicleStatus implements Serializable {

    private static final long serialVersionUID = -8127107782378293609L;

    private final ZhiYuanVehicleStatusDO objDO;

    public static ZhiYuanVehicleStatusDO decode(byte[] data, int offset, String vin, Integer dataType) {
        try {
            ZhiYuanVehicleStatusDO objDO = new ZhiYuanVehicleStatusDO();

            objDO.setVin(vin);
            objDO.setDataType(dataType);
            LocalDateTime collectTime = DataUtil.bytesToDate(data, offset);
            offset += 6;
            objDO.setCollectTime(collectTime);

            objDO.setSequenceNumber(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset, ByteOrder.BIG_ENDIAN)));
            objDO.setParameterCount(Byte.toUnsignedInt(data[offset + 2]));
            offset += 3;

            for (int count = 0; offset < data.length && count < objDO.getParameterCount(); count++) {
                switch (data[offset]) {
                    case 0x01:
                        objDO.setRunningState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x02:
                        objDO.setChargingState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x03:
                        objDO.setSoc(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 1, ByteOrder.BIG_ENDIAN)));
                        offset += 3;
                        break;
                    case 0x04:
                        objDO.setDrivingRange(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 1, ByteOrder.BIG_ENDIAN)));
                        offset += 3;
                        break;
                    case 0x05:
                        objDO.setRemainingChargingTime(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 1, ByteOrder.BIG_ENDIAN)));
                        offset += 3;
                        break;
                    case 0x06:
                        objDO.setAccumulatedMileage(ByteUtil.bytesToInt(data, offset + 1, ByteOrder.BIG_ENDIAN));
                        offset += 5;
                        break;
                    case 0x07:
                        objDO.setCentralLockingSystemState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x08:
                        objDO.setLeftFrontDoorState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x09:
                        objDO.setRightFrontDoorState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x0A:
                        objDO.setLeftRearDoorState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x0B:
                        objDO.setRightRearDoorState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x0C:
                        objDO.setEngineCompartmentDoorState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x0D:
                        objDO.setLuggageCompartmentDoorState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x0E:
                        objDO.setLeftFrontWindowState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x0F:
                        objDO.setRightFrontWindowState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x10:
                        objDO.setLeftRearWindowState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x11:
                        objDO.setRightRearWindowState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x12:
                        objDO.setLeftFrontTirePressureState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x13:
                        objDO.setRightFrontTirePressureState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x14:
                        objDO.setLeftRearTirePressureState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x15:
                        objDO.setRightRearTirePressureState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x16:
                        objDO.setAirConditinerState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x17:
                        objDO.setAirConditinerTargetTemperature(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x18:
                        objDO.setDriverSeatHeaterState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x19:
                        objDO.setPassengerSeatState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    case 0x1A:
                        objDO.setBatteryVoltage(Short.toUnsignedInt(ByteUtil.bytesToShort(data, offset + 1, ByteOrder.BIG_ENDIAN)));
                        offset += 3;
                        break;
                    case 0x1B:
                        objDO.setSleepingState(Byte.toUnsignedInt(data[offset + 1]));
                        offset += 2;
                        break;
                    default:
//                      offset = data.length;  //部分数据项无法解析，丢弃第一条无法解析及之后的数据
//                        break;
                        return null;

                }
            }

            return objDO;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ZhiYuanVehicleStatus(ZhiYuanVehicleStatusDO objDO) {
        this.objDO = objDO;
    }

}

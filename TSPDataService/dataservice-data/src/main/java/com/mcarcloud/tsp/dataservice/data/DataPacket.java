package com.mcarcloud.tsp.dataservice.data;

import cn.hutool.core.util.ByteUtil;
import cn.hutool.core.util.ObjectUtil;
import com.mcarcloud.tsp.dataservice.data.constant.AckTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.DataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.EncryptionMethodEnum;
import com.mcarcloud.tsp.dataservice.data.constant.RealtimeDataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.customcodec.BaseCustomCodec;
import com.mcarcloud.tsp.dataservice.data.customcodec.CustomObjectWrapper;
import com.mcarcloud.tsp.dataservice.data.pojo.*;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.nio.ByteOrder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

/**
 * 创建后不可变
 * payload: 国标定义的数据包(byte[])
 * data:    国标定义里的数据单元(byte[])
 */
@Getter
public class DataPacket {
    /**
     * 起始符(0-1)
     */
    private static final byte[] START_SYMBOL = {0x23, 0x23};

    /**
     * 命令标识(2)
     */
    private Integer dataType;

    /**
     * 应答标志(3)
     */
    private Integer ackType;

    /**
     * VIN(4-20)，应符合 GB 16735 的规定
     */
    private String vin;

    /**
     * 数据加密方式(21),0x01：数据不加密；0x02：数据经过RSA算法加密；0x03:数据经过AES128位算法加；“0xFE”表示异常，“0xFF”表示无效，其他预留
     */
    private Integer encryptionMethod;

    /**
     * 数据单元长度(22-23),数据单元长度是数据单元的总字节数，有效值范围：0～65531
     */
    private Integer dataLength;

    /**
     * 数据单元(24-倒数第2)(不为null，无数据时为new byte[0])
     */
    private byte[] data;

    /**
     * 校验码(倒数第1),采用 BCC（异或校验）法，校验范围从命令单元的第一个字节开始，同后一字节异或，直到校验码前一字节为止，校验码占用一个字节
     */
    private byte checkCode;

    /**
     * 自定义数据编解码器
     */
    private BaseCustomCodec customCodec;

    private DataPacket() {
    }

    /**
     * @param dataType
     * @param ackType
     * @param vin
     * @param encryptionMethod
     * @param data             可为任意数据（包括null），构建时不检查data是否可解析
     */
    public DataPacket(Integer dataType, Integer ackType, String vin, Integer encryptionMethod, byte[] data) {
        this.dataType = dataType;
        this.ackType = ackType;
        this.vin = (vin != null) ? vin : "";
        this.encryptionMethod = encryptionMethod;
        this.data = (data != null) ? data : new byte[0];
        this.dataLength = (data != null && data.length > 0) ? data.length : 0;
    }

    /**
     * 创建Packet(数据单元长度字段和数据单元实际长度可能不同，此情况在检查数据单元(parseToObject)时返回false)
     *
     * @param payload         国标定义的数据包(byte[])
     * @param isCheckDataUnit 是否检查数据单元，为TRUE时既检查数据包结构也检查数据单元，为FALSE只检查数据包结构
     * @return 数据包（或数据单元）不符合国标（无法解析）时返回null
     */
    @Nullable
    public static DataPacket create(byte[] payload, boolean isCheckDataUnit) {
        return create(payload, isCheckDataUnit, null);
    }

    /**
     * 创建Packet(数据单元长度字段和数据单元实际长度可能不同，此情况在检查数据单元(parseToObject)时返回false)
     *
     * @param payload         国标定义的数据包(byte[])
     * @param isCheckDataUnit 是否检查数据单元，为TRUE时既检查数据包结构也检查数据单元，为FALSE只检查数据包结构
     * @param customCodec     自定义数据编解码器
     * @return 数据包（或数据单元）不符合国标（无法解析）时返回null
     */
    @Nullable
    public static DataPacket create(byte[] payload, boolean isCheckDataUnit, BaseCustomCodec customCodec) {
        try {
            if (isValidPayload(payload)) {
                DataPacket dataPacket = new DataPacket();

                dataPacket.dataType = Byte.toUnsignedInt(payload[2]);
                dataPacket.ackType = Byte.toUnsignedInt(payload[3]);
                dataPacket.vin = new String(payload, 4, 17);
                dataPacket.encryptionMethod = Byte.toUnsignedInt(payload[21]);
                dataPacket.dataLength = Short.toUnsignedInt(ByteUtil.bytesToShort(payload, 22, ByteOrder.BIG_ENDIAN));
                dataPacket.data = Arrays.copyOfRange(payload, 24, 24 + (payload.length - 24 - 1));
                dataPacket.checkCode = payload[payload.length - 1];
                dataPacket.customCodec = customCodec;

                if (isCheckDataUnit && !dataPacket.isValidDataUnit()) {
                    return null;
                }
                return dataPacket;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 检查数据包是否符合国标规范（不检查数据单元）
     *
     * @param payload 数据包
     * @return 数据包是否符合国标规范（不检查数据单元）
     */
    private static boolean isValidPayload(byte[] payload) {
        if (payload == null || payload.length < 25) {
            return false;
        } else {
            if (payload[0] != START_SYMBOL[0] || payload[1] != START_SYMBOL[1]) {
                return false;
            }

            if (payload[payload.length - 1] != DataUtil.calcCheckCode(payload)) {
                return false;
            }

            return true;
        }
    }

    /**
     * 检查数据单元是否符合国标规范
     *
     * @return 数据单元是否符合国标规范
     */
    public boolean isValidDataUnit() {
        return parseToObject() != null ? true : false;
    }

    /**
     * 解析数据返回对应数据类（存储类型数据返回DO子类，查询类型返回查询类，应处理所有DataTypeEnum类型）
     *
     * @return 无法解析或解析异常时返回null
     */
    @Nullable
    public Object parseToObject() {
        try {
            if (dataLength != data.length) {
                return null;  //数据单元长度字段与数据单元实际长度不一致
            }

            if (ackType == AckTypeEnum.COMMAND) {  //命令包
                switch (dataType) {
                    case DataTypeEnum.LOGIN:
                        return new VehicleLogin(data, vin, dataType);

                    case DataTypeEnum.REAL_TIME_DATA:
                    case DataTypeEnum.HISTORICAL_DATA:
                        List<Object> dataObjectList = new ArrayList<>();
                        int offset = 0;
                        LocalDateTime collectTime = DataUtil.bytesToDate(data, 0);
                        offset += 6;
                        for (; offset < data.length; ) {
                            switch (data[offset]) {
                                case RealtimeDataTypeEnum.INTEGRATE:
                                    VehicleIntegrate vehicleIntegrate = new VehicleIntegrate(data, offset + 1, vin, dataType, collectTime);
                                    dataObjectList.add(vehicleIntegrate);
                                    offset += 1 + VehicleIntegrate.DATA_LENGTH;

                                    break;
                                case RealtimeDataTypeEnum.DRIVE_MOTOR:
                                    int driveMotorTotalNumber = data[offset + 1];
                                    offset += 2;
                                    for (int i = 0; i < driveMotorTotalNumber; i++) {
                                        VehicleDriveMotor vehicleDriveMotor = new VehicleDriveMotor(data, offset, vin, dataType, collectTime, driveMotorTotalNumber);
                                        dataObjectList.add(vehicleDriveMotor);
                                        offset += VehicleDriveMotor.DATA_LENGTH;
                                    }

                                    break;
                                case RealtimeDataTypeEnum.GPS:
                                    VehicleGps vehicleGps = new VehicleGps(data, offset + 1, vin, dataType, collectTime);
                                    dataObjectList.add(vehicleGps);
                                    offset += 1 + VehicleGps.DATA_LENGTH;
                                    break;

                                case RealtimeDataTypeEnum.EXTREME:
                                    VehicleExtreme vehicleExtreme = new VehicleExtreme(data, offset + 1, vin, dataType, collectTime);
                                    dataObjectList.add(vehicleExtreme);
                                    offset += 1 + VehicleExtreme.DATA_LENGTH;
                                    break;

                                case RealtimeDataTypeEnum.ALERT:
                                    VehicleAlert vehicleAlert = new VehicleAlert(data, offset + 1, vin, dataType, collectTime);
                                    dataObjectList.add(vehicleAlert);
                                    offset += 1 + vehicleAlert.getDataLength();
                                    break;

                                case RealtimeDataTypeEnum.ESS:
                                    int essTotalNumber = data[offset + 1];
                                    offset += 2;
                                    for (int i = 0; i < essTotalNumber; i++) {
                                        VehicleEss vehicleEss = new VehicleEss(data, offset, vin, dataType, collectTime, essTotalNumber);
                                        dataObjectList.add(vehicleEss);
                                        offset += vehicleEss.getDataLength();
                                    }

                                    break;
                                case RealtimeDataTypeEnum.ESS_TEMPERATURE:
                                    int essTemperatureTotalNumber = data[offset + 1];
                                    offset += 2;
                                    for (int i = 0; i < essTemperatureTotalNumber; i++) {
                                        VehicleEssTemperature vehicleEssTemperature = new VehicleEssTemperature(data, offset, vin, dataType, collectTime, essTemperatureTotalNumber);
                                        dataObjectList.add(vehicleEssTemperature);
                                        offset += vehicleEssTemperature.getDataLength();
                                    }

                                    break;
                                default:
                                    if (ObjectUtil.isNotNull(customCodec)) {
                                        CustomObjectWrapper customObjectWrapper = customCodec.decode(data, offset, vin, dataType, ackType, collectTime);
                                        if (ObjectUtil.isNotNull(customObjectWrapper)) {
                                            dataObjectList.add(customObjectWrapper);
                                            offset += customObjectWrapper.getEncodedData().length + 1;  //+1数据类型标志位
                                            break;
                                        }
                                    }

//                                    offset = data.length;  //部分实时数据无法解析，只丢弃第一条无法解析及之后的数据
                                    return null;  //部分实时数据无法解析，丢弃整个数据包

                            }
                        }
                        return dataObjectList;

                    case DataTypeEnum.LOGOUT:
                        return new VehicleLogout(data, vin, dataType);
                    default:
                        if (ObjectUtil.isNotNull(customCodec)) {
                            return customCodec.decode(data, 0, vin, dataType, ackType, null);
                        }
                        return null;  //无法解析的命令包类型
                }
            } else {
                if (ObjectUtil.isNotNull(customCodec)) {
                    return customCodec.decode(data, 0, vin, dataType, ackType, null);
                }

                return null;  //无法解析的非命令包类型
            }
        } catch (Exception e) {
            e.printStackTrace();

            return null;  //解析过程中出现异常
        }
    }

    /**
     * 创建心跳数据包
     *
     * @param vin 平台VIN
     * @return 心跳数据包
     */
    public static DataPacket createHeartbeat(String vin) {
        DataPacket dataPacket = new DataPacket();

        dataPacket.dataType = DataTypeEnum.HEARTBEAT;
        dataPacket.ackType = AckTypeEnum.COMMAND;
        dataPacket.vin = vin;
        dataPacket.encryptionMethod = EncryptionMethodEnum.UNENCRYPTED;
        dataPacket.dataLength = 0;
        dataPacket.data = new byte[0];

        return dataPacket;
    }

    /**
     * 根据ackFlag返回ACK数据：当服务端发送应答时，应变更应答标志，保留报文时间，删除其余报文内容，并重新计算校验位。
     *
     * @param ackFlag
     * @return
     */
    public byte[] createAck(int ackFlag) {
        return createAckDataPacket(ackFlag).toPayload();
    }

    /**
     * 根据ackFlag返回ACK数据：当服务端发送应答时，应变更应答标志，保留报文时间，删除其余报文内容，并重新计算校验位。
     *
     * @param ackFlag
     * @return
     */
    public DataPacket createAckDataPacket(int ackFlag) {
        return new DataPacket(dataType, ackFlag, vin, EncryptionMethodEnum.UNENCRYPTED,
                Arrays.copyOfRange(data, 0, Math.min(6, data.length)));
    }

    /**
     * 根据ackFlag返回ACK数据：当服务端发送应答时，只需变更应答标志、应答报文时间，并重新计算校验位即可，其余报文内容与主动发送报文一致。
     *
     * @param payload
     * @param ackFlag
     * @return
     * @throws IllegalArgumentException
     */
    public static byte[] createAckWithData(byte[] payload, int ackFlag) throws IllegalArgumentException {
        try {
            byte[] ackPayload = Arrays.copyOf(payload, payload.length);
            byte[] bytesTime = DataUtil.nowBytes();

            ackPayload[3] = (byte) ackFlag;  //变更应答标志

            int dataUnitLength = Short.toUnsignedInt(ByteUtil.bytesToShort(payload, 22, ByteOrder.BIG_ENDIAN));
            if (dataUnitLength >= 6) {
                for (int i = 0; i < 6; i++) {
                    ackPayload[i + 24] = bytesTime[i];  //变更应答报文时间
                }
            }

            ackPayload[ackPayload.length - 1] = DataUtil.calcCheckCode(ackPayload);  //重新计算校验位

            return ackPayload;
        } catch (Exception e) {
            e.printStackTrace();

            throw new IllegalArgumentException();
        }
    }

    /**
     * 数据包转byte[]
     *
     * @return 转换后byte[]或null
     */
    @Nullable
    public byte[] toPayload() {
        try {
            List<Byte> dataList = new LinkedList<>();
            dataList.add(START_SYMBOL[0]);
            dataList.add(START_SYMBOL[1]);

            dataList.add(getDataType().byteValue());
            dataList.add(getAckType().byteValue());

            for (byte b : getVin().getBytes()) {
                dataList.add(b);
            }

            byte[] encryptionData = null;
            switch (getEncryptionMethod()) {
                case 0x01:
                    dataList.add((byte) 0x01);  //数据单元加密方式: 不加密
                    encryptionData = data;
                    break;
                case 0x03:
                    dataList.add((byte) 0x03);  //数据单元加密方式: AES128位算法加密
                    encryptionData = DataUtil.encryptionDataWithAES128(data);
                    break;
                default:
                    return null;
            }

            if (encryptionData == null) {
                encryptionData = new byte[0];
            }

            int encryptionDataLength = encryptionData.length;
            dataList.add((byte) ((encryptionDataLength >> 8) & 0xff));
            dataList.add((byte) (encryptionDataLength & 0xff));

            for (byte b : encryptionData) {
                dataList.add(b);
            }

            dataList.add((byte) 0x00);  //校验码占位符，待计算后修改
            byte[] data = DataUtil.toPrimitive(dataList);
            data[data.length - 1] = DataUtil.calcCheckCode(data);  //修改校验码

            return data;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 获取数据包的采集时间
     *
     * @return 采集时间或null
     */
    @Nullable
    public LocalDateTime getCollectTime() {
        try {
            return DataUtil.bytesToDate(getData(), 0);
        } catch (Exception e) {
        }
        return null;
    }

    public String getDataTypeStr() {
        switch (dataType) {
            case DataTypeEnum.LOGIN:
                return ackType == AckTypeEnum.COMMAND ? "车辆登入" :
                        (ackType == AckTypeEnum.SUCCESS ? "正确ACK(车辆登入)" : "错误ACK(车辆登入)");
            case DataTypeEnum.REAL_TIME_DATA:
                return ackType == AckTypeEnum.COMMAND ? "车辆实时" :
                        (ackType == AckTypeEnum.SUCCESS ? "正确ACK(车辆实时)" : "错误ACK(车辆实时)");
            case DataTypeEnum.HISTORICAL_DATA:
                return ackType == AckTypeEnum.COMMAND ? "车辆补发" :
                        (ackType == AckTypeEnum.SUCCESS ? "正确ACK(车辆补发)" : "错误ACK(车辆补发)");
            case DataTypeEnum.LOGOUT:
                return ackType == AckTypeEnum.COMMAND ? "车辆登出" :
                        (ackType == AckTypeEnum.SUCCESS ? "正确ACK(车辆登出)" : "错误ACK(车辆登出)");
            case DataTypeEnum.PLATFORM_LOGIN:
                return ackType == AckTypeEnum.COMMAND ? "平台登入" :
                        (ackType == AckTypeEnum.SUCCESS ? "正确ACK(平台登入)" : "错误ACK(平台登入)");
            case DataTypeEnum.PLATFORM_LOGOUT:
                return ackType == AckTypeEnum.COMMAND ? "平台登出" :
                        (ackType == AckTypeEnum.SUCCESS ? "正确ACK(平台登出)" : "错误ACK(平台登出)");
            case DataTypeEnum.HEARTBEAT:
                return ackType == AckTypeEnum.COMMAND ? "车辆心跳" :
                        (ackType == AckTypeEnum.SUCCESS ? "正确ACK(车辆心跳)" : "错误ACK(车辆心跳)");
            case DataTypeEnum.TIMING:
                return ackType == AckTypeEnum.COMMAND ? "终端校时" :
                        (ackType == AckTypeEnum.SUCCESS ? "正确ACK(终端校时)" : "错误ACK(终端校时)");
            default:
                return ackType == AckTypeEnum.COMMAND ? "其他类型" :
                        (ackType == AckTypeEnum.SUCCESS ? "正确ACK(其他类型)" : "错误ACK(其他类型)");
        }
    }
}

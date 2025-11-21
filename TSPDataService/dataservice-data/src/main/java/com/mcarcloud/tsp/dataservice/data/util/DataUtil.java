package com.mcarcloud.tsp.dataservice.data.util;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.HexUtil;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.DataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.MQMessageUserPropertyEnum;
import org.apache.rocketmq.common.message.MessageExt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

public class DataUtil {
    private static final String MY_CONFIG_FILE_NAME = "application.yml";
    private static final String PLATFORM_SEQUENCE_NUMBER_KEY = "platform.sequence-number";
    private static final String PLATFORM_SEQUENCE_NUMBER_CREATE_DATE_KEY = "platform.sequence-number-create-date";

    private static final ZoneId ZONE_ID = ZoneId.of("GMT+8");

    public static LocalDateTime bytesToDate(byte[] bytes, int start) {
        /*
        bytes时间均应采用 GMT+8 时间
        数据表示内容 长度/字节 数据类型 有效值范围
        年 1 BYTE 0~99
        月 1 BYTE 1~12
        日 1 BYTE 1~31
        时 1 BYTE 0~23
        分 1 BYTE 0~59
        秒 1 BYTE 0~59
        */
        return LocalDateTime.of(bytes[start] + 2000, bytes[start + 1], bytes[start + 2],
                bytes[start + 3], bytes[start + 4], bytes[start + 5]);
    }

    public static byte[] dateToBytes(LocalDateTime localDateTime) {
        /*
        bytes时间均应采用 GMT+8 时间
        数据表示内容 长度/字节 数据类型 有效值范围
        年 1 BYTE 0~99
        月 1 BYTE 1~12
        日 1 BYTE 1~31
        时 1 BYTE 0~23
        分 1 BYTE 0~59
        秒 1 BYTE 0~59
        */
        byte[] dateBytes = new byte[6];
        dateBytes[0] = (byte) (localDateTime.getYear() % 100);
        dateBytes[1] = (byte) localDateTime.getMonthValue();
        dateBytes[2] = (byte) localDateTime.getDayOfMonth();
        dateBytes[3] = (byte) localDateTime.getHour();
        dateBytes[4] = (byte) localDateTime.getMinute();
        dateBytes[5] = (byte) localDateTime.getSecond();
        return dateBytes;
    }

    /**
     * @param localDateTime
     * @return yyyy-MM-dd HH:mm:ss
     */
    public static String formatLocalDateTime(LocalDateTime localDateTime) {
        return LocalDateTimeUtil.format(localDateTime, DatePattern.NORM_DATETIME_PATTERN);
    }

    /**
     * @param localDateTime
     * @return yyyy-MM-dd
     */
    public static String formatLocalDate(LocalDateTime localDateTime) {
        return LocalDateTimeUtil.format(localDateTime, DatePattern.NORM_DATE_PATTERN);
    }

    /**
     * @param strDateTime yyyy-MM-dd HH:mm:ss
     * @return
     */
    public static LocalDateTime parseLocalDateTime(String strDateTime) {
        return LocalDateTimeUtil.parse(strDateTime, DatePattern.NORM_DATETIME_PATTERN);
    }

//    /**
//     *
//     * @param strDateTime yyyy-MM-dd HH:mm:ss
//     * @return yyyy-MM-dd
//     */
//    public String parseLocalDateTimeAndFormatLocalDate(String strDateTime) {
//        LocalDateTime dateTime = parseLocalDateTime(strDateTime);
//        return formatLocalDate(dateTime);
//    }

    public static LocalDateTime now() {
        return LocalDateTime.now(ZONE_ID);
    }

    public static byte[] nowBytes() {
        return dateToBytes(now());
    }

    private static boolean isSameDay(LocalDateTime date1, LocalDateTime date2) {
        if (date1 == null || date2 == null) {
            throw new IllegalArgumentException("The date must not be null");
        }
        return date1.toLocalDate().equals(date2.toLocalDate());
    }

    public static LocalDateTime epochMilliToLocalDateTime(long epochMilli) {
        Instant instant = Instant.ofEpochMilli(epochMilli);
        return LocalDateTime.ofInstant(instant, ZONE_ID);
    }
//    private static Date toDate(LocalDateTime localDateTime, ZoneId zoneId) {
//        Instant instant = localDateTime.atZone(zoneId).toInstant();
//        return Date.from(instant);
//    }

    /**
     * 计算数据包BCC（异或校验）码
     *
     * @param payload 完整的数据包
     * @return BCC（异或校验）码或抛出异常IllegalArgumentException
     */
    public static byte calcCheckCode(byte[] payload) {
        if (payload == null || payload.length < 4) {
            throw new IllegalArgumentException("数据长度（data.length）必须大于4");
        } else {
            byte bcc = payload[2];
            for (int i = 3; i < payload.length - 1; i++) {
                bcc ^= payload[i];
            }
            return bcc;
        }
    }

    public static byte[] encryptionDataWithAES128(byte[] bytes) {
        //TODO: encryptionBytes not null byte[0]
        return bytes;
    }

    /**
     * List<Byte>转byte[]
     *
     * @param oBytes
     * @return 转换后byte[]或new byte[0]
     */
    @NotNull
    public static byte[] toPrimitive(List<Byte> oBytes) {
        if (oBytes == null || oBytes.size() == 0) {
            return new byte[0];
        }

        byte[] bytes = new byte[oBytes.size()];

        for (int i = 0; i < oBytes.size(); i++) {
            bytes[i] = oBytes.get(i);
        }

        return bytes;
    }

    /**
     * byte[]转Byte[]
     *
     * @param bytes
     * @return 转换后Byte[]或new Byte[0]
     */
    @NotNull
    public static Byte[] toOBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return new Byte[0];  //TODO:test
        }

        Byte[] oBytes = new Byte[bytes.length];

        for (int i = 0; i < bytes.length; i++) {
            oBytes[i] = bytes[i];  // Autoboxing
        }

        return oBytes;
    }

    /**
     * byte[]转16进制字符串（空格分隔）
     *
     * @param bytes
     * @return 转换后字符串或""
     */
    @NotNull
    public static String toHexString(byte[] bytes) {
        return (bytes != null && bytes.length > 0) ? HexUtil.format(HexUtil.encodeHexStr(bytes)) : "";
    }

    /**
     * 生成平台登入流水号
     *
     * @param curDateTime 当前时间
     * @return 登入流水号
     */
    public static int generatePlatformLoginSequenceNumber(LocalDateTime curDateTime) {
        try {
            File yml = new File(MY_CONFIG_FILE_NAME);
            if (yml.exists()) {
                YmlUtil.setYmlFile(yml);

                int lastLoginSequenceNumber = Integer.parseInt(String.valueOf(YmlUtil.getByKey(PLATFORM_SEQUENCE_NUMBER_KEY)));
                String sequenceNumberCreateDateTimeString = String.valueOf(YmlUtil.getByKey(PLATFORM_SEQUENCE_NUMBER_CREATE_DATE_KEY));

                LocalDateTime sequenceNumberCreateDateTime = parseLocalDateTime(sequenceNumberCreateDateTimeString);

                int newSequenceNumber;

                if (isSameDay(sequenceNumberCreateDateTime, curDateTime)) {
                    newSequenceNumber = lastLoginSequenceNumber + 1;
                    if (newSequenceNumber > 65531) {
                        newSequenceNumber = 1;
                    }
                } else {
                    newSequenceNumber = 1;
                }

                return newSequenceNumber;
            } else {
                boolean res = yml.createNewFile();
//                if (res) {
//                    log.info("创建配置文件成功！  Filename = {}", MY_CONFIG_FILE_NAME);
//                } else {
//                    log.error("创建配置文件失败！  Filename = {}", MY_CONFIG_FILE_NAME);
//                }
                return 1;  //default sequence number
            }
        } catch (Exception e) {
            e.printStackTrace();

            return 1;  //default sequence number
        }
    }

    /**
     * 更新yml文件登入流水号
     *
     * @param curDateTime    登入流水号生成时间
     * @param sequenceNumber 登入流水号
     * @return 是否更新成功
     */
    public static boolean updateStoredPlatformLoginSequenceNumber(LocalDateTime curDateTime, int sequenceNumber) {
        try {
            File yml = new File(MY_CONFIG_FILE_NAME);

            YmlUtil.setYmlFile(yml);

            YmlUtil.saveOrUpdateByKey(PLATFORM_SEQUENCE_NUMBER_KEY, sequenceNumber);
            YmlUtil.saveOrUpdateByKey(PLATFORM_SEQUENCE_NUMBER_CREATE_DATE_KEY, formatLocalDateTime(curDateTime));

            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * @return 最近一次登入平台key（即createLoginKey生成的key）
     */
    @Nullable
    public static String getLastLoginKey() {
        try {
            File yml = new File(MY_CONFIG_FILE_NAME);
            if (yml.exists()) {
                YmlUtil.setYmlFile(yml);

                int lastLoginSequenceNumber = Integer.parseInt(String.valueOf(YmlUtil.getByKey(PLATFORM_SEQUENCE_NUMBER_KEY)));
                String sequenceNumberCreateDateTimeString = String.valueOf(YmlUtil.getByKey(PLATFORM_SEQUENCE_NUMBER_CREATE_DATE_KEY));

                LocalDateTime sequenceNumberCreateDateTime = parseLocalDateTime(sequenceNumberCreateDateTimeString);

                return createLoginKey(sequenceNumberCreateDateTime, lastLoginSequenceNumber);
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();

            return null;
        }
    }

    /**
     * 返回的Key用于标记数据是在哪次登入平台后接收到的
     *
     * @param curDateTime    登入流水号生成时间
     * @param sequenceNumber 登入流水号
     * @return 生成的Key
     */
    public static String createLoginKey(LocalDateTime curDateTime, int sequenceNumber) {
        return "LoginKey" + "_" + formatLocalDate(curDateTime) + "_" + sequenceNumber;
    }

    /**
     * 车辆实时数据转补发数据
     *
     * @param payload 车辆实时数据(DataTypeEnum.REAL_TIME_DATA)
     * @return 转换后的补发数据(DataTypeEnum.HISTORICAL_DATA)或new byte[0]
     */
    @NotNull
    public static byte[] toReissuePayload(byte[] payload) {
        try {
            if (payload[2] == DataTypeEnum.REAL_TIME_DATA) {
                byte[] reissueBytes = Arrays.copyOf(payload, payload.length);
                reissueBytes[2] = DataTypeEnum.HISTORICAL_DATA;
                reissueBytes[reissueBytes.length - 1] = DataUtil.calcCheckCode(reissueBytes);
                return reissueBytes;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

    public static String messageExtToString(MessageExt m) {
        if (m == null) {
            return "";
        } else {
            return "MessageExt [brokerName=" + m.getBrokerName() + ", queueId=" + m.getQueueId() + ", queueOffset=" + m.getQueueOffset()
                    + ", sysFlag=" + m.getSysFlag() + ", bornTimestamp=" + DataUtil.epochMilliToLocalDateTime(m.getBornTimestamp()) + ", storeTimestamp=" + DataUtil.epochMilliToLocalDateTime(m.getStoreTimestamp())
                    + ", msgId=" + m.getMsgId() + ", reconsumeTimes=" + m.getReconsumeTimes() + ", properties=" + m.getProperties()
                    + ", topic=" + m.getTopic() + ", body={" + DataUtil.toHexString(m.getBody()) + "}]";
        }
    }

    /**
     * 转换为MQ发送的消息格式
     *
     * @param mqTopic
     * @param vin
     * @param keys
     * @param payload
     * @param transferProtocol
     * @return
     */
    public static org.apache.rocketmq.common.message.Message convertToMQMessage(String mqTopic, String vin, String keys, byte[] payload, long sendToMQNumber, String transferProtocol) {
        org.apache.rocketmq.common.message.Message message = new org.apache.rocketmq.common.message.Message(
                mqTopic, vin, keys, payload);
        message.putUserProperty(MQMessageUserPropertyEnum.NUMBER, String.valueOf(sendToMQNumber));
        if (transferProtocol != null) {
            message.putUserProperty(MQMessageUserPropertyEnum.VEHICLE_DATA_TRANSFER_PROTOCOL, transferProtocol);
        }
        return message;
    }

    @NotNull
    public static String generateDataPacketKeys(DataPacket dataPacket) {
        if (dataPacket == null || dataPacket.getVin() == null || dataPacket.getCollectTime() == null) {
            return "";
        }

        String keys = dataPacket.getVin();
        try {
            keys = dataPacket.getVin() + "_" + LocalDateTimeUtil.format(dataPacket.getCollectTime(), DatePattern.PURE_DATETIME_PATTERN);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return keys;
    }
}

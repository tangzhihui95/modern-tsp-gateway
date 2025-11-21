package com.mcarcloud.tsp.dataservice.data.pojo.dto;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.nio.ByteOrder;
import java.time.LocalDateTime;

@Getter
@EqualsAndHashCode()
@ToString(callSuper = true)
@NoArgsConstructor
public class TBoxSettingsDTO {
    private String vin;
    private LocalDateTime time;
    private Integer count;
    private Integer dataStoreCycle;  //参数ID：0x01
    private Integer dataSendInterval;  //0x02
    private Integer dataSendIntervalDuringAlert;  //0x03
    private Integer serverPlatformDomainNameLength;  //0x04
    private String serverPlatformDomainName;  //0x05
    private Integer serverPlatformPort;  //0x06
    private String hardwareVersion;  //0x07
    private String firmwareVersion;  //0x08
    private Integer heartbeatInterval;  //0x09
    private Integer responseTimeout;  //0x0A
    private Integer serverResponseTimeout;  //0x0B
    private Integer loginIntervalAfterFailure;  //0x0C
    private Integer nationalPlatformDomainNameLength;  //0x0D
    private String nationalPlatformDomainName;  //0x0E
    private Integer nationalPlatformPort;  //0x0F
    private Integer isSamplingMonitoring;  //0x10: 0x01表示是，0x02表示否

    /**
     * data解析错误可能会抛出异常
     *
     * @param vin
     * @param data
     */
    public TBoxSettingsDTO(String vin, byte[] data) {
        this.vin = vin;

        this.time = DataUtil.bytesToDate(data, 0);
        this.count = ByteUtil.byteToUnsignedInt(data[6]);
        int index = 7;
        for (int i = 0; i < 16 && index < data.length; i++) {
            if (data[index] == 0x01) {
                dataStoreCycle = Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN));
                index += 3;
            } else if (data[index] == 0x02) {
                dataSendInterval = Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN));
                index += 3;
            } else if (data[index] == 0x03) {
                dataSendIntervalDuringAlert = Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN));
                index += 3;
            } else if (data[index] == 0x04) {
                serverPlatformDomainNameLength = ByteUtil.byteToUnsignedInt(data[index + 1]);
                index += 2;
            } else if (data[index] == 0x05) {
                if (serverPlatformDomainNameLength == null) {
                    throw new IllegalArgumentException("远程服务与管理平台域名长度未指定");
                }
                serverPlatformDomainName = new String(data, index + 1, serverPlatformDomainNameLength);
                index += serverPlatformDomainNameLength + 1;
            } else if (data[index] == 0x06) {
                serverPlatformPort = Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN));
                index += 3;
            } else if (data[index] == 0x07) {
                hardwareVersion = new String(data, index + 1, 5);
                index += 6;
            } else if (data[index] == 0x08) {
                firmwareVersion = new String(data, index + 1, 5);
                index += 6;
            } else if (data[index] == 0x09) {
                heartbeatInterval = ByteUtil.byteToUnsignedInt(data[index + 1]);
                index += 2;
            } else if (data[index] == 0x0A) {
                responseTimeout = Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN));
                index += 3;
            } else if (data[index] == 0x0B) {
                serverResponseTimeout = Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN));
                index += 3;
            } else if (data[index] == 0x0C) {
                loginIntervalAfterFailure = ByteUtil.byteToUnsignedInt(data[index + 1]);
                index += 2;
            } else if (data[index] == 0x0D) {
                nationalPlatformDomainNameLength = ByteUtil.byteToUnsignedInt(data[index + 1]);
                index += 2;
            } else if (data[index] == 0x0E) {
                if (nationalPlatformDomainNameLength == null) {
                    throw new IllegalArgumentException("公共平台域名长度未指定");
                }
                nationalPlatformDomainName = new String(data, index + 1, nationalPlatformDomainNameLength);
                index += nationalPlatformDomainNameLength + 1;
            } else if (data[index] == 0x0F) {
                nationalPlatformPort = Short.toUnsignedInt(ByteUtil.bytesToShort(data, index + 1, ByteOrder.BIG_ENDIAN));
                index += 3;
            } else if (data[index] == 0x10) {
                isSamplingMonitoring = ByteUtil.byteToUnsignedInt(data[index + 1]);
                index += 2;
            } else {
                throw new IllegalArgumentException("参数ID无法解析");
            }
        }
    }
}

package com.mcarcloud.tsp.dataservice.data.pojo.command.dto;

import cn.hutool.core.util.ByteUtil;
import cn.hutool.core.util.HexUtil;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.nio.ByteOrder;
import java.time.LocalDateTime;
import java.util.Arrays;

@Getter
@EqualsAndHashCode()
@ToString(callSuper = true)
@NoArgsConstructor
public class VehicleCommandDTO {

    /**
     * 唯一标识，主键（雪花算法）
     */
    private Long id;

    /**
     * VIN，应符合GB16735的规定
     */
    private String vin;

    /**
     * 命令ID
     */
    private Integer commandId;

    /**
     * 参数项列表
     */
    private byte[] command;

    /**
     * 云端命令发送时间
     */
    private LocalDateTime sendTime;

    /**
     * data解析错误可能会抛出异常
     *
     * @param vin
     * @param data
     */
    public VehicleCommandDTO(String vin, byte[] data) {
        this.vin = vin;

        this.sendTime = DataUtil.bytesToDate(data, 0);
        this.id = ByteUtil.bytesToLong(data, 6, ByteOrder.BIG_ENDIAN);
        this.commandId = ByteUtil.byteToUnsignedInt(data[14]);
        this.command = Arrays.copyOfRange(data, 15, data.length);
    }

    public VehicleCommandDTO(String vin, LocalDateTime time, Long id, String commandId, String command) {
        this.vin = vin;

        this.sendTime = time;
        this.id = id;
        this.commandId = Integer.parseInt(commandId);
        this.command = HexUtil.decodeHex(command);
    }
}
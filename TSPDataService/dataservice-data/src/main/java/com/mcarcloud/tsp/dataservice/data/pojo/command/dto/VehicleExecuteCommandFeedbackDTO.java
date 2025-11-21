package com.mcarcloud.tsp.dataservice.data.pojo.command.dto;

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
public class VehicleExecuteCommandFeedbackDTO {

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
     * 反馈时间
     */
    private  LocalDateTime time;

    /**
     * 车辆命令执行反馈
     */
    private Integer vehicleExecuteResult;


    /**
     * data解析错误可能会抛出异常
     * @param vin
     * @param data
     */
    public VehicleExecuteCommandFeedbackDTO(String vin, byte[] data) {
        this.vin = vin;

        this.time = DataUtil.bytesToDate(data, 0);;
        this.id = ByteUtil.bytesToLong(data, 6, ByteOrder.BIG_ENDIAN);
        this.commandId = ByteUtil.byteToUnsignedInt(data[14]);
        this.vehicleExecuteResult = ByteUtil.byteToUnsignedInt(data[15]);
    }
}
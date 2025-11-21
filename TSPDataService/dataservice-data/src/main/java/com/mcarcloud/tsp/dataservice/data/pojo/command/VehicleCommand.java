package com.mcarcloud.tsp.dataservice.data.pojo.command;

import cn.hutool.core.util.ByteUtil;
import com.mcarcloud.tsp.dataservice.data.constant.VehicleExecuteCommandResultEnum;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dataobject.VehicleCommandDO;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dto.VehicleCommandDTO;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dto.VehicleExecuteCommandFeedbackDTO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.nio.ByteOrder;
import java.util.LinkedList;
import java.util.List;

@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
public class VehicleCommand extends VehicleCommandDO {
    private static final long serialVersionUID = -4127762127967584631L;

    public VehicleCommand(VehicleCommandDTO vehicleCommandDTO) {
        this.vin = vehicleCommandDTO.getVin();

        this.sendTime = vehicleCommandDTO.getSendTime();
        this.id = vehicleCommandDTO.getId();
        this.commandId = vehicleCommandDTO.getCommandId();
        this.command = vehicleCommandDTO.getCommand();
    }

    public boolean updateVehicleExecuteCommandFeedback(VehicleExecuteCommandFeedbackDTO vehicleExecuteCommandFeedbackDTO) {
        if (this.id.longValue() != vehicleExecuteCommandFeedbackDTO.getId().longValue()
                || !this.vin.equals(vehicleExecuteCommandFeedbackDTO.getVin())
                || this.commandId.intValue() != vehicleExecuteCommandFeedbackDTO.getCommandId().intValue()) {
            return false;
        } else {
            switch (vehicleExecuteCommandFeedbackDTO.getVehicleExecuteResult()) {
                case VehicleExecuteCommandResultEnum.RECEIVED_COMMAND:
                    this.vehicleReceiveTime = vehicleExecuteCommandFeedbackDTO.getTime();
                    break;
                default:
                    this.vehicleExecuteTime = vehicleExecuteCommandFeedbackDTO.getTime();
                    this.vehicleExecuteResult = vehicleExecuteCommandFeedbackDTO.getVehicleExecuteResult();
                    break;
            }

            return true;
        }
    }

    public byte[] toData() {
        List<Byte> dataList = new LinkedList<>();

        byte[] sendTimeBytes = DataUtil.dateToBytes(sendTime);
        for (int i = 0; i < sendTimeBytes.length; i++) {
            dataList.add(sendTimeBytes[i]);
        }

        byte[] idBytes = ByteUtil.longToBytes(id, ByteOrder.BIG_ENDIAN);
        for (int i = 0; i < idBytes.length; i++) {
            dataList.add(idBytes[i]);
        }

        dataList.add(commandId.byteValue());

        for (int i = 0; i < command.length; i++) {
            dataList.add(command[i]);
        }

        return DataUtil.toPrimitive(dataList);
    }
}
package com.mcarcloud.tsp.dataservice.command.controller;

import com.mcarcloud.tsp.dataservice.command.Status;
import com.mcarcloud.tsp.dataservice.command.service.VehicleCommandService;
import com.mcarcloud.tsp.dataservice.command.util.RocketMQUtil;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.AckTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.DataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.EncryptionMethodEnum;
import com.mcarcloud.tsp.dataservice.data.pojo.command.VehicleCommand;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dataobject.VehicleCommandDO;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dto.VehicleCommandDTO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/command")
public class HuDaCommandController {

    @Resource
    private RocketMQUtil rocketMQUtil;

    @Resource
    VehicleCommandService vehicleCommandService;

    @Value("${my.enable-handle-vc-command}")
    private boolean enableHandleVCCommand;

    @Data
    public static class TspVehicleCommandDTO {
        private String vin;

        private LocalDateTime time;
        private Long id;
        private String commandId;
        private String command;
    }

    @CrossOrigin
    @PostMapping("/send")
    public String sendCommand(@RequestBody TspVehicleCommandDTO tspVehicleCommandDTO) {
        if (!enableHandleVCCommand) {
            log.error("无法处理车控指令：未开启此功能！");
            return "error";
        }

        log.info("收到发送车控指令请求: {}", tspVehicleCommandDTO);
        try {
            VehicleCommandDTO vehicleCommandDTO = new VehicleCommandDTO(tspVehicleCommandDTO.vin, tspVehicleCommandDTO.time,
                    tspVehicleCommandDTO.id, tspVehicleCommandDTO.commandId, tspVehicleCommandDTO.command);
            VehicleCommand vehicleCommand = new VehicleCommand(vehicleCommandDTO);

            //1.保存命令到数据库
            if (vehicleCommandService.save((VehicleCommandDO) vehicleCommand)) {
                Status.getInstance().addAndGetInsertDataCount(1);
                log.debug("成功存入数据库: VehicleCommand size={}", 1);
            } else {
                Status.getInstance().addAndGetInsertErrDataCount(1);
                log.error("存入数据库失败: VehicleCommand size={}", 1);
            }

            //2.缓存命令
            vehicleCommandService.putToVehicleCommandMap(tspVehicleCommandDTO.vin, vehicleCommand);
            vehicleCommandService.writeVehicleCommandToCache(vehicleCommand.getVin(), vehicleCommand);

            //3.发送命令给车辆
            DataPacket dataPacket = new DataPacket(0xD2, AckTypeEnum.COMMAND, tspVehicleCommandDTO.vin, EncryptionMethodEnum.UNENCRYPTED, vehicleCommand.toData());
            rocketMQUtil.sendCommandToMQ(dataPacket, null);    //TODO:transferProtocol

            return "success";
        } catch (Exception e) {
            log.error("车控指令（MQTT消息）发送失败: {}", tspVehicleCommandDTO);

            e.printStackTrace();

            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            String sStackTrace = sw.toString(); // stack trace as a string
            return sStackTrace;
        }
    }

}

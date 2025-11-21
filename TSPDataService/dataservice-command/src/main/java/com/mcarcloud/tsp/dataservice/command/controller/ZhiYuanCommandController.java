package com.mcarcloud.tsp.dataservice.command.controller;

import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.ObjectUtil;
import com.mcarcloud.tsp.dataservice.command.ZhiYuanHandleCommandService;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.ZhiYuanVehicleCommand;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleCommandDO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/zhiyuan/command")
public class ZhiYuanCommandController {
    @Resource
    ZhiYuanHandleCommandService zhiYuanHandleCommandService;

    @Value("${my.enable-handle-vc-command}")
    private boolean enableHandleVCCommand;

    @Value("${my.send-command-password}")
    private String SEND_COMMAND_PASSWORD;

    @Data
    public static class TspVehicleCommandDTO {
        private Long id;

        private String vin;
        private Integer dataType;  //0x80,0x81,0x82
        private Integer ackType;

        private String data;

        private String password;
    }

    @CrossOrigin
    @PostMapping("/send")
    public String sendCommand(@RequestBody TspVehicleCommandDTO tspVehicleCommandDTO) {
        if (!enableHandleVCCommand) {
            log.error("无法处理车控命令：未开启此功能！");
            return "无法处理车控命令：未开启此功能！";
        }

        log.info("收到发送车控命令请求: {}", tspVehicleCommandDTO);

        if (ObjectUtil.isEmpty(tspVehicleCommandDTO.getPassword()) || !tspVehicleCommandDTO.getPassword().equals(SEND_COMMAND_PASSWORD)) {
            log.error("不允许发送车控命令：密码错误！");
            return "不允许发送车控命令：密码错误！";
        }

        ZhiYuanVehicleCommandDO zhiYuanVehicleCommandDO = ZhiYuanVehicleCommand.decode(HexUtil.decodeHex(tspVehicleCommandDTO.getData()), 0, tspVehicleCommandDTO.getVin(), tspVehicleCommandDTO.getDataType(), tspVehicleCommandDTO.getAckType());
        return zhiYuanHandleCommandService.sendCommandToVehicle(zhiYuanVehicleCommandDO);
    }

}

package com.mcarcloud.tsp.dataservice.command;

import com.mcarcloud.tsp.dataservice.command.util.RedisUtil;
import com.mcarcloud.tsp.dataservice.command.util.RocketMQUtil;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.AckTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.EncryptionMethodEnum;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.ZhiYuanCustomCodec;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.ZhiYuanVehicleCommand;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.ZhiYuanVehicleTboxSettings;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleCommandDO;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject.ZhiYuanVehicleTboxSettingsDO;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.ZhiYuanVehicleCommandService;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.ZhiYuanVehicleTboxSettingsService;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.impl.ZhiYuanVehicleCommandServiceImpl;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.service.impl.ZhiYuanVehicleTboxSettingsServiceImpl;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ZhiYuanHandleCommandService {
    private final static String VEHICLE_COMMAND_KEY_PREFIX = "VehicleCommand";

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private RocketMQUtil rocketMQUtil;

    private ZhiYuanVehicleCommandService zhiYuanVehicleCommandService = new ZhiYuanVehicleCommandServiceImpl();
    private ZhiYuanVehicleTboxSettingsService zhiYuanVehicleTboxSettingsService = new ZhiYuanVehicleTboxSettingsServiceImpl();

    @Value("${my.enable-handle-vc-command}")
    private boolean enableHandleVCCommand;

    @Value("${my.send-command-timeout}")
    private int SEND_COMMAND_TIMEOUT;

    private ZhiYuanCustomCodec zhiYuanCustomCodec = new ZhiYuanCustomCodec();

    public static Map<String, ZhiYuanVehicleCommandDO> vehicleCommandSendingMap = new HashMap<>();

    /**
     * 智源车辆命令数据处理
     *
     * @param messageExt
     * @param i
     */
    public void handleCommand(MessageExt messageExt, int i, DataPacket dataPacket) {
        if (enableHandleVCCommand) {
            switch (dataPacket.getDataType()) {
                case ZhiYuanCustomCodec.X80:
                    if (dataPacket.getAckType() != AckTypeEnum.COMMAND) {
                        log.debug("i={}, 查询命令上行反馈数据包：{}", i, DataUtil.messageExtToString(messageExt));

                        handleQueryTboxSettingsCommandResult(dataPacket);
                        return;
                    } else {
                        //empty，下行数据包
                        return;
                    }
                case ZhiYuanCustomCodec.X81:
                    if (dataPacket.getAckType() != AckTypeEnum.COMMAND) {
                        log.debug("i={}, 设置命令上行反馈数据包：{}", i, DataUtil.messageExtToString(messageExt));

                        handleUpdateTboxSettingsCommandResult(dataPacket);
                        return;
                    } else {
                        //empty，下行数据包
                        return;
                    }
                case ZhiYuanCustomCodec.X92:
                    if (dataPacket.getAckType() != AckTypeEnum.COMMAND) {
                        log.debug("i={}, 远程车辆控制命令ACK数据包：{}", i, DataUtil.messageExtToString(messageExt));

                        handleVehicleCommandAck(dataPacket);
                        return;
                    } else {
                        //empty，下行数据包
                        return;
                    }
                case ZhiYuanCustomCodec.X12:
                    if (dataPacket.getAckType() != AckTypeEnum.COMMAND) {
                        //empty
                        return;
                    } else {
                        log.debug("i={}, 远程车辆控制执行状态数据包：{}", i, DataUtil.messageExtToString(messageExt));

                        handleVehicleCommandResult(dataPacket);
                        return;
                    }
                default:
//                        log.debug("i={}, 未处理（其他数据包）：{}", i, DataUtil.messageExtToString(messageExt));
                    return;
            }
        }
    }

    private void handleVehicleCommandAck(DataPacket dataPacket) {
        if (saveAndCacheCommandResult(dataPacket)) {
            log.debug("成功存入数据库: 远程车辆控制接收确认数据包 vin={}", dataPacket.getVin());
        } else {
            log.error("存入数据库失败: 远程车辆控制接收确认数据包 vin={}", dataPacket.getVin());
        }
    }

    private void handleVehicleCommandResult(DataPacket dataPacket) {
        if (saveAndCacheCommandResult(dataPacket)) {
            log.debug("成功存入数据库: 远程车辆控制执行状态数据包 vin={}", dataPacket.getVin());
        } else {
            log.error("存入数据库失败: 远程车辆控制执行状态数据包 vin={}", dataPacket.getVin());
        }
    }

    private void handleQueryTboxSettingsCommandResult(DataPacket dataPacket) {
        try {
            ZhiYuanVehicleTboxSettingsDO zhiYuanVehicleTboxSettingsDO = ZhiYuanVehicleTboxSettings.decode(dataPacket.getData(), dataPacket.getVin(), dataPacket.getDataType(), dataPacket.getAckType());
            ZhiYuanVehicleCommandDO zhiYuanVehicleCommandDO = ZhiYuanVehicleCommand.decode(dataPacket.getData(), 0, dataPacket.getVin(), dataPacket.getDataType(), dataPacket.getAckType());

            //1.保存到数据库
            zhiYuanVehicleTboxSettingsDO.setCreateTime(LocalDateTime.now());
            List objList = new ArrayList<>();
            objList.add(zhiYuanVehicleTboxSettingsDO);
            if (zhiYuanVehicleTboxSettingsService.saveBatch(objList)) {
                log.debug("成功存入数据库: 查询命令反馈数据包 vin={}", dataPacket.getVin());
            } else {
                log.error("存入数据库失败: 查询命令反馈数据包 vin={}", dataPacket.getVin());
            }

            //2.保存到缓存
            writeVehicleCommandToCache(dataPacket.getVin(), zhiYuanVehicleTboxSettingsDO);
            putToVehicleCommandMap(dataPacket.getVin(), zhiYuanVehicleCommandDO);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleUpdateTboxSettingsCommandResult(DataPacket dataPacket) {
        if (saveAndCacheCommandResult(dataPacket)) {
            log.debug("成功存入数据库: 设置命令上行反馈数据包 vin={}", dataPacket.getVin());
        } else {
            log.error("存入数据库失败: 设置命令上行反馈数据包 vin={}", dataPacket.getVin());
        }
    }

    private boolean saveAndCacheCommandResult(DataPacket dataPacket) {
        try {
            ZhiYuanVehicleCommandDO zhiYuanVehicleCommandDO = ZhiYuanVehicleCommand.decode(dataPacket.getData(), 0, dataPacket.getVin(), dataPacket.getDataType(), dataPacket.getAckType());

            //1.保存到数据库
            zhiYuanVehicleCommandDO.setCreateTime(LocalDateTime.now());
            List objList = new ArrayList<>();
            objList.add(zhiYuanVehicleCommandDO);

            boolean res = zhiYuanVehicleCommandService.saveBatch(objList);

            //2.保存到缓存
            putToVehicleCommandMap(dataPacket.getVin(), zhiYuanVehicleCommandDO);
            writeVehicleCommandToCache(dataPacket.getVin(), zhiYuanVehicleCommandDO);

            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String sendCommandToVehicle(ZhiYuanVehicleCommandDO zhiYuanVehicleCommandDO) {
        String vin = zhiYuanVehicleCommandDO.getVin();
        if (!allowSendToVehicle(vin)) {
            return "不允许发送车控命令：请等待当前命令执行完成或超时！";
        }

        try {
            //1.保存命令到数据库
            zhiYuanVehicleCommandDO.setCreateTime(LocalDateTime.now());
            List objList = new ArrayList<>();
            objList.add(zhiYuanVehicleCommandDO);
            if (zhiYuanVehicleCommandService.saveBatch(objList)) {
                log.debug("成功存入数据库: 查询命令数据包 size={}", 1);
            } else {
                log.error("存入数据库失败: 查询命令数据包 size={}", 1);
            }

            //2.缓存命令
            putToVehicleCommandMap(vin, zhiYuanVehicleCommandDO);
            writeVehicleCommandToCache(vin, zhiYuanVehicleCommandDO);

            //3.发送命令给车辆
            DataPacket dataPacket = new DataPacket(zhiYuanVehicleCommandDO.getDataType(), zhiYuanVehicleCommandDO.getAckType(), zhiYuanVehicleCommandDO.getVin(), EncryptionMethodEnum.UNENCRYPTED, zhiYuanVehicleCommandDO.getData());
            rocketMQUtil.sendCommandToMQ(dataPacket, null);    //TODO:transferProtocol

            return "success";
        } catch (Exception e) {
            log.error("车控指令发送失败: {}", zhiYuanVehicleCommandDO);

            e.printStackTrace();

            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            String sStackTrace = sw.toString(); // stack trace as a string
            return sStackTrace;
        }
    }

    private boolean allowSendToVehicle(String vin) {
        ZhiYuanVehicleCommandDO d = vehicleCommandSendingMap.get(vin);
        if (d == null) {
            return true;
        } else {
            if ((d.getDataType() != ZhiYuanCustomCodec.X12 && d.getAckType() != AckTypeEnum.COMMAND) || (d.getDataType() == ZhiYuanCustomCodec.X12 && d.getAckType() == AckTypeEnum.COMMAND)) {
                return true;
            }

            //命令超过30S未响应
            LocalDateTime createTime = d.getCreateTime();
            if (System.currentTimeMillis() - Timestamp.valueOf(createTime).getTime() >= SEND_COMMAND_TIMEOUT) {
                return true;
            }
        }
        return false;
    }


    public void writeVehicleCommandToCache(String vin, Object o) {
        redisUtil.writeToCache(VEHICLE_COMMAND_KEY_PREFIX + ":" + vin, "Command", o);
    }

    public void deleteVehicleCommandFromCache(String vin) {
        redisUtil.deleteCacheByKey(VEHICLE_COMMAND_KEY_PREFIX + ":" + vin);
    }

    public void putToVehicleCommandMap(String vin, ZhiYuanVehicleCommandDO vehicleCommand) {
        vehicleCommandSendingMap.put(vin, vehicleCommand);
    }

    public void removeVehicleCommandFromMap(String vin) {
        vehicleCommandSendingMap.remove(vin);
    }

    public ZhiYuanVehicleCommandDO getVehicleCommand(String vin) {
        return vehicleCommandSendingMap.get(vin);
    }
}

package com.mcarcloud.tsp.dataservice.command;

import com.mcarcloud.tsp.dataservice.command.mapper.VehicleBasicDataMapper;
import com.mcarcloud.tsp.dataservice.command.service.VehicleCommandService;
import com.mcarcloud.tsp.dataservice.command.util.RedisUtil;
import com.mcarcloud.tsp.dataservice.command.util.RocketMQUtil;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.AckTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.DataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.EncryptionMethodEnum;
import com.mcarcloud.tsp.dataservice.data.constant.MQMessageUserPropertyEnum;
import com.mcarcloud.tsp.dataservice.data.pojo.command.VehicleCommand;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dataobject.VehicleCommandDO;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dto.VehicleExecuteCommandFeedbackDTO;
import com.mcarcloud.tsp.dataservice.data.pojo.dto.AckQueryVehicleVinDTO;
import com.mcarcloud.tsp.dataservice.data.pojo.dto.TBoxSettingsDTO;
import com.mcarcloud.tsp.dataservice.data.pojo.dto.VehicleEMMCDTO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class HuDaHandleCommandService {
    /**
     * 移动报警信息上报，preprocess模块返回ACK
     */
    public static final int MOVING_ALERT_DATA = 0xC0;

    /**
     * 云向车发命令，vc_command模块返回ACK
     */
    public static final int COMMAND = 0xD2;

    /**
     * 车向云反馈命令执行结果，vc_command模块返回ACK
     */
    public static final int VEHICLE_EXECUTE_COMMAND_FEEDBACK = 0xE2;

    /**
     * 车向云反馈查询TBOX参数结果，vc_command模块返回ACK
     */
    public static final int TBOX_SETTINGS_FEEDBACK = 0x80;

    /**
     * 车向云反馈设置TBOX参数结果，vc_command模块返回ACK
     */
    public static final int SET_TBOX_SETTINGS_FEEDBACK = 0x81;

    /**
     * 云向车发升级指令，ota_command模块返回ACK
     */
    public static final int OTA_COMMAND = 0xD3;

    /**
     * 车向云反馈升级状态，ota_command模块返回ACK
     */
    public static final int OTA_FEEDBACK = 0xE3;

    /**
     * 车辆EMMC信息上报，vc_command模块返回ACK
     */
    public static final int EMMC = 0xFD;

    /**
     * 车辆查询VIN，vc_command模块返回ACK
     */
    public static final int QUERY_VIN = 0xFE;

    @Resource
    VehicleBasicDataMapper vehicleBasicDataMapper;

    @Resource
    RocketMQUtil rocketMQUtil;

    @Resource
    VehicleCommandService vehicleCommandService;

    @Resource
    RedisUtil redisUtil;

    @Value("${my.enable-handle-vc-command}")
    private boolean enableHandleVCCommand;

    @Value("${my.enable-handle-ota-command}")
    private boolean enableHandleOTACommand;

    /**
     * 处理云向车发送的升级命令
     *
     * @param messageExt
     */
    public void handleOTACommandMessage(MessageExt messageExt) {
        try {
            //1.解析数据
            byte[] payload = (messageExt.getBody() != null) ? messageExt.getBody() : new byte[0];
            String transferProtocol = messageExt.getUserProperty(MQMessageUserPropertyEnum.VEHICLE_DATA_TRANSFER_PROTOCOL);

            DataPacket dataPacket = DataPacket.create(payload, false);
            if (null == dataPacket) {
                //不处理错误数据，应该在存入MQ前保证数据正确
                log.error("错误的发送数据，未发送给车辆, payload={}", DataUtil.toHexString(payload));
                return;
            }

            //2.保存升级命令到数据库
            //TODO

            //3.保存升级命令到缓存
            //TODO

            //4.发送升级命令到MQ（由preprocess程序从MQ获取后发给车）
            rocketMQUtil.sendOTAToMQ(dataPacket, transferProtocol);
        } catch (Exception e) {
            e.printStackTrace();

            log.error("处理OTA命令数据异常：messageExt={}", messageExt);
        }
    }

    /**
     * 处理车辆向云发送的命令反馈或查询数据
     *
     * @param messageExt
     * @param i
     */
    public void handleCommand(MessageExt messageExt, int i, DataPacket dataPacket) {
        if (enableHandleVCCommand) {
            switch (dataPacket.getDataType()) {
                case QUERY_VIN:
                    log.debug("i={}, 查询车辆VIN数据包：{}", i, DataUtil.messageExtToString(messageExt));

                    handleVehiclQueryVIN(dataPacket);
                    return;
                case EMMC:
                    log.debug("i={}, 车辆EMMC信息数据包：{}", i, DataUtil.messageExtToString(messageExt));

                    handleVehicleEMMCInfo(dataPacket);
                    return;
                case VEHICLE_EXECUTE_COMMAND_FEEDBACK:
                    log.debug("i={}, 收到车辆命令执行结果数据包：{}", i, DataUtil.messageExtToString(messageExt));

                    handleVehicleControlCommandFeedback(dataPacket);
                    return;
                case TBOX_SETTINGS_FEEDBACK:
                    log.debug("i={}, 收到TBOX参数反馈包：{}", i, DataUtil.messageExtToString(messageExt));

                    handleTBoxSettingsFeedback(dataPacket);
                    return;
                case SET_TBOX_SETTINGS_FEEDBACK:
                    log.debug("i={}, 收到设置TBOX参数反馈包：{}", i, DataUtil.messageExtToString(messageExt));

                    handleTBoxSettingsFeedback(dataPacket);
                    return;
                default:
                    // empty
                    break;
            }
        }

        if (enableHandleOTACommand) {
            switch (dataPacket.getDataType()) {
                case OTA_FEEDBACK:
                    log.debug("i={}, 收到车辆OTA反馈数据包：{}", i, DataUtil.messageExtToString(messageExt));

                    handleVehicleOTACommandFeedBack(dataPacket);
                    return;
                default:
                    // empty
                    break;
            }
        }

        //未处理或无法处理该数据包（当前车辆上传的所有数据都会接收，像国标等数据会在其他程序处理，所以此处不确定该数据有没被其他程序处理）
//        log.error("i={}, 无法处理数据包（丢弃该数据包）: topic = {}, payload = {}", i, topic, DataUtil.toHexString(payload));
    }

    public void handleVehiclQueryVIN(DataPacket dataPacket) {
        try {
            String imei = (String) dataPacket.parseToObject();

            String vin = vehicleBasicDataMapper.getByIMEI(imei);

            if (vin != null) {
                log.info("查询车辆VIN成功，IMEI={}, VIN={}", imei, vin);

                AckQueryVehicleVinDTO queryVehicleResultDTO = new AckQueryVehicleVinDTO(DataUtil.now(), imei, vin);
                DataPacket queryVehicleResultPacket = new DataPacket(QUERY_VIN, AckTypeEnum.SUCCESS,
                        dataPacket.getVin(), EncryptionMethodEnum.UNENCRYPTED, queryVehicleResultDTO.toData());  //dataPacket.getVin()，返回数据包中VIN字段与车辆上传数据一致

                rocketMQUtil.sendCommandToMQ(queryVehicleResultPacket, null);  //TODO:transferProtocol
            } else {
                //TODO：发送查询失败Message

                log.error("无该车辆VIN信息：IMEI={}, payload={}", imei, DataUtil.toHexString(dataPacket.toPayload()));
            }
        } catch (Exception e) {
            e.printStackTrace();

            log.error("获取VIN异常：payload={}", DataUtil.toHexString(dataPacket.toPayload()));
        }
    }

    /**
     * 处理车辆上传的EMMC信息
     *
     * @param dataPacket
     */
    private void handleVehicleEMMCInfo(DataPacket dataPacket) {
        try {
            VehicleEMMCDTO vehicleEMMCDTO = (VehicleEMMCDTO) dataPacket.parseToObject();
            redisUtil.writeToCache(dataPacket.getVin(), "VehicleEMMC", vehicleEMMCDTO);

            //返回正确ACK
            rocketMQUtil.sendACKToMQ(dataPacket, AckTypeEnum.SUCCESS, null);  //TODO:transferProtocol

//            VehicleEMMCDTO emmcDTO = redisUtil.readFromCache(dataPacket.getVin(), "VehicleEMMC", VehicleEMMCDTO.class);
//            log.info("--------------------{}", emmcDTO.toString());
        } catch (Exception e) {
            e.printStackTrace();

            log.error("处理车辆上传的EMMC信息异常！！");
        }
    }

    /**
     * 处理车辆发送的车控指令反馈数据
     *
     * @param dataPacket
     */
    public void handleVehicleControlCommandFeedback(DataPacket dataPacket) {
        try {
            VehicleCommand vehicleCommand = vehicleCommandService.getVehicleCommand(dataPacket.getVin());

            VehicleExecuteCommandFeedbackDTO vehicleExecuteCommandFeedbackDTO = (VehicleExecuteCommandFeedbackDTO) dataPacket.parseToObject();

            if (vehicleCommand != null && vehicleExecuteCommandFeedbackDTO != null
                    && vehicleCommand.updateVehicleExecuteCommandFeedback(vehicleExecuteCommandFeedbackDTO)) {

                log.info("车辆命令执行结果：vin={}, 唯一标识={}，命令ID={}，时间={}，命令执行结果={}", vehicleExecuteCommandFeedbackDTO.getVin(),
                        vehicleExecuteCommandFeedbackDTO.getId(), vehicleExecuteCommandFeedbackDTO.getCommandId(),
                        vehicleExecuteCommandFeedbackDTO.getTime(), vehicleExecuteCommandFeedbackDTO.getVehicleExecuteResult());

                //更新缓存
                vehicleCommandService.writeVehicleCommandToCache(vehicleCommand.getVin(), vehicleCommand);

                //更新数据库
                if (vehicleCommandService.updateById((VehicleCommandDO) vehicleCommand)) {
//                    Status.getInstance().addAndGetInsertDataCount(1);
                    log.debug("成功更新数据库: VehicleCommand size={}", 1);
                } else {
//                    Status.getInstance().addAndGetInsertErrDataCount(1);
                    log.error("更新数据库失败: VehicleCommand size={}", 1);
                }

                //返回正确ACK
                rocketMQUtil.sendACKToMQ(dataPacket, AckTypeEnum.SUCCESS, null);  //TODO:transferProtocol
            } else {
                //TODO: 若发送命令后未收到车辆反馈前程序异常重启，则需要从缓存或数据库中预先读取刚发送给车辆的命令

                log.error("错误的车辆命令执行反馈（未下发该命令）, 删除缓存中VehicleCommand！  VehicleCommand={}, VehicleExecuteCommandFeedbackDTO={}",
                        vehicleCommand != null ? vehicleCommand.toString() : "null",
                        vehicleExecuteCommandFeedbackDTO != null ? vehicleExecuteCommandFeedbackDTO.toString() : "null");

                vehicleCommandService.removeVehicleCommandFromMap(dataPacket.getVin());
                vehicleCommandService.deleteVehicleCommandFromCache(dataPacket.getVin());

                //返回错误ACK
                rocketMQUtil.sendACKToMQ(dataPacket, AckTypeEnum.ERROR, null);  //TODO:transferProtocol

                // TODO: 是否需要标记数据库反馈的消息错误
            }

        } catch (Exception e) {
            e.printStackTrace();

            log.error("处理车辆反馈命令执行结果异常！！");
        }
    }

    /**
     * 处理车辆发送的TBOX参数数据
     *
     * @param dataPacket
     */
    private void handleTBoxSettingsFeedback(DataPacket dataPacket) {
        TBoxSettingsDTO tBoxSettingsDTO = (TBoxSettingsDTO) dataPacket.parseToObject();

        if (tBoxSettingsDTO != null) {
            if (dataPacket.getDataType() == TBOX_SETTINGS_FEEDBACK) {
                log.info("查询TBox参数结果：vin={}, settings={}", tBoxSettingsDTO.getVin(), tBoxSettingsDTO.toString());
            } else if (dataPacket.getDataType() == SET_TBOX_SETTINGS_FEEDBACK) {
                log.info("设置TBox参数结果：vin={}, settings={}", tBoxSettingsDTO.getVin(), tBoxSettingsDTO.toString());
            } else {
                log.error("未知数据：dataType={}", dataPacket.getDataType());
            }

            //TODO:更新数据库

            //更新缓存
            writeTBoxSettingsToCache(tBoxSettingsDTO.getVin(), tBoxSettingsDTO);

            //返回ACK
//            rocketMQUtil.sendACKToMQ(dataPacket, AckTypeEnum.SUCCESS, null);  //TODO:transferProtocol
        }
    }

    /**
     * 处理车辆发送的OTA指令反馈数据
     *
     * @param dataPacket
     */
    public void handleVehicleOTACommandFeedBack(DataPacket dataPacket) {
        try {
            //1.更新OTA反馈数据到数据库
            //TODO

            //2.更新OTA反馈数据到缓存
            //TODO

            //3.转发OTA反馈数据到mq(发往OTA后端)
            rocketMQUtil.sendOTACommandFeedBackToMQ(dataPacket, null);  //TODO:transferProtocol

            //4.返回ACK
            rocketMQUtil.sendACKToMQ(dataPacket, AckTypeEnum.SUCCESS, null);  //TODO:transferProtocol
        } catch (Exception e) {
            e.printStackTrace();

            log.error("处理车辆发送的OTA命令反馈数据异常！！");
        }
    }

    public void writeTBoxSettingsToCache(String vin, TBoxSettingsDTO tBoxSettingsDTO) {
        redisUtil.writeToCache("TBoxSettings:" + vin, "TBoxSettings", tBoxSettingsDTO);
    }
}

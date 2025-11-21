package com.mcarcloud.tsp.dataservice.preprocess.util;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.MQMessageUserPropertyEnum;
import com.mcarcloud.tsp.dataservice.data.constant.VehicleDataTransferProtocolEnum;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class VehicleUtil {
    @Resource
    VehicleConnectedManager vehicleConnectedManager;

    @Resource
    MQTTUtil mqttUtil;

    @Resource
    TCPUtil tcpUtil;

    /**
     * 发送数据给车辆（使用messageExt用户属性指定的传输协议，若无则使用该车上传数据时所使用的协议）
     *
     * @param messageExt MQ接收的待发送数据
     */
    public void sendToVehicle(MessageExt messageExt) {
        byte[] payload = (messageExt.getBody() != null) ? messageExt.getBody() : new byte[0];
        String transferProtocol = messageExt.getUserProperty(MQMessageUserPropertyEnum.VEHICLE_DATA_TRANSFER_PROTOCOL);

        if (StringUtils.isNotEmpty(transferProtocol)) {
            sendToVehicle(payload, transferProtocol);
        } else {
            sendToVehicleByVehicleUsedTransferProtocol(payload);
        }
    }

    /**
     * @param receivedDataPacket 收到的数据DataPacket（不是要发送的ACK数据）
     * @param ackType
     */
    public void sendACKToVehicle(DataPacket receivedDataPacket, int ackType, final String transferProtocol) {
        byte[] payload = receivedDataPacket.createAck(ackType);
        sendToVehicle(payload, transferProtocol);
    }

    /**
     * 发送数据给车辆
     *
     * @param payload          待发送数据
     * @param transferProtocol 传输协议（TCP、MQTT）
     */
    public void sendToVehicle(final byte[] payload, final String transferProtocol) {
        if (StringUtils.isEmpty(transferProtocol)) {
            log.error("不支持的数据发送协议[未指定协议]，未发送给车辆, payload={}", DataUtil.toHexString(payload));
            return;
        }

        DataPacket dataPacket = DataPacket.create(payload, false);
        if (null != dataPacket) {
            switch (transferProtocol) {
                case VehicleDataTransferProtocolEnum.TCP:
                    tcpUtil.sendToVehicle(payload);
                    break;
                case VehicleDataTransferProtocolEnum.MQTT:
                    mqttUtil.sendToVehicle(payload);
                    break;
                default:
                    //不支持的协议
                    log.error("不支持的数据发送协议[{}]，未发送给车辆, payload={}", transferProtocol, DataUtil.toHexString(payload));
                    break;
            }
        } else {
            //不处理错误数据，应该在存入MQ前保证数据正确
            log.error("错误的发送数据，未发送给车辆, payload={}", DataUtil.toHexString(payload));
        }
    }

    public void sendToVehicleByVehicleUsedTransferProtocol(final byte[] payload) {
        DataPacket dataPacket = DataPacket.create(payload, false);
        if (null != dataPacket) {
            String vin = dataPacket.getVin();
            String vehicleUsedTransferProtocol = vehicleConnectedManager.getVehicleUsedTransferProtocol(vin);
            if (vehicleUsedTransferProtocol != null) {
                sendToVehicle(payload, vehicleUsedTransferProtocol);
            } else {
                log.error("无法发送数据，未指定传输协议且车辆未上传过数据, payload={}", DataUtil.toHexString(payload));
            }
        } else {
            //不处理错误数据，应该在存入MQ前保证数据正确
            log.error("错误的发送数据，未发送给车辆, payload={}", DataUtil.toHexString(payload));
        }
    }
}

package com.mcarcloud.tsp.dataservice.preprocess.util;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.preprocess.mqtt.service.IMqttPublishGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class MQTTUtil implements VehicleDataTransferInterface {
    @Resource
    @Lazy
    private IMqttPublishGateway iMqttPublishGateway;

    @Value("${spring.mqtt.enable}")
    private boolean enableMQTT;

    @Override
    public void sendToVehicle(final byte[] payload) {
        if (!enableMQTT) {
            log.debug("未启用MQTT协议，无法发送数据给车辆, payload={}", DataUtil.toHexString(payload));
            return;
        }

        try {
            DataPacket dataPacket = DataPacket.create(payload, false);
            String vin = dataPacket.getVin();
            String dataTypeStr = dataPacket.getDataTypeStr();

            String topic = "MD12/" + vin + "/DownstreamData";
            int qos = 0;

            log.debug("发送{}[MQTT]给车辆, vin={}, topic={}, qos={}, payload={}", dataTypeStr, vin, topic, qos, DataUtil.toHexString(payload));
            iMqttPublishGateway.sendToMqtt(topic, qos, payload);
        } catch (Exception e) {
            e.printStackTrace();

            log.error("无法发送[MQTT]给车辆, 发生异常, payload={}", DataUtil.toHexString(payload));
        }
    }

    public void sendToMQTT(String topic, int qos, byte[] payload) {
        if (!enableMQTT) {
            log.debug("未启用MQTT协议，无法发送数据, payload={}", DataUtil.toHexString(payload));
            return;
        }

        iMqttPublishGateway.sendToMqtt(topic, qos, payload);
    }

    public void sendToMQTT(String topic, int qos, String payload) {
        if (!enableMQTT) {
            log.debug("未启用MQTT协议，无法发送数据, payload={}", payload);
            return;
        }

        iMqttPublishGateway.sendToMqtt(topic, qos, payload);
    }
}

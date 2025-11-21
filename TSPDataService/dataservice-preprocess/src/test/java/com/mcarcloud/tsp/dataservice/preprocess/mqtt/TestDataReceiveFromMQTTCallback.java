package com.mcarcloud.tsp.dataservice.preprocess.mqtt;

import com.mcarcloud.tsp.dataservice.data.constant.MQMessageUserPropertyEnum;
import com.mcarcloud.tsp.dataservice.data.constant.VehicleDataTransferProtocolEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.concurrent.LinkedTransferQueue;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "spring.mqtt", name = "enable", havingValue = "true", matchIfMissing = false)
public class TestDataReceiveFromMQTTCallback {
    public static final LinkedTransferQueue<byte[]> messageQueue = new LinkedTransferQueue<>();

    public static final String MQTT_RECEIVED_TOPIC = "mqtt_receivedTopic";

    @Bean
    @ServiceActivator(inputChannel = "testMqttInboundChannel")
    public MessageHandler testMqttInbound() {
        return message -> {
            Message newMessage = MessageBuilder.fromMessage(message)
                    .setHeader(MQMessageUserPropertyEnum.VEHICLE_DATA_TRANSFER_PROTOCOL, VehicleDataTransferProtocolEnum.MQTT)
                    .build();

            Object topic = newMessage.getHeaders().get(MQTT_RECEIVED_TOPIC);
            byte[] payload = (byte[]) newMessage.getPayload();

            receiveMessage(payload);
        };
    }

    private void receiveMessage(byte[] bytes) {
        messageQueue.add(bytes);

        if (messageQueue.size() > 1024) {
            messageQueue.clear();
        }
    }

    public static byte[] waitForReceiveMessage(long blockingTimeout) throws InterruptedException {
        return messageQueue.poll(blockingTimeout, TimeUnit.MILLISECONDS);
    }
}

package com.mcarcloud.tsp.dataservice.preprocess;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.MQMessageUserPropertyEnum;
import com.mcarcloud.tsp.dataservice.data.constant.VehicleDataTransferProtocolEnum;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "spring.mqtt", name = "enable", havingValue = "true", matchIfMissing = false)
public class DataReceiveFromMQTTCallback {
    public static final String MQTT_RECEIVED_TOPIC = "mqtt_receivedTopic";

    @Value("${my.data-preprocess.new-thread-blocking-timeout}")
    private long newThreadBlockingTimeout;

    @Value("${my.data-preprocess.exceed-queue-size-to-create-new-thread}")
    private int exceedQueueSizeToCreateNewThread;

    @Resource
    private ThreadPoolTaskExecutor dataPreprocessExecutor;

    @Bean
    @ServiceActivator(inputChannel = "mqttInboundChannel")
    public MessageHandler mqttInbound() {
        return message -> {
            Message newMessage = MessageBuilder.fromMessage(message)
                    .setHeader(MQMessageUserPropertyEnum.VEHICLE_DATA_TRANSFER_PROTOCOL, VehicleDataTransferProtocolEnum.MQTT)
                    .build();

            preprocessAndAddMessageToQueue(newMessage);
        };
    }

    private void preprocessAndAddMessageToQueue(Message message) {
        Object topic = message.getHeaders().get(MQTT_RECEIVED_TOPIC);
        Object payload = message.getPayload();

        int messageQueueSizeBeforeAdd = DataPreprocessService.messageQueue.size();
        if (null != topic && null != payload) {
            long receiveDataCount = Status.getInstance().addReceiveData((String) topic, (byte[]) payload);

            log.debug("收到MQTT消息: topic={}, payLoad={}\n" +
                            "Total Receive MQTT Message count={}, messageQueue.size(before messageQueue.add)={}",
                    (String) topic, DataUtil.toHexString((byte[]) payload), receiveDataCount, messageQueueSizeBeforeAdd);

            DataPacket dataPacket = DataPacket.create((byte[]) payload, false); //检查数据包是否可解析  //TODO:预先分配空间，循环使用
            if (dataPacket != null) {  //数据包可解析
                DataPreprocessService.messageQueue.add(message);
            } else {  //数据包不可解析
                Status.getInstance().incrementAndGetReceiveErrDataCount();
                log.error("无法解析数据包（丢弃该数据包）: topic={}, payload={}", topic, DataUtil.toHexString((byte[]) payload));
            }

//            if (isNeedNewDataPreprocessThread(receiveDataCount, messageQueueSizeBeforeAdd + 1)) {
//                dataPreprocessService.dataPreprocess(newThreadBlockingTimeout);
//            }
        } else {
            log.error("收到错误的MQTT消息: topic = {}, payload = {}", topic, payload);

            Status.getInstance().addReceiveData(topic != null ? (String) topic : "", payload != null ? (byte[]) payload : new byte[0]);
            Status.getInstance().incrementAndGetReceiveErrDataCount();
        }
    }

    private boolean isNeedNewDataPreprocessThread(long receiveDataCount, int messageQueueSize) {
        if (messageQueueSize > exceedQueueSizeToCreateNewThread && receiveDataCount % (3 * exceedQueueSizeToCreateNewThread) == 0
                && dataPreprocessExecutor.getActiveCount() < dataPreprocessExecutor.getMaxPoolSize()) {
            log.info("创建新的数据处理线程: messageQueueSize = {}, receiveDataCount = {}, activeThreadCount = {}, maxPoolSize = {}",
                    messageQueueSize, receiveDataCount, dataPreprocessExecutor.getActiveCount(), dataPreprocessExecutor.getMaxPoolSize());
            return true;
        }
        return false;
    }

}

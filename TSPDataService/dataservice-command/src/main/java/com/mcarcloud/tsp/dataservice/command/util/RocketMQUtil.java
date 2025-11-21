package com.mcarcloud.tsp.dataservice.command.util;

import com.mcarcloud.tsp.dataservice.command.Status;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.MQDataTopicEnum;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class RocketMQUtil {
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    /**
     * @param receivedDataPacket 收到的数据DataPacket（不是要发送的ACK数据）
     * @param ackType
     * @param transferProtocol
     */
    public void sendACKToMQ(DataPacket receivedDataPacket, int ackType, String transferProtocol) {
        String mqTopic = MQDataTopicEnum.MD12_DownstreamData;
        DataPacket ackDataPacket = receivedDataPacket.createAckDataPacket(ackType);
        sendToMQ(ackDataPacket, mqTopic, transferProtocol);
    }

    public void sendCommandToMQ(DataPacket dataPacket, String transferProtocol) {
        String mqTopic = MQDataTopicEnum.MD12_Command_DownstreamData;
        sendToMQ(dataPacket, mqTopic, transferProtocol);
    }

    public void sendOTAToMQ(DataPacket dataPacket, String transferProtocol) {
        String mqTopic = MQDataTopicEnum.MD12_OTA_DownstreamData;
        sendToMQ(dataPacket, mqTopic, transferProtocol);
    }

    public void sendOTACommandFeedBackToMQ(DataPacket dataPacket, String transferProtocol) {
        String mqTopic = MQDataTopicEnum.MD12_OTA_UpstreamData_To_Web;
        sendToMQ(dataPacket, mqTopic, transferProtocol);
    }

    private boolean sendToMQ(DataPacket dataPacket, String mqTopic, String transferProtocol) {
        String vin = dataPacket.getVin();
        byte[] payload = dataPacket.toPayload();
        String keys = DataUtil.generateDataPacketKeys(dataPacket);
        long sendToMQNumber = Status.getInstance().incrementAndGetSendDataNumber();

        org.apache.rocketmq.common.message.Message message = DataUtil.convertToMQMessage(
                mqTopic, vin, keys, payload, sendToMQNumber, transferProtocol);
        try {
            SendResult sendResult = rocketMQTemplate.getProducer().send(message);
            Status.getInstance().addAndGetSendSuccessDataNumber(1);

            //TODO
//            if (sendResult.getSendStatus() != SendStatus.SEND_OK) {

            log.info("发送{}到MQ: topic={}, vin={}, payload={}", dataPacket.getDataTypeStr(), mqTopic, vin, DataUtil.toHexString(payload));
            return true;
//            }
        } catch (Exception e) {
            e.printStackTrace();

            Status.getInstance().addAndGetSendExceptionDataNumber(1);

            log.error("失败发送{}到MQ: topic={}, vin={}, payload={}", dataPacket.getDataTypeStr(), mqTopic, vin, DataUtil.toHexString(payload));
            return false;
        }
    }
}

package com.mcarcloud.tsp.dataservice.preprocess.util;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.MQMessageUserPropertyEnum;
import com.mcarcloud.tsp.dataservice.preprocess.Status;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class RocketMQUtil {
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 发往MQ（异步单个发送）
     *
     * @param m
     * @param index
     */
    public void asyncSendReceiveDataToMQ(org.apache.rocketmq.common.message.Message m, final int index) {
        try {
            rocketMQTemplate.getProducer().send(m, new SendCallback() {
                @Override
                public void onSuccess(SendResult sendResult) {
//                    log.debug("成功发送{}到MQ: topic={}, vin={}, payload={}", dataPacket.getDataTypeStr(), mqTopic, vin, DataUtil.toHexString(payload));
                    log.debug("成功异步单个发送到MQ：i={}", index);
                    Status.getInstance().addAndGetSendSuccessDataNumber(1);
                }

                @Override
                public void onException(Throwable e) {
                    log.error("异步单个发送到MQ异常: i={}, Exception={}", index, e.toString());
                    Status.getInstance().addAndGetSendExceptionDataNumber(1);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();

            log.error("异步单个发送到MQ异常: i={}, Exception={}", index, e.getMessage());
            Status.getInstance().addAndGetSendExceptionDataNumber(1);
        }
    }

    /**
     * 发往MQ（同步单个发送）
     *
     * @param m
     * @param index
     */
    public void syncSendReceiveDataToMQ(org.apache.rocketmq.common.message.Message m, final int index) {
        try {
            SendResult sendResult = rocketMQTemplate.getProducer().send(m);
            Status.getInstance().addAndGetSendSuccessDataNumber(1);
            if (sendResult.getSendStatus() == SendStatus.SEND_OK) {
                log.debug("成功同步单个发送到MQ：i={}", index);
            } else {
                log.warn("同步单个发送到MQ返回值：i={}, sendResult={}", index, sendResult.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();

            log.error("同步单个发送到MQ异常: i={}, Exception={}", index, e.getMessage());
            Status.getInstance().addAndGetSendExceptionDataNumber(1);
        }
    }

    /**
     * 发往MQ（异步批量发送）
     *
     * @param sendMessageList
     */
    public void batchAsyncSendReceiveDataToMQ(List<Message> sendMessageList) {
        final int sendSize = sendMessageList.size();
        if (sendMessageList != null && sendMessageList.size() > 0) {
            try {
                rocketMQTemplate.getProducer().send(sendMessageList, new SendCallback() {
                    @Override
                    public void onSuccess(SendResult sendResult) {
                        log.debug("成功异步批量发送到MQ：size={}", sendSize);

                        Status.getInstance().addAndGetSendSuccessDataNumber(sendSize);
                    }

                    @Override
                    public void onException(Throwable e) {
                        log.error("异步批量发送到MQ异常: size={}, Exception={}", sendSize, e.toString());
                        Status.getInstance().addAndGetSendExceptionDataNumber(sendSize);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();

                log.error("异步批量发送到MQ异常: size={}, Exception={}", sendSize, e.getMessage());
                Status.getInstance().addAndGetSendExceptionDataNumber(sendSize);
            }
        }
    }

    /**
     * 发往MQ（同步批量发送）
     *
     * @param sendMessageList
     */
    public void batchSyncSendReceiveDataToMQ(List<Message> sendMessageList) {
        if (sendMessageList != null && sendMessageList.size() > 0) {
            final int sendSize = sendMessageList.size();
            try {
                SendResult sendResult = rocketMQTemplate.getProducer().send(sendMessageList);
                Status.getInstance().addAndGetSendSuccessDataNumber(sendSize);
                if (sendResult.getSendStatus() == SendStatus.SEND_OK) {
                    log.debug("成功同步批量发送到MQ：size={}", sendSize);
                } else {
                    log.warn("同步批量发送到MQ返回值：size={}, sendResult={}", sendSize, sendResult.toString());
                }
            } catch (Exception e) {
                e.printStackTrace();

                log.error("同步批量发送到MQ异常: size={}, Exception={}", sendSize, e.getMessage());
                Status.getInstance().addAndGetSendExceptionDataNumber(sendSize);
            }
        }
    }
}

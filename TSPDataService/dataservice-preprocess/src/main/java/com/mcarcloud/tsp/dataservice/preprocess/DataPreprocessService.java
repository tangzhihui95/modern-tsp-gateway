package com.mcarcloud.tsp.dataservice.preprocess;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.*;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.preprocess.util.RocketMQUtil;
import com.mcarcloud.tsp.dataservice.preprocess.util.VehicleConnectedManager;
import com.mcarcloud.tsp.dataservice.preprocess.util.VehicleUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedTransferQueue;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class DataPreprocessService {
    /**
     * 其中每条Message的topic和payload均不为null，但payload可能等于byte[0]。
     */
    public static final LinkedTransferQueue<Message> messageQueue = new LinkedTransferQueue<>();

    @Value("${my.data-preprocess.alert-message-queue-size}")
    private int alertMessageQueueSize;

    @Value("${my.data-preprocess.enable-check-data-unit}")
    private boolean enableCheckDataUnit;

    @Value("${my.producer.is-send-async}")
    private boolean isSendAsync;
    @Value("${my.producer.is-send-batch}")
    private boolean isSendBatch;
    @Value("${my.producer.batch-send-frequency}")
    private int batchSendFrequency;
    @Value("${my.producer.handle-message-max-number-per-time}")
    private int handleMessageMaxNumberPerTime;
    @Value("${my.auto-feedback-success-ack-data-type}")
    private Integer[] autoFeedbackSuccessAckDataType;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Resource
    VehicleUtil vehicleUtil;

    @Resource
    RocketMQUtil rocketMQUtil;

    @Resource
    VehicleConnectedManager vehicleConnectedManager;

    /**
     * @param blockingTimeout -1:阻塞等待(take)，线程永不退出；>=0:延时等待(poll)，超过timeout时间未等到数据包即结束该线程。
     */
    // 指定使用beanname为dataPreprocessExecutor的线程池
    @Async("dataPreprocessExecutor")
    public void dataPreprocess(long blockingTimeout) {
        log.info("-------------------------------------DataPreprocessService start(blockingTimeout = {}, messageQueueSize = {})-------------------------------------",
                blockingTimeout, messageQueue.size());
        log.info("---isSendAsync={}, isSendBatch={}, batchSendFrequency={}, handleMessageMaxNumberPerTime={}, alertMessageQueueSize={}---",
                isSendAsync, isSendBatch, batchSendFrequency, handleMessageMaxNumberPerTime, alertMessageQueueSize);

        Status.getInstance().activeThreadCountPlusOne();

        init();

        Message message = null;
        String topic = null;
        byte[] payload = null;
        String transferProtocol = null;
        int messageQueueSize = 0;

        long beginStartTime = 0;
        long costTime;
        long sleepNanoSeconds;


        List<Message> handleMessageList = new ArrayList();
        List<org.apache.rocketmq.common.message.Message> sendMessageList = new ArrayList();

        DataPacket dataPacket;

        while (true) {
            try {
                if (isSendBatch) {
                    beginStartTime = System.nanoTime();
                    sendMessageList.clear();
                }
                handleMessageList.clear();

                //1.获取数据包
                if (blockingTimeout < 0) {
                    message = messageQueue.take();  //阻塞等待数据包
                } else {
                    message = messageQueue.poll(blockingTimeout, TimeUnit.MILLISECONDS);  //延时等待数据包
                    if (null == message) {
                        break;  //延时结束，未获取到数据包则结束该线程
                    }
                }

                handleMessageList.add(message);  //将阻塞等待获取到的数据包添加到处理队列
                messageQueue.drainTo(handleMessageList, handleMessageMaxNumberPerTime - 1);
                messageQueueSize = messageQueue.size();

                Status.getInstance().setMessageQueueSize(messageQueueSize);
                if (messageQueueSize > Status.getInstance().getMaxMessageQueueSize()) {
                    Status.getInstance().setMaxMessageQueueSize(messageQueueSize);
                    log.info("setMaxMessageQueueSize = {}, Status = {}", messageQueueSize, Status.getInstance().toString());
                }
                if (messageQueueSize > alertMessageQueueSize) {
                    //TODO:数据包已处理不过来，向管理员告警
                    log.warn("待发送数据包总数超过阈值!!!  messageQueueSize = {}, alertMessageQueueSize = {}, Status = {}", messageQueueSize, alertMessageQueueSize, Status.getInstance().toString());
                }

                log.debug("开始处理数据包：handleMessageListSize.size() = {}, Status = {}", handleMessageList.size(), Status.getInstance().toString());
                //2.逐条预处理数据包
                for (int i = 0; i < handleMessageList.size(); i++) {
                    topic = (String) handleMessageList.get(i).getHeaders().get(DataReceiveFromMQTTCallback.MQTT_RECEIVED_TOPIC);
                    payload = (byte[]) handleMessageList.get(i).getPayload();
                    transferProtocol = handleMessageList.get(i).getHeaders().get(MQMessageUserPropertyEnum.VEHICLE_DATA_TRANSFER_PROTOCOL) != null ?
                            (String) handleMessageList.get(i).getHeaders().get(MQMessageUserPropertyEnum.VEHICLE_DATA_TRANSFER_PROTOCOL) : null;

                    //3.1 解析数据包
                    dataPacket = parseMessageToDataPacket(topic, payload, transferProtocol);
                    if (dataPacket == null) {
                        log.error("i={}, 无法处理数据包，解析失败: transferProtocol = {}, topic = {}, payload = {}",
                                i, transferProtocol, topic, DataUtil.toHexString(payload));
                        continue;
                    }

                    log.debug("i={}, 处理数据包({}): vin = {}, transferProtocol = {}, topic = {}, payload = {}",
                            i, dataPacket.getDataTypeStr(), dataPacket.getVin(), transferProtocol, topic, DataUtil.toHexString(payload));

                    //3.2 是否接收该车数据包
                    if (!isReceiveThisVehicleDataPacket(dataPacket)) {
                        //TODO
                        continue;
                    }

                    //3.2.1 更新车辆连接状态（使用的传输协议等）
                    vehicleConnectedManager.updateVehicleConnectedStatus(dataPacket, topic, transferProtocol);

                    //3.3 校验数据单元（若配置）
                    if (enableCheckDataUnit) {
                        if (!dataPacket.isValidDataUnit()) {  //若数据单元不可解析，返回错误ACK
                            Status.getInstance().AddParseErrData(topic, payload);

                            log.error("无法解析数据单元（丢弃该数据包）: vin={}, dataType={}, collectTime={}, topic = {}, payload = {}",
                                    dataPacket.getVin(), dataPacket.getDataType(),
                                    dataPacket.getCollectTime() != null ? DataUtil.formatLocalDateTime(dataPacket.getCollectTime()) : "null",
                                    topic, DataUtil.toHexString(payload));
                            vehicleUtil.sendACKToVehicle(dataPacket, AckTypeEnum.ERROR, transferProtocol);  //向车辆返回错误ACK
                            continue;
                        }
                    }

                    //3.4 若该数据类型已设置为自动回复正确ACK，则向车辆发送正确ACK
                    if (isAutoFeedbackSuccessAckVehicleData(dataPacket.getDataType(), dataPacket.getAckType())) {
                        vehicleUtil.sendACKToVehicle(dataPacket, AckTypeEnum.SUCCESS, transferProtocol);
                    }

                    //3.5 转换为MQ消息类型
                    org.apache.rocketmq.common.message.Message m = DataUtil.convertToMQMessage(
                            MQDataTopicEnum.MD12_UpstreamData, dataPacket.getVin(), DataUtil.generateDataPacketKeys(dataPacket),
                            payload, Status.getInstance().incrementAndGetSendDataNumber(), null);  //TODO:transferProtocol

                    //4 发送到MQ
                    if (isSendBatch) {  //4.1批量发送加入队列
                        sendMessageList.add(m);
                    } else {  //4.1单个发送直接发送
                        if (isSendAsync) {
                            //4.2发往MQ（异步单个发送）
                            rocketMQUtil.asyncSendReceiveDataToMQ(m, i);
                        } else {
                            //4.2发往MQ（同步单个发送）
                            rocketMQUtil.syncSendReceiveDataToMQ(m, i);
                        }
                    }

                }

                if (isSendBatch) {  //4.2批量发送
                    if (isSendAsync) {
                        //4.2发往MQ（异步批量发送）
                        rocketMQUtil.batchAsyncSendReceiveDataToMQ(sendMessageList);
                    } else {
                        //4.2发往MQ（同步批量发送）
                        rocketMQUtil.batchSyncSendReceiveDataToMQ(sendMessageList);
                    }

                    costTime = System.nanoTime() - beginStartTime;
                    sleepNanoSeconds = (1000000000 / batchSendFrequency) - costTime;
                    if (handleMessageList.size() < handleMessageMaxNumberPerTime && sleepNanoSeconds > 0) {
                        try {
                            log.debug("Sleep {} nano seconds", sleepNanoSeconds);
                            TimeUnit.NANOSECONDS.sleep(sleepNanoSeconds);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        log.info("-------------------------------------DataPreprocessService end(blockingTimeout = {})-------------------------------------", blockingTimeout);

        Status.getInstance().activeThreadCountMinusOne();
    }

    @PreDestroy
    private void destroy() {
        log.info("关闭程序...Status = {}", Status.getInstance().toString());
    }

    private boolean isAutoFeedbackSuccessAckVehicleData(Integer dataType, Integer ackType) {
        try {
            for (int i = 0; i < autoFeedbackSuccessAckDataType.length; i += 2){
                if (autoFeedbackSuccessAckDataType[i].equals(dataType)
                        && autoFeedbackSuccessAckDataType[i+1].equals(ackType)) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private DataPacket parseMessageToDataPacket(String topic, byte[] payload, String transferProtocol) {
        if (transferProtocol == null || transferProtocol.equals(VehicleDataTransferProtocolEnum.TCP)) {
            return DataPacket.create(payload, false);
        } else {
            switch (DataTopicEnum.topicToEnum(topic)) {  //1.检查消息主题
                case MD12_IMEI_UpstreamData:
                case MD12_VIN_UpstreamData:  //1.1支持的消息主题
                    return DataPacket.create(payload, false);
                default:  //1.2不支持的消息主题
                    log.error("不支持的消息主题（丢弃该数据包）: topic = {}, payload = {}", topic, DataUtil.toHexString(payload));
                    return null;
            }
        }
    }

    private boolean isReceiveThisVehicleDataPacket(DataPacket dataPacket) {
        //TODO
//        if (!isVehicleRegistered()) {
//            log.warn("丢弃该数据包：车辆未注册");
//            return false;
//        }

//        if (dataPacket.getDataType() != DataTypeEnum.LOGIN) {
//            if (!isVehicleAlreadyLogin(dataPacket)) {
//                //告知车辆未登入
//                log.warn("丢弃该数据包：车辆未登入");
//                return false;
//            }
//        }

        return true;
    }

    private void init() {
        log.info("初始化消息中间件...");
        while (rocketMQTemplate.getProducer() == null) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        log.info("消息中间件初始化已完成");
    }

}

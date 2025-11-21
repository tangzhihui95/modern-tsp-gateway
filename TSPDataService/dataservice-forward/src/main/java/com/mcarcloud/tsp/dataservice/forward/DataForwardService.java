package com.mcarcloud.tsp.dataservice.forward;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.AckTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.DataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.EncryptionMethodEnum;
import com.mcarcloud.tsp.dataservice.data.constant.MQDataTopicEnum;
import com.mcarcloud.tsp.dataservice.data.pojo.dto.PlatformLoginDTO;
import com.mcarcloud.tsp.dataservice.data.pojo.dto.PlatformLogoutDTO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.forward.netty.client.NettyClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
public class DataForwardService {

    enum SendResult {
        /**
         * 发送成功，服务器已接收且数据正确
         */
        SUCCESS,
        /**
         * 已发送，服务器应答发送的数据格式或值错误
         */
        ACK_DATA_ERROR,
        /**
         * 已发送，服务器返回的ACK无法解析
         */
        PARSE_ACK_ERROR,
        /**
         * 发送失败，连续发送3次未收到服务器ACK
         */
        NO_ACK,
        /**
         * 发送失败，TCP未连接
         */
        DISCONNECT,
        /**
         * 发送数据无法解析（发送数据包结构或数据单元不符合国标）
         */
        PARSE_SEND_DATA_ERROR;
    }

    @Value("${platform.username}")
    private String platformUsername;

    @Value("${platform.password}")
    private String platformPassword;

    @Value("${platform.vin}")
    private String platformVin;

    @Value("${platform.enable_check_data}")
    private boolean enableCheckData;

    @Value("${platform.enable_check_ack_vin}")
    private boolean enableCheckAckVin;

    @Value("${platform.enable_check_ack_data_type}")
    private boolean enableCheckAckDataType;

    @Resource
    @Lazy
    NettyClient nettyClient;

    @Resource
    RedisTemplate redisTemplate;

    @Resource(name = "realtimeMessageRocketMQTemplate")
    private RocketMQTemplate realtimeMessageRocketMQTemplate;

    @Resource(name = "reissueMessageRocketMQTemplate")
    private RocketMQTemplate reissueMessageRocketMQTemplate;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 补发数据因断网等原因发往国家平台失败时存入该缓冲，若关闭程序时该缓冲有数据则会造成数据丢失。
     */
    private List<MessageExt> reissueMessageList = new ArrayList<>();

    /**
     * 最近一次登入key（登入平台成功后更新此值，断网或登出时该值不变）。为null时说明还未首次登入平台。
     */
    private String lastLoginKey = null;
    /**
     * 登入平台流水号（登入平台成功后、断网或登出时更新此值，值大于0表示可正常发数据isLogin，小于0表示无法发数据isLogout）
     */
    private int loginSequenceNumber = -1;
    /**
     * 是否收到本次登入平台成功消息（dataForward线程收到登入平台成功消息后才设为TRUE，即该消息之后的数据才为实时数据；下次登入平台前设为FALSE）
     */
    private boolean isReceiveLoginSuccessMessage = false;

    /**
     * 是否正在TCP连接或登入平台中
     */
    private AtomicBoolean isConnectingOrLoggingPlatform = new AtomicBoolean(false);

    //TODO:更改平台登入登出处理方式：平台登入或登出时，发送登入登出数据包（payload）到mq，主线程通过读取到MQ里的登入登出数据包做平台登入登出，并通过记录登入时间，将登入时间之前的数据转换为补发数据。
    // 指定使用beanname为dataForwardExecutor的线程池
    @Async("dataForwardExecutor")
    public void asyncConnectOrLoginPlatform(boolean isAutoLoginPlatform) {
        log.info("-------------------------------------AsyncConnectOrLoginPlatform start: isAutoLoginPlatform={} -------------------------------------",
                isAutoLoginPlatform);
        if (isConnectingOrLoggingPlatform.compareAndSet(false, true)) {
            try {
                nettyClient.connectPlatform();

                while (!nettyClient.isActive()) {
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                if (isAutoLoginPlatform) {
                    if (!platformLogin()) {
                        isConnectingOrLoggingPlatform.set(false);
                        nettyClient.disconnectPlatform();  //登入平台失败，关闭TCP连接（会触发channelInactive函数回调，在该函数中延迟后重新连接登录）
                    }
                } else {
                    log.info("请手动登入平台");
                }
            } finally {
                isConnectingOrLoggingPlatform.set(false);
            }
        } else {
            log.warn("正在连接中，不能重复连接！");
        }
        log.info("-------------------------------------AsyncConnectOrLoginPlatform end-------------------------------------");
    }

    // 指定使用beanname为dataForwardExecutor的线程池
    @Async("dataForwardExecutor")
    public void dataForward() {
        log.info("-------------------------------------DataForwardService start-------------------------------------");
        Status.getInstance().activeThreadCountPlusOne();

        init();

        String topic;
        byte[] payload;
        SendResult sendResult;
        MessageExt messageExt;
        DataPacket dataPacket;
        boolean isShutdown = false;

        while (!isShutdown) {
            List<MessageExt> messageExtList = pullRealtimeAndReissueMessages();  //从RocketMQ拉取数据（若拉取后未处理完程序被关闭则可能丢失数据或因位点未及时提交下次重复拉取相同数据）
            if (messageExtList == null || messageExtList.size() == 0) {
                continue;  //未拉取到数据，继续拉取
            }

            log.debug("开始处理数据包：size={}", messageExtList.size());
            for (int i = 0; i < messageExtList.size(); i++) {
                log.debug("i={}, 处理数据包：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));

                messageExt = messageExtList.get(i);
                topic = (messageExt.getTopic() != null) ? messageExt.getTopic() : "";
                payload = (messageExt.getBody() != null) ? messageExt.getBody() : new byte[0];

                //1.丢弃首次登入平台前数据
                if (lastLoginKey == null) {
                    log.warn("尚未首次登入平台（丢弃该数据包）： topic={}, payload={}", topic, DataUtil.toHexString(payload));
                    continue;  //尚未首次登入平台，丢弃该数据包
                }

                //2.解析自定义通知数据
                if (isPlatformLoginSuccessMessage(messageExt)) {
                    String loginKey = new String(payload);
                    if (lastLoginKey.equals(loginKey)) {
                        log.info("收到登入平台成功MessageExt!  loginKey={}", loginKey);
                        setReceiveLoginSuccessMessage(true);
                    } else {
                        log.info("旧的登入平台成功MessageExt（丢弃该数据包）!  旧loginKey={}, 当前loginKey={}", loginKey, lastLoginKey);
                    }
                    continue;
                } else if (isPlatformLogoutSuccessMessage(messageExt)) {
                    String loginKey = new String(payload);
                    if (lastLoginKey.equals(loginKey)) {
                        log.info("收到登出平台成功MessageExt!  loginKey={}", loginKey);
                    } else {
                        log.info("旧的登出平台成功MessageExt（丢弃该数据包）!  旧loginKey={}, 当前loginKey={}", loginKey, lastLoginKey);
                    }
                    continue;
                }

                //3.解析转发数据
                if (isLogin() && isReceiveLoginSuccessMessage()) {  //已登入平台且收到登入平台成功MessageExt
                    //3.1解析数据
                    switch (topic) {
                        case MQDataTopicEnum.MD12_UpstreamData:  //实时数据（包括车辆登入、实时、补发、登出数据）
                            dataPacket = DataPacket.create(payload, enableCheckData); //TODO:预先分配空间，循环使用
                            break;
                        case MQDataTopicEnum.MD12_ReissueData:  //补发数据（平台补发，包括车辆登入、实时、补发、登出数据，其中车辆实时数据在转发时会转换成补发数据）
                            dataPacket = DataPacket.create(payload, enableCheckData); //TODO:预先分配空间，循环使用
                            if (dataPacket != null && dataPacket.getDataType() == DataTypeEnum.REAL_TIME_DATA) {
                                log.debug("实时数据转补发数据，实时数据={}", DataUtil.toHexString(payload));
                                payload = DataUtil.toReissuePayload(payload);
                                dataPacket = DataPacket.create(payload, enableCheckData);
                            }
                            break;
                        default:
                            log.error("不支持的消息主题（丢弃该数据包）: topic = {}, payload = {}", topic, DataUtil.toHexString(payload));
                            Status.getInstance().incrementAndGetUnsupportedTopicDataCount();
                            continue;  //丢弃该数据包
                    }
                    if (dataPacket == null) {
                        log.error("无法解析数据包（丢弃该数据包）: topic = {}, payload = {}", topic, DataUtil.toHexString(payload));
                        Status.getInstance().incrementAndGetParseErrDataCount();
                        continue;  //丢弃该数据
                    }

                    //3.2转发数据
                    switch (dataPacket.getDataType()) {
                        case DataTypeEnum.LOGIN:
                            log.debug("发送车辆登入数据：topic={}, payload={}", topic, DataUtil.toHexString(payload));
                            sendResult = sendToPublicPlatform(payload);
                            break;
                        case DataTypeEnum.REAL_TIME_DATA:
                            log.debug("发送车辆实时数据：topic={}, payload={}", topic, DataUtil.toHexString(payload));
                            sendResult = sendToPublicPlatform(payload);
                            break;
                        case DataTypeEnum.HISTORICAL_DATA:
                            log.debug("发送车辆补发数据：topic={}, payload={}", topic, DataUtil.toHexString(payload));
                            sendResult = sendToPublicPlatform(payload);
                            break;
                        case DataTypeEnum.LOGOUT:
                            log.debug("发送车辆登出数据：topic={}, payload={}", topic, DataUtil.toHexString(payload));
                            sendResult = sendToPublicPlatform(payload);
                            break;
                        default:
                            log.error("不支持的数据类型（丢弃该数据）: type = {}, payload = {}", dataPacket.getDataType(), DataUtil.toHexString(payload));
                            Status.getInstance().incrementAndGetUnsupportedTypeDataCount();
                            continue;  //丢弃该数据
                    }
                    switch (sendResult) {
                        case SUCCESS:
                            //empty
                            continue;  //继续发送下个数据
                        case ACK_DATA_ERROR:
                        case PARSE_ACK_ERROR:
                        case PARSE_SEND_DATA_ERROR:
                            //empty
                            continue;  //丢弃数据
                        case NO_ACK:
                            nettyClient.disconnectPlatform();  //断开网络连接（触发channelInactive回调）

                            //执行最后的“将发送失败（无法发送）数据缓存”
                            break;
                        case DISCONNECT:
                            //empty

                            //执行最后的“将发送失败（无法发送）数据缓存”
                            break;
                        default:
                            //Should not happen
                            continue;  //丢弃数据
                    }
                } else {
                    //未登入平台（未登入、网络中断、连续3次发送未收到服务器ACK等情形）

                    //执行最后的“将发送失败（无法发送）数据缓存”
                }

                //4.将发送失败（无法发送）数据缓存
                if (isRealtimeMessage(messageExt)) {
                    sendRealtimeMessageToReissueMQ(messageExt);  //实时数据存入补发MQ
                } else {
                    remainingReissueMessageToBuffer(messageExtList, i);  //剩余补发数据均存入内存缓冲，若关闭程序时该缓冲有数据则会造成数据丢失。
                    break;  //跳出循环
                }
            }
        }

        log.info("-------------------------------------DataForwardService end-------------------------------------");

        Status.getInstance().activeThreadCountMinusOne();
    }

    private void init() {
        log.info("初始化消息中间件...");
        while (realtimeMessageRocketMQTemplate.getConsumer() == null
                || reissueMessageRocketMQTemplate.getConsumer() == null
                || !realtimeMessageRocketMQTemplate.getConsumer().isRunning()
                || !reissueMessageRocketMQTemplate.getConsumer().isRunning()
                || rocketMQTemplate.getProducer() == null) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        log.info("消息中间件初始化已完成");
    }

    /**
     * 补发数据移到补发内存缓冲
     *
     * @param messageExtList
     * @param i              messageExtList中从i位置（含）往后的均为平台补发数据
     */
    private void remainingReissueMessageToBuffer(List<MessageExt> messageExtList, int i) {
        for (; i < messageExtList.size(); i++) {
            log.info("补发数据移到补发内存缓冲：{}", DataUtil.messageExtToString(messageExtList.get(i)));
            reissueMessageList.add(messageExtList.get(i));
        }
    }

    /**
     * 实时数据存入补发消息队列
     *
     * @param messageExt
     */
    private void sendRealtimeMessageToReissueMQ(MessageExt messageExt) {
        log.debug("实时数据存入补发消息队列：LoginKey={}, {}", lastLoginKey, DataUtil.messageExtToString(messageExt));
        rocketMQTemplate.send(MQDataTopicEnum.MD12_ReissueData,
                MessageBuilder.withPayload(messageExt.getBody()).setHeader("LoginKey", lastLoginKey).build());
    }

    /**
     * @return 要么全是实时数据，要么全是补发数据，要么队列前面实时数据后面补发数据
     */
    private List<MessageExt> pullRealtimeAndReissueMessages() {
        int realtimeMessageSize = 0;
        int reissueMessageSize = 0;
        List<MessageExt> list = realtimeMessageRocketMQTemplate.receive(MessageExt.class, 500);  //拉取实时数据
        realtimeMessageSize = (list != null ? list.size() : 0);
        if (list != null && list.size() < realtimeMessageRocketMQTemplate.getConsumer().getPullBatchSize() && isLogin() && isReceiveLoginSuccessMessage()) {
            //实时数据处理有空闲，如果有补发数据就拉取
            if (reissueMessageList.size() > 0) {
                //上次拉取的补发数据未发送成功，再次发送
                if (!log.isDebugEnabled()) {
                    log.info("补发内存缓冲数据移到发送缓冲：size={}", reissueMessageList.size());
                }
                list.addAll(reissueMessageList);
                reissueMessageList.clear();
            } else {
                //从补发消息队列拉取补发数据
                List<MessageExt> rList = reissueMessageRocketMQTemplate.receive(MessageExt.class, 10);
                if (rList != null && rList.size() > 0) {
                    if (!log.isDebugEnabled()) {
                        log.info("补发消息队列数据拉取到发送缓冲：size={}", rList.size());
                    }
                    list.addAll(rList);
                    reissueMessageSize = rList.size();
                }
            }
        }

        if (list != null && list.size() > 0) {
            log.debug("实时消息队列数据拉取到发送缓冲：size={}, 补发消息队列数据拉取到发送缓冲：size={}, 补发内存缓冲数据移到发送缓冲：size={}",
                    realtimeMessageSize, reissueMessageSize, (list.size() - realtimeMessageSize - reissueMessageSize));
        }

        return list;
    }

    public boolean isLogin() {
        return loginSequenceNumber > 0;
    }

    public boolean isReceiveLoginSuccessMessage() {
        return isReceiveLoginSuccessMessage;
    }

    public void setReceiveLoginSuccessMessage(boolean isReceiveLoginSuccessMessage) {
        this.isReceiveLoginSuccessMessage = isReceiveLoginSuccessMessage;
    }

    private boolean isRealtimeMessage(MessageExt messageExt) {
        return MQDataTopicEnum.MD12_UpstreamData.equals(messageExt.getTopic());
    }

    private boolean isReissueMessage(MessageExt messageExt) {
        return MQDataTopicEnum.MD12_ReissueData.equals(messageExt.getTopic());
    }

    private boolean isPlatformLoginSuccessMessage(MessageExt messageExt) {
        String tags = messageExt.getTags();
        return tags != null && tags.equals("PlatformLogin");
    }

    private boolean isPlatformLogoutSuccessMessage(MessageExt messageExt) {
        String tags = messageExt.getTags();
        return tags != null && tags.equals("PlatformLogout");
    }

    @PreDestroy
    public void destory() {
        log.info("关闭程序，断开连接中...");

        platformLogout();

        nettyClient.disconnectPlatform();

        log.info("连接已断开");
    }

    /**
     * 阻塞直到登入平台成功或连接断开登入平台失败时返回
     */
    public boolean platformLogin() {
        if (!nettyClient.isActive()) {
            log.warn("TCP未连接，无法登入平台！");
            return false;
        }

        if (!isLogin()) {
            setReceiveLoginSuccessMessage(false);

            LocalDateTime curDateTime = DataUtil.now();
            int sequenceNumber = DataUtil.generatePlatformLoginSequenceNumber(curDateTime);
            log.info("正在登入平台...登入流水号:{}", sequenceNumber);

            PlatformLoginDTO platformLoginDTO = new PlatformLoginDTO(curDateTime, sequenceNumber, EncryptionMethodEnum.UNENCRYPTED, platformUsername, platformPassword);
            DataPacket dataPacket = new DataPacket(DataTypeEnum.PLATFORM_LOGIN, AckTypeEnum.COMMAND, platformVin, EncryptionMethodEnum.UNENCRYPTED, platformLoginDTO.toData());
            SendResult sendResult = sendToPublicPlatform(dataPacket.toPayload());
            if (sendResult == SendResult.SUCCESS) {
                log.info("登入平台成功！  登入流水号:{}", sequenceNumber);

                handlePlatformLoginSuccess(curDateTime, sequenceNumber);

            } else if (sendResult == SendResult.ACK_DATA_ERROR) {
                log.error("登入平台失败，服务器返回发送的数据错误！！！  登入流水号:{}", sequenceNumber);
            } else if (sendResult == SendResult.PARSE_ACK_ERROR) {
                log.error("登入平台失败，服务器返回的ACK无法解析！！！  登入流水号:{}", sequenceNumber);
            } else if (sendResult == SendResult.NO_ACK) {
                log.error("无法登入平台，未收到服务器ACK！！！  登入流水号:{}", sequenceNumber);
            } else if (sendResult == SendResult.DISCONNECT) {
                log.error("无法登入平台，TCP未连接！！！  登入流水号:{}", sequenceNumber);
            } else if (sendResult == SendResult.PARSE_SEND_DATA_ERROR) {
                log.error("无法登入平台，发送数据无法解析（发送数据包结构或数据单元不符合国标）！！！  登入流水号:{}", sequenceNumber);
            }
        } else {
            log.warn("已登入，不能重复登入平台！");
        }

        return isLogin();
    }

    public void handlePlatformLoginSuccess(LocalDateTime curDateTime, int sequenceNumber) {
        String loginKey = DataUtil.createLoginKey(curDateTime, sequenceNumber);
        setLoginPlatform(loginKey, sequenceNumber);

        if (DataUtil.updateStoredPlatformLoginSequenceNumber(curDateTime, sequenceNumber)) {
            log.info("成功更新本地登入流水号！  sequenceNumber={}, createDateTime={}", sequenceNumber, curDateTime);
        } else {
            log.error("无法更新本地登入流水号！！！  sequenceNumber={}, createDateTime={}", sequenceNumber, curDateTime);
        }

        sendPlatformLoginSuccessMessage(loginKey, sequenceNumber);
    }

    private void setLoginPlatform(String loginKey, int sequenceNumber) {
        if (!isLogin()) {
            lastLoginKey = loginKey;
            loginSequenceNumber = sequenceNumber;
            log.info("设置状态为：已登入平台！  loginKey={}, sequenceNumber={}", loginKey, sequenceNumber);
        } else {
            log.warn("已设置状态为登入平台，无需重复设置！  loginKey={}, sequenceNumber={};  lastLoginKey={}, loginSequenceNumber={}",
                    loginKey, sequenceNumber, lastLoginKey, loginSequenceNumber);
        }
    }

    private void sendPlatformLoginSuccessMessage(String loginKey, int sequenceNumber) {
        log.info("发送平台登入成功消息到MQ");
        rocketMQTemplate.send(MQDataTopicEnum.MD12_UpstreamData + ":" + "PlatformLogin",
                MessageBuilder.withPayload(loginKey).setHeader("SequenceNumber", sequenceNumber).build());
    }

    /**
     * 阻塞直到登出平台成功或连接断开登出平台失败时返回
     */
    public boolean platformLogout() {
        if (isLogin()) {
            try {
                int sequenceNumber = loginSequenceNumber;
                log.info("正在登出平台...登出流水号:{}", sequenceNumber);

                PlatformLogoutDTO platformLogoutDTO = new PlatformLogoutDTO(DataUtil.now(), sequenceNumber);
                DataPacket dataPacket = new DataPacket(DataTypeEnum.PLATFORM_LOGOUT, AckTypeEnum.COMMAND, platformVin, EncryptionMethodEnum.UNENCRYPTED, platformLogoutDTO.toData());
                SendResult sendResult = sendToPublicPlatform(dataPacket.toPayload());
                if (sendResult == SendResult.SUCCESS) {
                    log.info("登出平台成功！  登出流水号:{}", sequenceNumber);

                    handlePlatformLogoutSuccess(lastLoginKey, sequenceNumber);

                } else if (sendResult == SendResult.ACK_DATA_ERROR) {
                    log.error("登出平台失败，服务器应答发送的数据格式或值错误！！！  登出流水号:{}", sequenceNumber);
                } else if (sendResult == SendResult.PARSE_ACK_ERROR) {
                    log.error("登出平台失败，服务器返回的ACK无法解析！！！  登出流水号:{}", sequenceNumber);
                } else if (sendResult == SendResult.NO_ACK) {
                    log.error("无法登出平台，未收到服务器ACK！！！  登出流水号:{}", sequenceNumber);
                } else if (sendResult == SendResult.DISCONNECT) {
                    log.error("无法登出平台，TCP未连接！！！  登出流水号:{}", sequenceNumber);
                } else if (sendResult == SendResult.PARSE_SEND_DATA_ERROR) {
                    log.error("无法登出平台，发送数据无法解析（发送数据包结构或数据单元不符合国标）！！！  登出流水号:{}", sequenceNumber);
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
                log.error("无法登出平台，无登出流水号！！！");
            }
        } else {
            log.warn("未登入，无需登出平台！");
        }

        return !isLogin();
    }

    public void handlePlatformLogoutSuccess(String loginKey, int sequenceNumber) {
        setLogoutPlatform();

        sendPlatformLogoutSuccessMessage(loginKey, sequenceNumber);
    }

    public void setLogoutPlatform() {
        if (isLogin()) {
            loginSequenceNumber = -1;
            log.info("设置状态为：已登出平台！  lastLoginKey={}", lastLoginKey);
        } else {
            log.warn("未登入，无需设置状态为登出平台！  lastLoginKey={}", lastLoginKey);
        }
    }

    private void sendPlatformLogoutSuccessMessage(String loginKey, int sequenceNumber) {
        log.info("发送平台登出成功消息到MQ");
        rocketMQTemplate.send(MQDataTopicEnum.MD12_UpstreamData + ":" + "PlatformLogout",
                MessageBuilder.withPayload(loginKey).setHeader("SequenceNumber", sequenceNumber).build());
    }

    /**
     * 通过TCP发送数据到国家平台，阻塞等待国家平台ACK，解析该ACK返回发送结果。
     *
     * @param bytes 符合国标数据包结构和定义的数据
     * @return 发送结果
     */
    private SendResult sendToPublicPlatform(byte[] bytes) {
        DataPacket dataPacket = DataPacket.create(bytes, enableCheckData);
        if (dataPacket == null) {
            log.error("发送数据无法解析（发送数据包结构或数据单元不符合国标）！！！  payload={}", DataUtil.toHexString(bytes));
            return SendResult.PARSE_SEND_DATA_ERROR;
        }

        for (int i = 1; i <= 3; i++) {
            if (i > 1) {
                log.debug("第{}次发送，  VIN={}, payload={}", i, dataPacket.getVin(), DataUtil.toHexString(bytes));
            }

            if (!nettyClient.isActive()) {
                log.error("发送失败，TCP未连接！！！  VIN={}, payload={}", dataPacket.getVin(), DataUtil.toHexString(bytes));
                return SendResult.DISCONNECT;
            }

            nettyClient.sendMsg(bytes);

            try {
                while (true) {  //获取到本次发送数据的ACK或超时未获取到ACK时跳出循环
                    byte[] ackBytes = nettyClient.getAckQueue().poll(60 * 1000, TimeUnit.MILLISECONDS);  //阻塞等待ACK（直到获取到ACK或timeout）
                    if (null == ackBytes) {  //未收到服务器ACK
                        log.warn("超时未收到服务器ACK！！！  VIN={}, payload={}", dataPacket.getVin(), DataUtil.toHexString(bytes));
                        break;
                    } else {
                        DataPacket ackPacket = DataPacket.create(ackBytes, enableCheckData);
                        if (ackPacket != null) {
                            if (enableCheckAckVin && !ackPacket.getVin().equals(dataPacket.getVin())) {  //若开启检查ACK里VIN，则检查ACK里VIN与当前发送数据里VIN是否一致
                                log.error("获取到ACK但不是当前发送数据的ACK（ACK里 VIN={} 与发送数据里 VIN={} 不一致），重新获取ACK！！！  VIN={}, payload={}",
                                        ackPacket.getVin(), dataPacket.getVin(), dataPacket.getVin(), DataUtil.toHexString(bytes));
                                continue;
                            }
                            if (enableCheckAckDataType && ackPacket.getDataType() != dataPacket.getDataType()) {  //若开启检查ACK命令标识，则检查ACK命令标识与发送的数据命令标识是否一致
                                log.error("获取到ACK但不是当前发送数据的ACK（ACK里 命令标识={} 与发送数据里 命令标识={} 不一致），重新获取ACK！！！  ACK={}, payload={}",
                                        ackPacket.getDataType(), dataPacket.getDataType(), DataUtil.toHexString(ackBytes), DataUtil.toHexString(bytes));
                                continue;
                            }

                            switch (ackPacket.getAckType()) {
                                case AckTypeEnum.SUCCESS:
                                    log.debug("发送成功，成功向国家平台发送数据：报文时间={}, 国标报文内容={}, 车辆VIN={}",
                                            DataUtil.formatLocalDateTime(dataPacket.getCollectTime()), DataUtil.toHexString(bytes), dataPacket.getVin());
                                    return SendResult.SUCCESS;
                                default:
                                    //TODO
//                                    String topic = "MD12/" + ackPacket.getVin() + "/DownstreamData";
//                                    int qos = 1;
//                                    iMqttPublishGateway.sendToMqtt(topic, qos, ackBytes);
                                    log.error("已发送，服务器应答发送的数据格式或值错误: ACK={}, VIN={}, payload={}",
                                            DataUtil.toHexString(ackBytes), dataPacket.getVin(), DataUtil.toHexString(bytes));
                                    return SendResult.ACK_DATA_ERROR;
                            }
                        } else {
                            log.error("已发送，服务器返回的ACK无法解析: ACK={}, VIN={}, payload={}",
                                    DataUtil.toHexString(ackBytes), dataPacket.getVin(), DataUtil.toHexString(bytes));
                            return SendResult.PARSE_ACK_ERROR;
                        }
                    }
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
                log.error("获取ACK异常: InterruptedException！！！  VIN={}, payload={}", dataPacket.getVin(), DataUtil.toHexString(bytes));
                //return -2;  //获取ACK异常，尝试3次都失败再返回SendResult.NO_ACK
            }
        }
        log.error("发送失败，连续发送3次未收到服务器ACK！！！  VIN={}, payload={}", dataPacket.getVin(), DataUtil.toHexString(bytes));
        return SendResult.NO_ACK;  //发送3次，每次间隔1分钟都未收到ACK
    }

    public String getLastLoginKey() {
        return lastLoginKey;
    }

    public void setLastLoginKey(String lastLoginKey) {
        this.lastLoginKey = lastLoginKey;
    }

    private void exit() {
        System.exit(-1);
    }
}

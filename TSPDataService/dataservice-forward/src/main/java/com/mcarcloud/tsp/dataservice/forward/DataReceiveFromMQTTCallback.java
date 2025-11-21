package com.mcarcloud.tsp.dataservice.forward;

import cn.hutool.core.util.HexUtil;
import com.mcarcloud.tsp.dataservice.forward.netty.client.NettyClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.MessageHandler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

@Slf4j
@Component
public class DataReceiveFromMQTTCallback {
    public static final String MQTT_RECEIVED_TOPIC = "mqtt_receivedTopic";

    @Resource
    private ThreadPoolTaskExecutor dataForwardExecutor;

    @Resource
    private DataForwardService dataForwardService;

    @Resource
    NettyClient nettyClient;

    @Value("${platform.username}")
    private String platformUsername;

    private String dataForwardServiceCommandTopic;

    @PostConstruct
    public void init() {
        dataForwardServiceCommandTopic = "DataForwardService/" + platformUsername + "/Command";

        Status.getInstance().setMaxPoolSize(dataForwardExecutor.getMaxPoolSize());
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttInboundChannel")
    public MessageHandler mqttInbound() {
        return message -> {
            long receiveDataCount = Status.getInstance().incrementAndGetReceiveDataCount();

            Object topic = message.getHeaders().get(MQTT_RECEIVED_TOPIC);
            Object payload = message.getPayload();
            if (null != topic && null != payload) {
                log.debug("Receive MQTT Message: topic={}, payLoad={}, totalReceiveMessageCount={}",
                        (String) topic, HexUtil.format(HexUtil.encodeHexStr((byte[]) payload)), receiveDataCount);

                if (((String) topic).equals(dataForwardServiceCommandTopic)) {
                    if (new String((byte[]) payload).equals("01")) {
                        log.info("收到命令：建立TCP连接并登入平台");
                        nettyClient.reconnectOrLoginPlatform(true);
                    } else if (new String((byte[]) payload).equals("02")) {
                        log.info("收到命令：登出平台并断开TCP连接");
                        dataForwardService.platformLogout();
                        nettyClient.disconnectPlatformAndNotAutoConnectOnce();
                    } else if (new String((byte[]) payload).equals("05")) {
                        log.info("收到命令：建立TCP连接");
                        nettyClient.reconnectOrLoginPlatform(false);
                    } else if (new String((byte[]) payload).equals("06")) {
                        log.info("收到命令：登入平台");
                        dataForwardService.platformLogin();
                    } else if (new String((byte[]) payload).equals("07")) {
                        log.info("收到命令：登出平台");
                        dataForwardService.platformLogout();
                    } else if (new String((byte[]) payload).equals("03")) {
                        log.info("收到命令：断开TCP连接");
                        nettyClient.disconnectPlatformAndNotAutoConnectOnce();
                    } else if (payload.equals("GetStatus")) {
                        //TODO
                    } else {

                    }
                }
            } else {
                log.error("Receive Err MQTT Message : topic = {}, payload = {}", topic, payload);
                Status.getInstance().incrementAndGetReceiveErrDataCount();
            }

        };
    }

}

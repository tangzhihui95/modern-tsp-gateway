package com.mcarcloud.tsp.dataservice.command;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@RocketMQMessageListener(topic = "${rocketmq.consumer.ota-downstream-data-from-web-topic}",
        consumerGroup = "${rocketmq.consumer.ota-downstream-data-from-web-group}",
        nameServer = "${rocketmq.name-server}",
        accessKey = "${rocketmq.consumer.access-key}",
        secretKey = "${rocketmq.consumer.secret-key}")
@Component
@ConditionalOnProperty(prefix = "my", name = "enable-handle-ota-command", havingValue = "true", matchIfMissing = false)
@Slf4j
public class HuDaOTACommandFromWebListener implements RocketMQListener<MessageExt> {

    @Resource
    HuDaHandleCommandService huDaHandleCommandService;

    @Override
    public void onMessage(MessageExt messageExt) {
        //1.保存升级指令到数据库
        //TODO

        //2.保存升级指令到缓存
        //TODO

        //3.发送升级指令给车
        huDaHandleCommandService.handleOTACommandMessage(messageExt);
    }
}

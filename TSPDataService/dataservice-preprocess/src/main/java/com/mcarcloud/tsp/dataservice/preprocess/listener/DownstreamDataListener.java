package com.mcarcloud.tsp.dataservice.preprocess.listener;

import com.mcarcloud.tsp.dataservice.preprocess.util.VehicleUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@RocketMQMessageListener(topic = "${rocketmq.consumer.downstreamdata-topic}",
        consumerGroup = "${rocketmq.consumer.downstreamdata-group}",
        nameServer = "${rocketmq.name-server}",
        accessKey = "${rocketmq.consumer.access-key}",
        secretKey = "${rocketmq.consumer.secret-key}",
        messageModel = MessageModel.BROADCASTING)  //TODO:暂时设置为广播模式，保证启动多个程序实例后，每个程序都能获取订阅主题的所有消息（带来的问题：
                                                   // 问题1.多TCP实例需要区分消息是发给哪个主机的，后续可设置发送命令消息中TAGS为IP:PORT（或自己写代码过滤），接收消息使用TAGS过滤；
                                                   // 问题2.多MQTT实例都收到消息会导致重复发送命令，可参照上面增加发送命令消息中TAGS为IP:PORT（或自己写代码过滤））
@Component
@Slf4j
public class DownstreamDataListener implements RocketMQListener<MessageExt> {

    @Resource
    VehicleUtil vehicleUtil;

    @Override
    public void onMessage(MessageExt messageExt) {
        vehicleUtil.sendToVehicle(messageExt);
    }
}

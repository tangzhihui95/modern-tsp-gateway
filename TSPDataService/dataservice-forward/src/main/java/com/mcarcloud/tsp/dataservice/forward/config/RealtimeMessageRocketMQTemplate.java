package com.mcarcloud.tsp.dataservice.forward.config;

import com.mcarcloud.tsp.dataservice.data.constant.MQDataTopicEnum;
import org.apache.rocketmq.spring.annotation.ExtRocketMQConsumerConfiguration;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

//@ExtRocketMQConsumerConfiguration(topic = "${rocketmq.consumer.real-time-message-topic}", group = "${rocketmq.consumer.real-time-message-group}")
@ExtRocketMQConsumerConfiguration(topic = MQDataTopicEnum.MD12_UpstreamData, group = "${rocketmq.consumer.real-time-message-group}")
public class RealtimeMessageRocketMQTemplate extends RocketMQTemplate {
}

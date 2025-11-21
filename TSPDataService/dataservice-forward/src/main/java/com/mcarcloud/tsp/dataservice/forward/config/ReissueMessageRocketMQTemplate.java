package com.mcarcloud.tsp.dataservice.forward.config;

import com.mcarcloud.tsp.dataservice.data.constant.MQDataTopicEnum;
import org.apache.rocketmq.spring.annotation.ExtRocketMQConsumerConfiguration;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

//@ExtRocketMQConsumerConfiguration(topic = "${rocketmq.consumer.reissue-message-topic}", group = "${rocketmq.consumer.reissue-message-group}")
@ExtRocketMQConsumerConfiguration(topic = MQDataTopicEnum.MD12_ReissueData, group = "${rocketmq.consumer.reissue-message-group}")
public class ReissueMessageRocketMQTemplate extends RocketMQTemplate {
}

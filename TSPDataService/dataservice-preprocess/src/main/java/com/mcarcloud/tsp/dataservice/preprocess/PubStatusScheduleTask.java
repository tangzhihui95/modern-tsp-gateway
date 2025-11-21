package com.mcarcloud.tsp.dataservice.preprocess;

import com.alibaba.fastjson.JSON;
import com.mcarcloud.tsp.dataservice.preprocess.util.MQTTUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.TriggerContext;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;

import javax.annotation.Resource;
import java.util.Date;

@Data
@Slf4j
//@Component
//@EnableScheduling
@ConditionalOnProperty(prefix = "spring.mqtt", name = "enable", havingValue = "true", matchIfMissing = false)
public class PubStatusScheduleTask implements SchedulingConfigurer {

    @Value("${my.data-preprocess.pub-status-schedule-cron}")
    private String cron;

    @Resource
    MQTTUtil mqttUtil;

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        // 动态使用cron表达式设置循环间隔
        taskRegistrar.addTriggerTask(new Runnable() {
            @Override
            public void run() {
                String topic = "DataService/Preprocess/Status";
                int qos = 0;
                String payload = JSON.toJSONString(Status.getInstance());
                mqttUtil.sendToMQTT(topic, qos, payload);

//                log.debug("Current time: {}, Status: {}", LocalDateTime.now(), payload);
            }
        }, new Trigger() {
            @Override
            public Date nextExecutionTime(TriggerContext triggerContext) {
                // 使用CronTrigger触发器，可动态修改cron表达式来操作循环规则
                CronTrigger cronTrigger = new CronTrigger(cron);
                Date nextExecutionTime = cronTrigger.nextExecutionTime(triggerContext);
                return nextExecutionTime;
            }
        });
    }
}
package com.mcarcloud.tsp.dataservice.command;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.customcodec.BaseCustomCodec;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.ZhiYuanCustomCodec;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class CommandService {

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Value("${rocketmq.consumer.pull-loop-max-count}")
    private int pullLoopMaxCount;

    @Value("${my.enable-handle-vc-command}")
    private boolean enableHandleVCCommand;

    @Value("${my.enable-handle-ota-command}")
    private boolean enableHandleOTACommand;

    @Resource
    HuDaHandleCommandService huDaHandleCommandService;

    @Resource
    ZhiYuanHandleCommandService zhiYuanHandleCommandService;

    private ZhiYuanCustomCodec zhiYuanCustomCodec = new ZhiYuanCustomCodec();

    // 指定使用beanname为dataCommandExecutor的线程池
    @Async("dataCommandExecutor")
    public void handleCommandFeedbackService() {
        log.info("-------------------------------------handleCommandFeedbackService start-------------------------------------\n" +
                "enableHandleVCCommand={}, enableHandleOTACommand={}", enableHandleVCCommand, enableHandleOTACommand);

        init();

        List<MessageExt> messageExtList;

        while (true) {
            //1.拉取数据
            messageExtList = pullRealtimeMessages(500);  //从RocketMQ拉取数据（若拉取后未处理完程序被关闭则可能丢失数据或因位点未及时提交下次重复拉取相同数据）
            if (messageExtList == null || messageExtList.size() == 0) {
                continue;  //未拉取到数据，继续拉取
            }

            //TODO: delete //
//            log.debug("开始处理数据包：size={}", messageExtList.size());

            //2.处理数据
            for (int i = 0; i < messageExtList.size(); i++) {
                //TODO: delete //
//                log.debug("i={}, 处理数据包：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));

                MessageExt messageExt = messageExtList.get(i);
                String topic = (messageExt.getTopic() != null) ? messageExt.getTopic() : "";
                byte[] payload = (messageExt.getBody() != null) ? messageExt.getBody() : new byte[0];

                Status.getInstance().addReceiveData(topic, payload);

                DataPacket dataPacket = DataPacket.create(payload, false); //TODO:预先分配空间，循环使用
                if (dataPacket == null) {
                    log.error("i={}, 无法解析数据包（丢弃该数据包）: topic = {}, payload = {}", i, topic, DataUtil.toHexString(payload));
                    Status.getInstance().AddParseErrData(topic, payload);
                    continue;
                }

                if (getCustomCodec() instanceof ZhiYuanCustomCodec) {
                    zhiYuanHandleCommandService.handleCommand(messageExt, i, dataPacket);
                } else {
                    huDaHandleCommandService.handleCommand(messageExt, i, dataPacket);
                }
            }
        }

//        log.info("-------------------------------------handleCommandFeedbackService end-------------------------------------");
    }

    private void init() {
        log.info("初始化消息中间件...");
        while (rocketMQTemplate.getConsumer() == null || rocketMQTemplate.getProducer() == null
                || !rocketMQTemplate.getConsumer().isRunning()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        log.info("消息中间件初始化已完成");
    }

    /**
     * @return 从MQ拉取数据
     */
    private List<MessageExt> pullRealtimeMessages(long timeout) {
        List<MessageExt> list = rocketMQTemplate.receive(MessageExt.class, timeout);  //拉取数据，rocketmq限制一次最多32条

        if (list != null && list.size() > 0) {
            int batchSize = rocketMQTemplate.getConsumer().getPullBatchSize();
            for (int i = 1; i < pullLoopMaxCount; i++) {
                if (list.size() < i * batchSize) {
                    break;
                }

                list.addAll(rocketMQTemplate.receive(MessageExt.class, 30));
            }

            log.debug("从消息队列拉取到上传数据：size={}", list.size());
        }

        return list;
    }

    private BaseCustomCodec getCustomCodec() {
        return zhiYuanCustomCodec;
    }
}
package com.mcarcloud.tsp.dataservice.command;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.HexUtil;
import com.alibaba.fastjson.JSON;
import com.mcarcloud.tsp.dataservice.command.controller.ZhiYuanCommandController;
import com.mcarcloud.tsp.dataservice.command.mqtt.service.IMqttPublishGateway;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.*;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import javax.annotation.Resource;
import java.util.LinkedList;
import java.util.List;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
class DataserviceCommandApplicationTests {

    /**
     * 以下步骤已过时
     * 一、云端发车端控制命令URL及参数
     * URL(post)：http://39.98.85.96:31353/command/send
     * 参数：{"vin":"12345678901234567", "time":"2023-03-22T18:55:57.772", "id":"1", "commandId":"01", "command":"020000000000000000"}
     *
     * 发送到车端实际数据包为：
     * 2323 D2FE 3132 3334 3536 3738 3930 3132
     * 3334 3536 3701 0012 1702 0417 1717 0100
     * 0101 0000 0000 0000 0000 09
     *
     * 二、车端发云端已接收到命令
     * 2323e2fe313233343536373839303132333435363701000a1605131213140100010033
     *
     * 云端返回车端ACK
     * 2323 E201 3132 3334 3536 3738 3930 3132
     * 3334 3536 3701 0006 1605 1312 1314 C0
     *
     * 三、车端发云端命令执行结果
     * 2323e2fe313233343536373839303132333435363701000a1605131213140100010132
     *
     * 云端返回车端ACK
     * 2323 E201 3132 3334 3536 3738 3930 3132
     * 3334 3536 3701 0006 1605 1312 1314 C0
     *
     * 四、Redis中缓存的命令数据：
     * VehicleCommand:12345678901234567
     * Key:VehicleCommand
     * Value:{"id":null,"vin":"12345678901234567","createTime":null,"updateTime":null,"deleted":null,"commandId":1,"sequenceNumber":1,"command":"AQAAAAAAAAAA","sendTime":[2023,2,4,23,23,23],"vehicleReceiveTime":[2022,5,19,18,19,20],"vehicleExecuteTime":[2022,5,19,18,19,20],"vehicleExecuteResult":1}
     *
     */


    @Resource
    IMqttPublishGateway iMqttPublishGateway;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    private String TOPIC = "MD12/VIN/UpstreamData";
    private static Long postCommandId;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;


    @BeforeEach
    private void before() {
        //获取mockmvc对象实例
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        while (rocketMQTemplate.getProducer() == null) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Test
    void postZhiYuanQueryTboxSettings() throws InterruptedException {

        byte[] queryItems = new byte[]{0x01,0x02, 0x03,0x04,0x05,0x06,0x07,0x08,0x09,0x0A,0X0B,0X0C,0X0D,0X0E,0X0F,0X10,(byte)0X80,(byte)0X81,(byte)0X82,(byte)0X83,(byte)0X84,(byte)0X85,(byte)0X86};

        postCommandId = new Snowflake().nextId();

        ZhiYuanCommandController.TspVehicleCommandDTO dto = new ZhiYuanCommandController.TspVehicleCommandDTO();
        dto.setId(postCommandId);
        dto.setVin("HJ4DAB8J8NN005006");
        dto.setDataType(0x80);
        dto.setAckType(0xFE);
        List<Byte> dataList = new LinkedList<>();
        byte[] nowBytes = DataUtil.nowBytes();
        for (byte b : nowBytes) {
            dataList.add(b);
        }
        dataList.add((byte) queryItems.length);
        for (byte b : queryItems) {
            dataList.add(b);
        }

        byte[] data = DataUtil.toPrimitive(dataList);
        //data转为HexStr
        String strData = HexUtil.encodeHexStr(data);
        dto.setData(strData);

        try {
            mockMvc.perform(
                            MockMvcRequestBuilders.post("/zhiyuan/command/send")
                                    .accept(MediaType.APPLICATION_JSON)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(JSON.toJSONString(dto))
                    ).andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.content().string("success"));

            Thread.sleep(3000);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void postCommandAndWaitforFeedback() throws InterruptedException {
//        postCommand();
        log.info("已发送车控命令，等待车辆反馈...");

        Thread.sleep(10 * 1000);
    }

//    @Test
//    void postCommand() throws InterruptedException {
//        postCommandId = new Snowflake().nextId();
//
//        CommandController.TspVehicleCommandDTO dto = new CommandController.TspVehicleCommandDTO();
//        dto.setVin("HJ4DAB8J8NN005006");
//        dto.setTime(DataUtil.now());
//        dto.setId(postCommandId);
//        dto.setCommandId("01");
//        dto.setCommand("020000000000000000");
//
//        try {
//            mockMvc.perform(
//                            MockMvcRequestBuilders.post("/command/send")
//                                    .accept(MediaType.APPLICATION_JSON)
//                                    .contentType(MediaType.APPLICATION_JSON)
//                                    .content(JSON.toJSONString(dto))
//                    ).andExpect(MockMvcResultMatchers.status().isOk())
//                    .andExpect(MockMvcResultMatchers.content().string("success"));
//
//            Thread.sleep(3000);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    @Test
    void postOTAAndWaitforFeedback() throws InterruptedException {
        postOTA();

        log.info("已发送升级命令，等待车辆反馈...");

        Thread.sleep(10 * 1000);
    }

    @Test
    void postOTA() throws InterruptedException {
        String vin = "12345678901234567";

        byte[] otaPayLoad = TestData.updatePayloadVin(TestData.otaPayLoad, vin);

        sendToMQ(DataPacket.create(otaPayLoad, false), MQDataTopicEnum.MD12_OTA_DownstreamData_From_Web);
    }

    @Test
    void postQueryFirmwareVersionAndWaitforFeedback() throws InterruptedException {
        postQueryFirmwareVersion();

        log.info("已发送查询固件版本命令，等待车辆反馈...");

        Thread.sleep(10 * 1000);
    }

    @Test
    void postQueryFirmwareVersion() throws InterruptedException {
        String vin = "12345678901234567";

        byte[] queryFirmwareVersionPayload = TestData.updatePayloadVin(TestData.queryFirmwareVersionPayload, vin);

        sendToMQ(DataPacket.create(queryFirmwareVersionPayload, false), MQDataTopicEnum.MD12_OTA_DownstreamData_From_Web);
    }



    @Test
    void testVehicleQueryVin() throws InterruptedException {
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                (byte) 0xFE,  //命令标识(0xFE,查询VIN)
                (byte) 0xFE,  //应答标志
                '0', '0', '8', '6', '2', '5', '4', '7', '0', '5', '1', '4', '9', '1', '7', '9', '0',  //IMEI
                0x01,  //数据加密方式
                0x00, 0x15, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                '8', '6', '2', '5', '4', '7', '0', '5', '1', '4', '9', '1', '7', '9', '0',  //IMEI

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQ(DataPacket.create(payLoadBytes, false), MQDataTopicEnum.MD12_UpstreamData);

        Thread.sleep(6000);
    }

    private boolean sendToMQ(DataPacket dataPacket, String mqTopic) {
        org.apache.rocketmq.common.message.Message message = convertToSendMessage(
                mqTopic, dataPacket.getVin(),
                generateDataPacketKeys(dataPacket), dataPacket.toPayload());
        try {
            SendResult sendResult = rocketMQTemplate.getProducer().send(message);
            Status.getInstance().addAndGetSendSuccessDataNumber(1);

            //TODO
//            if (sendResult.getSendStatus() != SendStatus.SEND_OK) {
            return true;
//            }
        } catch (Exception e) {
            e.printStackTrace();

            Status.getInstance().addAndGetSendExceptionDataNumber(1);
        }
        return false;
    }

    /**
     * 转换为MQ发送的消息格式
     * @param mqTopic
     * @param vin
     * @param keys
     * @param payload
     * @return
     */
    private org.apache.rocketmq.common.message.Message convertToSendMessage(String mqTopic, String vin, String keys, byte[] payload) {
        org.apache.rocketmq.common.message.Message message = new org.apache.rocketmq.common.message.Message(
                mqTopic, vin, keys, payload);
        long sendToMQNumber = Status.getInstance().incrementAndGetSendDataNumber();
        message.putUserProperty(MQMessageUserPropertyEnum.NUMBER, String.valueOf(sendToMQNumber));
        return message;
    }

    @NotNull
    private String generateDataPacketKeys(DataPacket dataPacket) {
        if (dataPacket == null || dataPacket.getVin() == null || dataPacket.getCollectTime() == null) {
            return "";
        }

        String keys = dataPacket.getVin();
        try {
            keys = dataPacket.getVin() + "_" + LocalDateTimeUtil.format(dataPacket.getCollectTime(), DatePattern.PURE_DATETIME_PATTERN);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return keys;
    }

    @Test
    void pubVehicleReceiveCommand() throws InterruptedException {
//        postCommand();

        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                (byte) 0xE2,  //命令标识:0xE2，远程车辆控制命令执行状态
                (byte) 0xFE,  //应答标志:ACK
                '1', '2', '3', '4', '5', '6', '7', '8', '9', '0', '1', '2', '3', '4', '5', '6', '7',  //VIN
                0x01,  //数据加密方式
                0x00, 0x10, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                (byte) ((postCommandId >> 56) & 0xFF), (byte) ((postCommandId >> 48) & 0xFF), (byte) ((postCommandId >> 40) & 0xFF), (byte) ((postCommandId >> 32) & 0xFF),
                (byte) ((postCommandId >> 24) & 0xFF), (byte) ((postCommandId >> 16) & 0xFF), (byte) ((postCommandId >> 8) & 0xFF), (byte) ((postCommandId >> 0) & 0xFF),  //命令唯一标识
                0x01,  //命令ID
                0x00,   //收到命令

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

        Thread.sleep(3000);
    }

    @Test
    void pubVehicleExecuteCommandResult() throws InterruptedException {
        pubVehicleReceiveCommand();

        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                (byte) 0xE2,  //命令标识:0xE2，远程车辆控制命令执行状态
                (byte) 0xFE,  //应答标志
                '1', '2', '3', '4', '5', '6', '7', '8', '9', '0', '1', '2', '3', '4', '5', '6', '7',  //VIN
                0x01,  //数据加密方式
                0x00, 0x10, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                (byte) ((postCommandId >> 56) & 0xFF), (byte) ((postCommandId >> 48) & 0xFF), (byte) ((postCommandId >> 40) & 0xFF), (byte) ((postCommandId >> 32) & 0xFF),
                (byte) ((postCommandId >> 24) & 0xFF), (byte) ((postCommandId >> 16) & 0xFF), (byte) ((postCommandId >> 8) & 0xFF), (byte) ((postCommandId >> 0) & 0xFF),  //命令唯一标识
                0x01,  //命令ID
                0x01,   //执行结果

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

        Thread.sleep(3000);
    }

    @Test
    void pubVehicleOTAResultFeedback() throws InterruptedException {
        //模拟WEB端发送升级指令到MQ
        byte[] data = new byte[70];
        String vin = "12345678901234567";
        DataPacket dataPacket = new DataPacket(0xD3, AckTypeEnum.COMMAND, vin,
                EncryptionMethodEnum.UNENCRYPTED, data);
        org.apache.rocketmq.common.message.Message message = new org.apache.rocketmq.common.message.Message(
                MQDataTopicEnum.MD12_OTA_DownstreamData_From_Web, vin, vin, dataPacket.toPayload());
        try {
            SendResult sendResult = rocketMQTemplate.getProducer().send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Thread.sleep(3000);

        //模拟车辆发送升级结果
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                (byte) 0xE3,  //命令标识:0xE3，远程车辆升级信息上传
                (byte) 0xFE,  //应答标志
                '1', '2', '3', '4', '5', '6', '7', '8', '9', '0', '1', '2', '3', '4', '5', '6', '7',  //VIN
                0x01,  //数据加密方式
                0x00, 0x08, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                0x03,  //命令ID: 0x03：升级状态信息
                0x01,  //升级状态

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

        Thread.sleep(6000);
    }
}

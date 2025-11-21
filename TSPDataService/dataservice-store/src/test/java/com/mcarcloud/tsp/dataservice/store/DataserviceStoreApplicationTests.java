package com.mcarcloud.tsp.dataservice.store;

import cn.hutool.core.util.HexUtil;
import com.mcarcloud.tsp.dataservice.data.constant.MQDataTopicEnum;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.messaging.support.MessageBuilder;

import javax.annotation.Resource;

@SpringBootTest
class DataserviceStoreApplicationTests {

    private String TOPIC = "MD12/VIN/UpstreamData";

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Test
    void contextLoads() {
    }

    private void initMQ() {
        //等待RocketMQ初始化完成
        while (rocketMQTemplate.getConsumer() == null || rocketMQTemplate.getProducer() == null
                || !rocketMQTemplate.getConsumer().isRunning()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Test
    void sendToMQ_All() {
        initMQ();
        sendToMQ_EMMC();
        sendToMQ_QueryVin();

        sendToMQ_Login();
        sendToMQ_MultiData();
        sendToMQ_Integrate();
        sendToMQ_DriveMotor();
        sendToMQ_Gps();
        sendToMQ_Extreme();
        sendToMQ_Alert();
        sendToMQ_Ess();
        sendToMQ_EssTemperature();
        sendToMQ_Logout();

        try {
            Thread.sleep(5 * 1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    void sendToMQ_EMMC() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                (byte) 0xFD,  //命令标识(0xFE,查询VIN)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x0E, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                0x00, 0x01, 0x02, 0x03,
                0x00, 0x00, 0x05, 0x06,

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());
    }

    @Test
    void sendToMQ_QueryVin() {
        TOPIC = "MD12/IMEI/UpstreamData";

        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                (byte) 0xFE,  //命令标识(0xFE,查询VIN)
                (byte) 0xFE,  //应答标志
                '0', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '0', '1', '2', '3', '4', '5',  //IMEI
                0x01,  //数据加密方式
                0x00, 0x15, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                '1', '2', '3', '4', '5', '6', '7', '8', '9', '0', '1', '2', '3', '4', '5',  //IMEI

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

//        VehicleBasicDataDO byIMEI = vehicleBasicDataMapper.getByIMEI("11");
    }

    @Test
    void sendToMQ_Login() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x01,  //命令标识(0x01,车辆登入)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x1E, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                (byte) 255, (byte) 255,  //登入流水号
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't',  //ICCID
                0x00,  //可充电储能子系统
                0x00,  //可充电储能系统编码长度

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());
    }

    @Test
    void sendToMQ_ZhiYuanVehicleRealtimeExt() throws InterruptedException {
        initMQ();

        int qos = 1;
        byte[] payLoadBytes = {(byte) 0x23, (byte) 0x23, (byte) 0x02, (byte) 0xfe, (byte) 0x48, (byte) 0x4a, (byte) 0x34, (byte) 0x44, (byte) 0x41, (byte) 0x42, (byte) 0x38, (byte) 0x4a, (byte) 0x38, (byte) 0x4e, (byte) 0x4e, (byte) 0x30, (byte) 0x30, (byte) 0x35, (byte) 0x30, (byte) 0x30, (byte) 0x36, (byte) 0x01, (byte) 0x01, (byte) 0x40, (byte) 0x18, (byte) 0x0c, (byte) 0x02, (byte) 0x0d, (byte) 0x37, (byte) 0x23, (byte) 0x01, (byte) 0x01, (byte) 0x03, (byte) 0x01, (byte) 0x02, (byte) 0xd2, (byte) 0x00, (byte) 0x01, (byte) 0x00, (byte) 0xfe, (byte) 0x0d, (byte) 0x95, (byte) 0x26, (byte) 0xcd, (byte) 0x1c, (byte) 0x01, (byte) 0x2e, (byte) 0x19, (byte) 0x64, (byte) 0x09, (byte) 0x00, (byte) 0x02, (byte) 0x01, (byte) 0x01, (byte) 0x02, (byte) 0x50, (byte) 0x63, (byte) 0x0e, (byte) 0x4e, (byte) 0x02, (byte) 0x47, (byte) 0x0d, (byte) 0x84, (byte) 0x26, (byte) 0xcd, (byte) 0x05, (byte) 0x00, (byte) 0x07, (byte) 0x27, (byte) 0x36, (byte) 0xa8, (byte) 0x01, (byte) 0xcf, (byte) 0x03, (byte) 0xd6, (byte) 0x06, (byte) 0x01, (byte) 0x60, (byte) 0x0e, (byte) 0x26, (byte) 0x01, (byte) 0x37, (byte) 0x0e, (byte) 0x1f, (byte) 0x01, (byte) 0x11, (byte) 0x3b, (byte) 0x01, (byte) 0x18, (byte) 0x3a, (byte) 0x07, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x08, (byte) 0x01, (byte) 0x01, (byte) 0x0d, (byte) 0x95, (byte) 0x26, (byte) 0xcd, (byte) 0x00, (byte) 0x60, (byte) 0x00, (byte) 0x01, (byte) 0x60, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x23, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x22, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x1f, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x22, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x23, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x24, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x25, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x0e, (byte) 0x26, (byte) 0x09, (byte) 0x01, (byte) 0x01, (byte) 0x00, (byte) 0x18, (byte) 0x3b, (byte) 0x3b, (byte) 0x3a, (byte) 0x3b, (byte) 0x3a, (byte) 0x3b, (byte) 0x3b, (byte) 0x3a, (byte) 0x3b, (byte) 0x3b, (byte) 0x3a, (byte) 0x3a, (byte) 0x3a, (byte) 0x3b, (byte) 0x3a, (byte) 0x3a, (byte) 0x3b, (byte) 0x3a, (byte) 0x3a, (byte) 0x3a, (byte) 0x3a, (byte) 0x3a, (byte) 0x3a, (byte) 0x3a, (byte) 0x80, (byte) 0x00, (byte) 0x08, (byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x29, (byte) 0x00, (byte) 0x0c, (byte) 0x00, (byte) 0x02, (byte) 0xff};

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

        Thread.sleep(5000);
    }

    @Test
    void sendToMQ_ZhiYuanVehicleStatus() throws InterruptedException {
        initMQ();

        int qos = 1;
        byte[] payLoadBytes = {(byte)0x23, (byte)0x23, (byte)0x11, (byte)0xfe, (byte)0x48, (byte)0x4a, (byte)0x34, (byte)0x44, (byte)0x41, (byte)0x42, (byte)0x38, (byte)0x4a, (byte)0x38, (byte)0x4e, (byte)0x4e, (byte)0x30, (byte)0x30, (byte)0x35, (byte)0x30, (byte)0x30, (byte)0x36, (byte)0x01, (byte)0x00, (byte)0x44, (byte)0x18, (byte)0x0c, (byte)0x02, (byte)0x13, (byte)0x03, (byte)0x30, (byte)0x00, (byte)0x72, (byte)0x1a, (byte)0x01, (byte)0x01, (byte)0x02, (byte)0x00, (byte)0x03, (byte)0x00, (byte)0x1d, (byte)0x04, (byte)0x00, (byte)0xa3, (byte)0x05, (byte)0x00, (byte)0x00, (byte)0x06, (byte)0x00, (byte)0x01, (byte)0x00, (byte)0xe0, (byte)0x07, (byte)0x01, (byte)0x08, (byte)0x00, (byte)0x09, (byte)0x00, (byte)0x0a, (byte)0x00, (byte)0x0b, (byte)0x00, (byte)0x0c, (byte)0x00, (byte)0x0d, (byte)0x00, (byte)0x0e, (byte)0x00, (byte)0x0f, (byte)0x00, (byte)0x10, (byte)0x00, (byte)0x11, (byte)0x00, (byte)0x12, (byte)0x00, (byte)0x13, (byte)0x00, (byte)0x14, (byte)0x00, (byte)0x15, (byte)0x00, (byte)0x16, (byte)0x00, (byte)0x17, (byte)0x24, (byte)0x18, (byte)0x00, (byte)0x19, (byte)0x00, (byte)0x1a, (byte)0x04, (byte)0xd5, (byte)0x7d};
//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

        Thread.sleep(5000);
    }

    @Test
    void sendToMQ_ZhiYuanVehicleTboxSettings() throws InterruptedException {
        initMQ();

        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                (byte) 0x80,  //命令标识(0x80,查询命令)
                (byte) 0x01,  //应答标志
                'H', 'J', '4', 'D', 'A', 'B', '8', 'J', '8', 'N', 'N', '0', '0', '5', '0', '0', '6',  //VIN
                0x01,  //数据加密方式
                0x00, 0x48, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                23,  //参数总数
                0x01, (byte) 0xEA, 0x60,
                0x02, 0x00, 10,
                0x03, 0x00, 10,
                0x04, 0x01,
                0x05, 'a',
                0x06, 0x3F, 0x3C,
                0x07, 'v', '1', '.', '2', '3',
                0x08, 'v', '2', '.', '5', '5',
                0x09, 60,
                0x0A, 0x00, 5,
                0x0B, 0x00, 5,
                0x0C, 3,
                0x0D, 2,
                0x0E, '1', '9',
                0x0F, 0x00, 19,
                0x10, 0x02,

                (byte) 0x80, 2,
                (byte) 0x81, '2', '3',
                (byte) 0x82, 0x00, 23,
                (byte) 0x83, 2,
                (byte) 0x84, '5', '6',
                (byte) 0x85, 1,
                (byte) 0x86, 0x02,

                //校验码
                0x00};

        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

//        byte[] payLoadBytes = {(byte)0x23,(byte) 0x23,(byte) 0x80,(byte) 0x01,(byte) 0x48,(byte) 0x4a,(byte) 0x34,(byte) 0x44,(byte) 0x41,(byte) 0x42,(byte) 0x38,(byte) 0x4a,(byte) 0x38,(byte) 0x4e,(byte) 0x4e,(byte) 0x30,(byte) 0x30,(byte) 0x35,(byte) 0x30,(byte) 0x30,(byte) 0x36,(byte) 0x01,(byte) 0x00,(byte) 0x60,(byte) 0x18,(byte) 0x0c,(byte) 0x09,(byte) 0x11,(byte) 0x01,(byte) 0x19,(byte) 0x17,(byte) 0x01,(byte) 0x03,(byte) 0xe8,(byte) 0x02,(byte) 0x00,(byte) 0x0a,(byte) 0x03,(byte) 0x03,(byte) 0xe8,(byte) 0x04,(byte) 0x0b,(byte) 0x05,(byte) 0x33,(byte) 0x39,(byte) 0x2e,(byte) 0x39,(byte) 0x38,(byte) 0x2e,(byte) 0x38,(byte) 0x35,(byte) 0x2e,(byte) 0x39,(byte) 0x36,(byte) 0x06,(byte) 0x3f,(byte) 0x3c,(byte) 0x07,(byte) 0x56,(byte) 0x30,(byte) 0x2e,(byte) 0x31,(byte) 0x30,(byte) 0x08,(byte) 0x56,(byte) 0x36,(byte) 0x2e,(byte) 0x37,(byte) 0x32,(byte) 0x09,(byte) 0x78,(byte) 0x0a,(byte) 0x00,(byte) 0x3c,(byte) 0x0b,(byte) 0x00,(byte) 0x3c,(byte) 0x0c,(byte) 0x03,(byte) 0x0d,(byte) 0x0f,(byte) 0x0e,(byte) 0x74,(byte) 0x62,(byte) 0x6f,(byte) 0x78,(byte) 0x2e,(byte) 0x62,(byte) 0x61,(byte) 0x77,(byte) 0x2e,(byte) 0x63,(byte) 0x6f,(byte) 0x6d,(byte) 0x2e,(byte) 0x63,(byte) 0x6e,(byte) 0x0f,(byte) 0x1a,(byte) 0x90,(byte) 0x10,(byte) 0x01,(byte) 0x80,(byte) 0x48,(byte) 0x4a,(byte) 0x34,(byte) 0x44,(byte) 0x41,(byte) 0x42,(byte) 0x38,(byte) 0x4a,(byte) 0x38,(byte) 0x4e,(byte) 0x4e,(byte) 0x30,(byte) 0x30,(byte) 0x35,(byte) 0x30,(byte) 0x30,(byte) 0x36,(byte) 0x9c};

        //        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

        Thread.sleep(5000);
    }

    @Test
    void sendToMQ_ZhiYuanVehicleCommandAck() throws InterruptedException {
        initMQ();

        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                (byte) 0x92,  //命令标识(0x80,查询命令)
                (byte) 0x01,  //应答标志
                'H', 'J', '4', 'D', 'A', 'B', '8', 'J', '8', 'N', 'N', '0', '0', '5', '0', '0', '6',  //VIN
                0x01,  //数据加密方式
                0x00, 0x09, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                0x01,  //参数总数
                0x00, 0x01,

                //校验码
                0x00};

        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        //        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

        Thread.sleep(5000);
    }

    @Test
    void sendToMQ_ZhiYuanVehicleCommandResult() throws InterruptedException {
        initMQ();

        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                (byte) 0x12,  //命令标识(0x80,查询命令)
                (byte) 0xFE,  //应答标志
                'H', 'J', '4', 'D', 'A', 'B', '8', 'J', '8', 'N', 'N', '0', '0', '5', '0', '0', '6',  //VIN
                0x01,  //数据加密方式
                0x00, 0x0A, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                0x01,  //参数总数
                0x00, 0x01,
                0x00,

                //校验码
                0x00};

        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        //        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

        Thread.sleep(5000);
    }

    @Test
    void sendToMQ_MultiData() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, (byte) 0x90, //数据单元长度

                //数据单元
                22, 05, 20, 21, 22, 23,  //数据采集时间

                0x01,  //信息类型标志:整车数据
                0x01, //车辆状态
                0x03,
                0x01,
                (byte) 0xff, (byte) 0xff,
                0x00, 0x01, (byte) 0x99, (byte) 0xff,
                0x03, 0x05,
                0x01, 0x02,
                0x20,
                0x01,
                0x02,
                (byte) 0xff, (byte) 0xff,
                0x55,
                0x00,

                0x02,  //信息类型标志:驱动电机数据
                0x02,  //驱动电机个数
                0x01,  //驱动电机序号
                0x01,  //驱动电机状态
                (byte) 0xff,  //驱动电机控制器温度
                0x00, 0x01,  //驱动电机转速
                0x03, 0x05,  //驱动电机转矩
                0x01,  //驱动电机温度
                0x20, 0x01,  //电机控制器输入电压
                0x02, (byte) 0xff,  //电机控制器直流母线电流
                0x02,  //驱动电机序号
                0x03,  //驱动电机状态
                0x11,  //驱动电机控制器温度
                0x30, 0x01,  //驱动电机转速
                0x33, 0x05,  //驱动电机转矩
                0x02,  //驱动电机温度
                0x23, 0x01,  //电机控制器输入电压
                0x32, (byte) 0xff,  //电机控制器直流母线电流

                0x05,  //信息类型标志:定位数据
                (byte) 255,  //定位状态
                0x06, (byte) 0xBB, 0x7E, 0x59,  //经度
                0x01, (byte) 0xAE, 0x12, (byte) 0xFA,  //纬度

                0x06,  //信息类型标志:极值数据
                (byte) 250, //最高电压电池子系统号
                (byte) 250,
                0x3A, (byte) 0x98,
                0x00, //最低电压电池子系统号
                0x00,
                0x00, 0x00,
                (byte) 0xff, //最高温度子系统号
                (byte) 0xff,
                (byte) 0xff,
                0x16, //最低温度子系统号
                0x76,
                0x3A,

                0x07,  //信息类型标志:报警数据
                0x01, //最高报警等级
                0x00, 0x36, (byte) 0xcc, (byte) 0xff,
                0x01,  //可充电储能装置故障总数 N1
                (byte) 0xff, (byte) 0xcc, 0x36, 0x00,  //可充电储能装置故障代码列表
                0x00,  //驱动电机故障总数 N2
                0x03,  //发动机故障总数 N3
                (byte) 0x02, (byte) 0xcc, 0x36, 0x00,  //发动机故障列表
                (byte) 0xee, (byte) 0xcc, 0x36, 0x00,  //发动机故障列表
                (byte) 0x33, (byte) 0xcc, 0x36, 0x00,  //发动机故障列表
                0x00,  //其他故障总数N4

                0x08,  //信息类型标志:可充电储能装置电压数据
                0x02,  //可充电储能子系统个数
                0x01,  //可充电储能子系统号
                0x00, 0x01,  //可充电储能子系统装置电压
                0x01, (byte) 0xff,  //可充电储能子系统装置电流
                0x00, 0x03,  //单体电池总数
                0x00, 0x01,  //本帧起始电池序号
                0x02,  //本帧单体电池总数
                0x20, 0x01, 0x02, (byte) 0xff, //单体电池电压值
                0x02,  //可充电储能子系统号
                0x01, 0x01,  //可充电储能子系统装置电压
                0x31, (byte) 0xff,  //可充电储能子系统装置电流
                0x00, 0x03,  //单体电池总数
                0x00, 0x03,  //本帧起始电池序号
                0x01,  //本帧单体电池总数
                0x01, 0x02, //单体电池电压值

                0x09,  //信息类型标志:可充电储能装置温度数据
                0x02,  //可充电储能子系统个数
                0x01,  //可充电储能子系统号
                0x00, 0x03,  //可充电储能温度探针个数
                0x01, (byte) 0xff, 0x03,  //可充电储能子系统各温度探针监测到的温度值
                0x02,  //可充电储能子系统号
                0x00, 0x01,  //可充电储能温度探针个数
                (byte) 0xff,  //可充电储能子系统各温度探针监测到的温度值

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

    }

    @Test
    void sendToMQ_Integrate() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x1B, //数据单元长度

                //数据单元
                22, 05, 20, 21, 22, 23,  //数据采集时间
                0x01,  //信息类型标志:整车数据

                0x01, //车辆状态
                0x03,
                0x01,
                (byte) 0xff, (byte) 0xff,
                0x00, 0x01, (byte) 0x99, (byte) 0xff,
                0x03, 0x05,
                0x01, 0x02,
                0x20,
                0x01,
                0x02,
                (byte) 0xff, (byte) 0xff,
                0x55,
                0x00,

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

    }

    @Test
    void sendToMQ_DriveMotor() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x20, //数据单元长度

                //数据单元
                22, 05, 20, 21, 22, 23,  //数据采集时间
                0x02,  //信息类型标志:驱动电机数据

                0x02,  //驱动电机个数
                0x01,  //驱动电机序号
                0x01,  //驱动电机状态
                (byte) 0xff,  //驱动电机控制器温度
                0x00, 0x01,  //驱动电机转速
                0x03, 0x05,  //驱动电机转矩
                0x01,  //驱动电机温度
                0x20, 0x01,  //电机控制器输入电压
                0x02, (byte) 0xff,  //电机控制器直流母线电流
                0x02,  //驱动电机序号
                0x03,  //驱动电机状态
                0x11,  //驱动电机控制器温度
                0x30, 0x01,  //驱动电机转速
                0x33, 0x05,  //驱动电机转矩
                0x02,  //驱动电机温度
                0x23, 0x01,  //电机控制器输入电压
                0x32, (byte) 0xff,  //电机控制器直流母线电流

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

    }

    @Test
    void sendToMQ_Gps() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x10, //数据单元长度

                //数据单元
                22, 05, 20, 21, 22, 23,  //数据采集时间
                0x05,  //信息类型标志:定位数据

                (byte) 255,  //定位状态
                0x06, (byte) 0xBB, 0x7E, 0x59,  //经度
                0x01, (byte) 0xAE, 0x12, (byte) 0xFA,  //纬度

                //TODO 校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());
    }

    @Test
    void sendToMQ_Extreme() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x15, //数据单元长度

                //数据单元
                22, 05, 20, 21, 22, 23,  //数据采集时间
                0x06,  //信息类型标志:极值数据

                (byte) 250, //最高电压电池子系统号
                (byte) 250,
                0x3A, (byte) 0x98,
                0x00, //最低电压电池子系统号
                0x00,
                0x00, 0x00,
                (byte) 0xff, //最高温度子系统号
                (byte) 0xff,
                (byte) 0xff,
                0x16, //最低温度子系统号
                0x76,
                0x3A,

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

    }

    @Test
    void sendToMQ_Alert() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x20, //数据单元长度

                //数据单元
                22, 05, 20, 21, 22, 23,  //数据采集时间
                0x07,  //信息类型标志:报警数据

                0x01, //最高报警等级
                0x00, 0x36, (byte) 0xcc, (byte) 0xff,
                0x01,  //可充电储能装置故障总数 N1
                (byte) 0xff, (byte) 0xcc, 0x36, 0x00,  //可充电储能装置故障代码列表
                0x00,  //驱动电机故障总数 N2
                0x03,  //发动机故障总数 N3
                (byte) 0x02, (byte) 0xcc, 0x36, 0x00,  //发动机故障列表
                (byte) 0xee, (byte) 0xcc, 0x36, 0x00,  //发动机故障列表
                (byte) 0x33, (byte) 0xcc, 0x36, 0x00,  //发动机故障列表
                0x00,  //其他故障总数N4

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

    }

    @Test
    void sendToMQ_Ess() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x22, //数据单元长度

                //数据单元
                22, 05, 20, 21, 22, 23,  //数据采集时间
                0x08,  //信息类型标志:可充电储能装置电压数据

                0x02,  //可充电储能子系统个数
                0x01,  //可充电储能子系统号
                0x00, 0x01,  //可充电储能子系统装置电压
                0x01, (byte) 0xff,  //可充电储能子系统装置电流
                0x00, 0x03,  //单体电池总数
                0x00, 0x01,  //本帧起始电池序号
                0x02,  //本帧单体电池总数
                0x20, 0x01, 0x02, (byte) 0xff, //单体电池电压值
                0x02,  //可充电储能子系统号
                0x01, 0x01,  //可充电储能子系统装置电压
                0x31, (byte) 0xff,  //可充电储能子系统装置电流
                0x00, 0x03,  //单体电池总数
                0x00, 0x03,  //本帧起始电池序号
                0x01,  //本帧单体电池总数
                0x01, 0x02, //单体电池电压值

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

    }

    @Test
    void sendToMQ_EssTemperature() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x12, //数据单元长度

                //数据单元
                22, 05, 20, 21, 22, 23,  //数据采集时间
                0x09,  //信息类型标志:可充电储能装置温度数据

                0x02,  //可充电储能子系统个数
                0x01,  //可充电储能子系统号
                0x00, 0x03,  //可充电储能温度探针个数
                0x01, (byte) 0xff, 0x03,  //可充电储能子系统各温度探针监测到的温度值
                0x02,  //可充电储能子系统号
                0x00, 0x01,  //可充电储能温度探针个数
                (byte) 0xff,  //可充电储能子系统各温度探针监测到的温度值

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());

    }

    @Test
    void sendToMQ_Logout() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x04,  //命令标识(0x04,车辆登出)
                (byte) 0xFE,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x08, //数据单元长度

                //数据单元
                22, 05, 20, 22, 23, 59,  //数据采集时间
                (byte) 255, (byte) 255,  //登出流水号

                //校验码
                0x00};
        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

//        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());
    }

}

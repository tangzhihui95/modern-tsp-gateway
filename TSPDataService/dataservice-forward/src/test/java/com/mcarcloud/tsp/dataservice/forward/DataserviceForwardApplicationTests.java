package com.mcarcloud.tsp.dataservice.forward;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.HexUtil;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.AckTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.MQDataTopicEnum;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.forward.client.TestNettyClient;
import com.mcarcloud.tsp.dataservice.forward.mqtt.service.IMqttPublishGateway;
import com.mcarcloud.tsp.dataservice.forward.netty.client.NettyClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.messaging.support.MessageBuilder;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@SpringBootTest
class DataserviceForwardApplicationTests {

    private String TOPIC = "MD12/VIN/UpstreamData";

    @Resource
    IMqttPublishGateway iMqttPublishGateway;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Resource
    private NettyClient nettyClient;

    @Resource
    private DataForwardService dataForwardService;

    private final String TCP_SERVER_IP = "localhost";
    private final int TCP_SERVER_PORT = 36363;

    byte[][] vehicleSendGBPayloads = {
            TestData.loginPayLoad,
            TestData.realtimeDataPayLoad,
            TestData.realtimeDataPayLoad,
            TestData.realtimeDataPayLoad,
            TestData.logoutPayLoad,
    };

    @Test
    void tcpSendPayloadsToServerTest() throws InterruptedException {
        log.info("请手动启动测试...");
        Thread.sleep(20 * 1000);

        int CLIENT_NUM = 1;
        String newVin;
        TestNettyClient testNettyClient;
        List<TestNettyClient> testNettyClientList;

        //发送正常数据
        testNettyClientList = new ArrayList<>();
        for (int i = 0; i < CLIENT_NUM; i++) {
            testNettyClient = connectToTCPServer();

            testNettyClientList.add(testNettyClient);
        }

        for (int i = 0; i < testNettyClientList.size(); i++) {
            testNettyClient = testNettyClientList.get(i);
            newVin = "1234567890123456" + i % 10;

            sendGBPayloadsToTCPServer(newVin, testNettyClient);

        }

        Thread.sleep(2 * 1000);

        for (int i = 0; i < testNettyClientList.size(); i++) {
            disconnectToTCPServer(testNettyClientList.get(i));
        }
    }

    @Test
    void tcpSendPayloadsToServerTest3() throws InterruptedException {  //3.补发测试
//        log.info("请手动启动测试...");
//        Thread.sleep(20 * 1000);

        String newVin = "12345678901234560";
        TestNettyClient testNettyClient = connectToTCPServer();

        sendPayloadToTcpServerAndWaitforACK(newVin, testNettyClient, TestData.loginPayLoad);

        //实时数据
        sendPayloadToTcpServerAndWaitforACK(newVin, testNettyClient, TestData.realtimeDataPayLoad);
        sendPayloadToTcpServerAndWaitforACK(newVin, testNettyClient, TestData.realtimeDataPayLoad);
        sendPayloadToTcpServerAndWaitforACK(newVin, testNettyClient, TestData.realtimeDataPayLoad);

        //补发数据
        byte[] hisDataPayLoad = TestData.updatePayloadVin(TestData.realtimeDataPayLoad, newVin);
        hisDataPayLoad[2] = 0x03;
        sendPayloadToTcpServerAndWaitforACK(newVin, testNettyClient, hisDataPayLoad);
        sendPayloadToTcpServerAndWaitforACK(newVin, testNettyClient, hisDataPayLoad);

        //实时数据
        sendPayloadToTcpServerAndWaitforACK(newVin, testNettyClient, TestData.realtimeDataPayLoad);

        sendPayloadToTcpServerAndWaitforACK(newVin, testNettyClient, TestData.logoutPayLoad);

        disconnectToTCPServer(testNettyClient);
    }

    @NotNull
    private TestNettyClient connectToTCPServer() {
        String serverIP = TCP_SERVER_IP;
        int serverPort = TCP_SERVER_PORT;

        TestNettyClient testNettyClient = new TestNettyClient();
        testNettyClient.connect(serverIP, serverPort);
        while (!testNettyClient.isActive()) ;
        return testNettyClient;
    }

    private void sendGBPayloadsToTCPServer(String vin, TestNettyClient testNettyClient) throws InterruptedException {
        log.info("发送车辆国标数据...");
        byte[] payload;
        for (int j = 0; j < vehicleSendGBPayloads.length; j++) {
            sendPayloadToTcpServerAndWaitforACK(vin, testNettyClient, vehicleSendGBPayloads[j]);
        }
        log.info("成功发送车辆国标数据");
    }

    private void sendPayloadToTcpServerAndWaitforACK(String vin, TestNettyClient testNettyClient, byte[] payload) throws InterruptedException {
        payload = TestData.updatePayloadVin(payload, vin);
        testNettyClient.sendMsg(payload);
        assertReceiveSuccessACKByTCP(testNettyClient, payload);
    }

    private void assertReceiveSuccessACKByTCP(TestNettyClient testNettyClient, byte[] sendPayload) throws InterruptedException {
        int blockingTimeoutSeconds = 5;

        byte[] receivePayload = testNettyClient.waitForReceiveMessage(blockingTimeoutSeconds * 1000);
        Assert.notNull(receivePayload, "超时(" + blockingTimeoutSeconds + "秒)未收到ACK");

        DataPacket dataPacket = DataPacket.create(receivePayload, false);
        log.info("收到{}数据包, vin={}", dataPacket.getDataTypeStr(), dataPacket.getVin());

        assertIsSuccessAck(sendPayload, receivePayload);

    }

    private void assertIsSuccessAck(byte[] sendPayload, byte[] receivePayload) {
        DataPacket receiveDataPacket = DataPacket.create(receivePayload, false);
        DataPacket sendDataPacket = DataPacket.create(sendPayload, false);

        Assert.isTrue(Integer.compare(receiveDataPacket.getDataType(), sendDataPacket.getDataType()) == 0
                && StringUtils.equals(receiveDataPacket.getVin(), sendDataPacket.getVin())
                && receiveDataPacket.getAckType() == AckTypeEnum.SUCCESS);
    }

    private void disconnectToTCPServer(TestNettyClient testNettyClient) {
        testNettyClient.disconnect();
    }

    private void initMQ() {
        //等待RocketMQ初始化完成
        while (rocketMQTemplate.getProducer() == null) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 应该丢弃前3条数据（如果消息中间件原有数据则丢弃更多），转发后5条车辆实时数据
     */
    @Test
    public void sendToMQ1() {
        initMQ();
        try {
            while (!dataForwardService.isLogin() || !dataForwardService.isReceiveLoginSuccessMessage()) {
                Thread.sleep(500);
            }
            String lastLoginKey = dataForwardService.getLastLoginKey();
            dataForwardService.setLastLoginKey(null);

            sendGpsToMQ(1);
            Thread.sleep(1);

            sendGpsToMQ(2);
            Thread.sleep(1);

            sendGpsToMQ(3);
            Thread.sleep(1);

            Thread.sleep(10000);
            dataForwardService.setLastLoginKey(lastLoginKey);

            sendGpsToMQ(4);
            sendGpsToMQ(5);
            sendGpsToMQ(6);

            sendGpsToMQ(7);
            Thread.sleep(1);

            sendGpsToMQ(8);
            Thread.sleep(1);

            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 应该转发6条车辆实时数据
     */
    @Test
    public void sendToMQ2() {
        initMQ();
        try {
            while (!dataForwardService.isLogin()) {
                Thread.sleep(500);
            }
            sendGpsToMQ(1);
            Thread.sleep(1);

            sendGpsToMQ(2);
            Thread.sleep(1);

            sendGpsToMQ(3);
            Thread.sleep(1);

            sendGpsToMQ(4);
            sendGpsToMQ(5);
            sendGpsToMQ(6);
            Thread.sleep(10000);

            dataForwardService.platformLogout();
            nettyClient.disconnectPlatformAndNotAutoConnectOnce();

            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 应该转发3条车辆实时数据，5条车辆补发数据，6条车辆实时数据
     */
    @Test
    public void sendToMQ3() {
        initMQ();
        try {
            //Login
//            rocketMQTemplate.send(MQDataTopicEnum.MD12_UpstreamData + ":" + "PlatformLogin",
//                    MessageBuilder.withPayload(DataUtil.getLastLoginKey()).setHeader("SequenceNumber", 1).build());

            while (!dataForwardService.isLogin()) {
                Thread.sleep(500);
            }
            sendGpsToMQ(1);
            sendGpsToMQ(2);
            sendGpsToMQ(3);

            Thread.sleep(2000);
            //断网
            nettyClient.disconnectPlatformAndNotAutoConnectOnce();

            sendGpsToMQ(4);
            sendGpsToMQ(5);
            sendGpsToMQ(6);
            sendGpsToMQ(7);
            sendGpsToMQ(8);

            //Login
            nettyClient.reconnectOrLoginPlatform(true);
            while (!dataForwardService.isLogin()) {
                Thread.sleep(500);
            }
            sendGpsToMQ(9);
            sendGpsToMQ(10);
            sendGpsToMQ(11);
            sendGpsToMQ(12);
            sendGpsToMQ(13);
            sendGpsToMQ(14);


            //Logout
//            rocketMQTemplate.send(MQDataTopicEnum.MD12_UpstreamData + ":" + "PlatformLogout",
//                    MessageBuilder.withPayload(DataUtil.getLastLoginKey()).setHeader("SequenceNumber", 1).build());


            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 应该转发7条车辆补发数据
     */
    @Test
    public void sendToMQ4() {
        initMQ();
        try {
            while (!dataForwardService.isLogin()) {
                Thread.sleep(500);
            }
            nettyClient.disconnectPlatformAndNotAutoConnectOnce();
            while (dataForwardService.isLogin()) {
                Thread.sleep(500);
            }

            sendGpsToMQ(1);
            Thread.sleep(1);

            sendGpsToMQ(2);
            Thread.sleep(1);

            sendGpsToMQ(3);
            Thread.sleep(1);

            Thread.sleep(5000);

            sendGpsToMQ(4);
            sendGpsToMQ(5);
            sendGpsToMQ(6);

            sendGpsToMQ(7);
            Thread.sleep(1);

            Thread.sleep(10000);

            dataForwardService.asyncConnectOrLoginPlatform(true);
            while (!dataForwardService.isLogin()) {
                Thread.sleep(500);
            }

            Thread.sleep(15000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 应该转发5条车辆实时数据，33条补发数据（或补发加实时共33），12条车辆实时数据
     */
    @Test
    public void sendToMQ5() {
        initMQ();
        try {
            //等待成功登入平台
            while (!dataForwardService.isLogin()) {
                Thread.sleep(500);
            }

            sendGpsToMQ(1);
            sendGpsToMQ(2);
            sendGpsToMQ(3);
            sendGpsToMQ(4);
            sendGpsToMQ(5);

            Thread.sleep(10000);
            nettyClient.disconnectPlatformAndNotAutoConnectOnce();

            for (int i = 6; i < 26; i++) {
                sendGpsToMQ(i);
            }
            Thread.sleep(10000);

            nettyClient.reconnectOrLoginPlatform(true);
            while (!dataForwardService.isLogin()) {
                Thread.sleep(100);
            }
            Thread.sleep(8790);

            nettyClient.disconnectPlatformAndNotAutoConnectOnce();
            for (int i = 26; i < 39; i++) {
                sendGpsToMQ(i);
            }
            nettyClient.reconnectOrLoginPlatform(true);
            while (!dataForwardService.isLogin()) {
                Thread.sleep(100);
            }
            for (int i = 39; i < 51; i++) {
                sendGpsToMQ(i);
            }

            Thread.sleep(30000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    void sendGpsToMQ(int index) {
        byte[] dateBytes = DataUtil.nowBytes();
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                (byte) index,  //应答标志（暂时作为数据序号使用）
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x10, //数据单元长度

                //数据单元
                dateBytes[0], dateBytes[1], dateBytes[2], dateBytes[3], dateBytes[4], dateBytes[5],  //数据采集时间
                0x05,  //信息类型标志:定位数据

                (byte) 255,  //定位状态
                0x06, (byte) 0xBB, 0x7E, 0x59,  //经度
                0x01, (byte) 0xAE, 0x12, (byte) 0xFA,  //纬度

                0x00};

        payLoadBytes[payLoadBytes.length - 1] = DataUtil.calcCheckCode(payLoadBytes);

        System.out.println("Send Gps data to MQ=" + HexUtil.encodeHexStr(payLoadBytes));

//        rocketMQTemplate.sendOneWay(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());
        rocketMQTemplate.send(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());
    }

    @Test
    void pubQueryVin() {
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

                //TODO 校验码
                0x00};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));
        //2323fefe303031323334353637383930313233343501001516051312131431323334353637383930313233343500

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

//        VehicleBasicDataDO byIMEI = vehicleBasicDataMapper.getByIMEI("11");
    }

    @Test
    void pubMQTTLogin() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x01,  //命令标识(0x01,车辆登入)
                0x00,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x1E, //数据单元长度

                //数据单元
                22, 05, 19, 18, 19, 20,  //数据采集时间
                (byte) 255, (byte) 255,  //登入流水号
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't',  //ICCID
                0x00,  //可充电储能子系统
                0x00,  //可充电储能系统编码长度

                0x7E};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));
        //232301006162636465666768696a6b6c6d6e6f707101001e160513121314ffff6162636465666768696a6b6c6d6e6f707172737400007e

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    void pubMQTTMultiData() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                0x00,  //应答标志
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

                //TODO 校验码
                0x00};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

    }

    @Test
    void pubMQTTIntegrate() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                0x00,  //应答标志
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

                //TODO 校验码
                0x00};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

    }

    @Test
    void pubMQTTDriveMotor() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                0x00,  //应答标志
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

                //TODO 校验码
                0x00};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

    }

    @Test
    void pubMQTTGps() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                0x00,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x10, //数据单元长度

                //数据单元
                22, 05, 20, 21, 22, 23,  //数据采集时间
                0x05,  //信息类型标志:定位数据

                (byte) 255,  //定位状态
                0x06, (byte) 0xBB, 0x7E, 0x59,  //经度
                0x01, (byte) 0xAE, 0x12, (byte) 0xFA,  //纬度

                0x46};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));
        //232302006162636465666768696a6b6c6d6e6f707101001016051415161705ff06bb7e5901ae12fa46

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

        rocketMQTemplate.send(MQDataTopicEnum.MD12_UpstreamData, MessageBuilder.withPayload(payLoadBytes).build());
    }

    @Test
    void pubMQTTExtreme() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                0x00,  //应答标志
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

                //TODO 校验码
                0x00};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

    }

    @Test
    void pubMQTTAlert() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                0x00,  //应答标志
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

                //TODO 校验码
                0x00};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

    }

    @Test
    void pubMQTTEss() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                0x00,  //应答标志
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

                //TODO 校验码
                0x00};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

    }

    @Test
    void pubMQTTEssTemperature() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x02,  //命令标识(0x02,实时信息上报)
                0x00,  //应答标志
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

                //TODO 校验码
                0x00};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);

    }

    @Test
    void pubMQTTLogout() {
        int qos = 1;
        byte[] payLoadBytes = {0x23, 0x23,  //起始符
                0x04,  //命令标识(0x04,车辆登出)
                0x00,  //应答标志
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q',  //VIN
                0x01,  //数据加密方式
                0x00, 0x08, //数据单元长度

                //数据单元
                22, 05, 20, 22, 23, 59,  //数据采集时间
                (byte) 255, (byte) 255,  //登出流水号

                0x51};

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));
        //232304006162636465666768696a6b6c6d6e6f707101000816051416173bffff51

        iMqttPublishGateway.sendToMqtt(TOPIC, qos, payLoadBytes);
    }

    @Test
    void xxToUnsigned() {
        byte b = (byte) 0xff;
        Integer i = Byte.toUnsignedInt(b);
        System.out.println(i);


        short s = (short) 0xffff;
        int r = Short.toUnsignedInt(s);
        System.out.println(r);

        int ii = 0xffffffff;
        long l = Integer.toUnsignedLong(ii);
        System.out.println(l);

        byte[] bytes = {0x01, 0x02, 0x03};
        byte[] data = Arrays.copyOfRange(bytes, 2, 2);
        System.out.println(data);
        String str = new String(data);
        System.out.println(str);
    }
}

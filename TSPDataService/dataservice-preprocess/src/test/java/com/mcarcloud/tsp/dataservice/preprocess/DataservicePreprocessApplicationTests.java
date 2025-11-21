package com.mcarcloud.tsp.dataservice.preprocess;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.HexUtil;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.AckTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.MQDataTopicEnum;
import com.mcarcloud.tsp.dataservice.data.constant.VehicleDataTransferProtocolEnum;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.preprocess.client.TestNettyClient;
import com.mcarcloud.tsp.dataservice.preprocess.mqtt.TestDataReceiveFromMQTTCallback;
import com.mcarcloud.tsp.dataservice.preprocess.util.MQTTUtil;
import com.mcarcloud.tsp.dataservice.preprocess.util.RocketMQUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.Message;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SpringBootTest
@Slf4j
class DataservicePreprocessApplicationTests {

    @Resource
    private MQTTUtil mqttUtil;

    @Resource
    private RocketMQUtil rocketMQUtil;

    //private final String TCP_SERVER_IP = "39.98.216.74";
    private final String TCP_SERVER_IP = "localhost";
    private final int TCP_SERVER_PORT = 16188;

    byte[][] vehicleSendGBPayloads = {
            TestData.loginPayLoad,
            TestData.realtimeDataPayLoad,
            TestData.realtimeDataPayLoad,
            TestData.realtimeDataPayLoad,
            TestData.realtimeDataPayLoad,
            TestData.realtimeDataPayLoad,
            TestData.logoutPayLoad,
            TestData.heartbeatPayLoad,
            TestData.heartbeatPayLoad,
            TestData.heartbeatPayLoad,
            TestData.movingAlertAlertPayLoad,
            TestData.movingAlertGPSPayLoad,
            TestData.movingAlertGPSPayLoad,
            TestData.movingAlertGPSPayLoad,
    };

    @Test
    void tcpSetTBoxSettingsAndSendFeedbackTest() throws InterruptedException {
        String vin = "12345678901234567";
        byte[] payload = TestData.updatePayloadVin(TestData.tBoxSettingsPayload, vin);

        TestNettyClient testNettyClient = connectToTCPServer();

        sendGBPayloadsToTCPServer(vin, testNettyClient);

        Thread.sleep(500);

        log.info("等待设置TBox参数命令...（手动发送设置命令）");
        waitForReceivePayloadByTCP(testNettyClient, 0x81, AckTypeEnum.COMMAND, 60);
        log.info("成功接收到设置TBox参数命令");

        Thread.sleep(500);

        log.info("准备发送设置TBox参数反馈数据...");
        payload[2] = (byte) 0x81;
        payload = TestData.bccPayload(payload);
        testNettyClient.sendMsg(payload);
//        assertReceiveSuccessACKByTCP(testNettyClient, payload);
        log.info("成功发送设置TBox参数反馈数据");

        Thread.sleep(2000);

        disconnectToTCPServer(testNettyClient);
    }

    @Test
    void tcpQueryTBoxSettingsAndSendFeedbackTest() throws InterruptedException {
        String vin = "12345678901234567";
        byte[] payload = TestData.updatePayloadVin(TestData.tBoxSettingsPayload, vin);

        TestNettyClient testNettyClient = connectToTCPServer();

        sendGBPayloadsToTCPServer(vin, testNettyClient);

        Thread.sleep(500);

        log.info("等待接收查询TBox参数命令...（手动发送查询命令）");
        waitForReceivePayloadByTCP(testNettyClient, 0x80, AckTypeEnum.COMMAND, 60);
        log.info("成功接收到查询TBox参数命令");

        Thread.sleep(500);

        log.info("准备发送车辆TBox参数反馈数据...");
        payload = TestData.bccPayload(payload);
        testNettyClient.sendMsg(payload);
//        assertReceiveSuccessACKByTCP(testNettyClient, payload);
        log.info("成功发送车辆TBox参数反馈数据");

        Thread.sleep(2000);

        disconnectToTCPServer(testNettyClient);
    }

    @Test
    void tcpSendPayloadsToServerTest() throws InterruptedException {
        int CLIENT_NUM = 10;
        boolean enableQueryVin = true;
        String newVin;
        TestNettyClient testNettyClient;
        List<TestNettyClient> testNettyClientList;

        if (enableQueryVin) {
            for (int i = 0; i < CLIENT_NUM; i++) {
                String imei = "864819059627446";  //只能在TestData.queryVinPayLoad中修改才有效
                queryVehicleVinByTCP(imei);
            }
        }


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
    void tcpReceiveCommandAndSendFeedbackTest() throws InterruptedException {
        String vin = "12345678901234567";
        byte[] commandReceivedFeedbackPayload = TestData.updatePayloadVin(TestData.commandReceivedFeedbackPayload, vin);

        TestNettyClient testNettyClient = connectToTCPServer();

        sendGBPayloadsToTCPServer(vin, testNettyClient);

        log.info("等待接收车控命令...（手动运行DataserviceCommandApplicationTests.postCommandAndWaitforFeedback）");
        byte[] receiveBytes = waitForReceivePayloadByTCP(testNettyClient, 0xD2, AckTypeEnum.COMMAND, 60);
        log.info("成功接收到车控命令");

        log.info("准备发送车辆接收到命令反馈数据...");
        commandReceivedFeedbackPayload[30] = receiveBytes[30];
        commandReceivedFeedbackPayload[31] = receiveBytes[31];
        commandReceivedFeedbackPayload[32] = receiveBytes[32];
        commandReceivedFeedbackPayload[33] = receiveBytes[33];
        commandReceivedFeedbackPayload[34] = receiveBytes[34];
        commandReceivedFeedbackPayload[35] = receiveBytes[35];
        commandReceivedFeedbackPayload[36] = receiveBytes[36];
        commandReceivedFeedbackPayload[37] = receiveBytes[37];

        commandReceivedFeedbackPayload[38] = receiveBytes[38];  //命令ID
        commandReceivedFeedbackPayload = TestData.bccPayload(commandReceivedFeedbackPayload);
        Thread.sleep(500);
        testNettyClient.sendMsg(commandReceivedFeedbackPayload);
        assertReceiveSuccessACKByTCP(testNettyClient, commandReceivedFeedbackPayload);
        log.info("成功发送车辆接收到命令反馈数据");

        Thread.sleep(2000);

        disconnectToTCPServer(testNettyClient);
    }

    @Test
    void tcpOTAReceiveAndSendFeedbackTest() throws InterruptedException {
        String vin = "12345678901234567";
        byte[] otaFeedbackPayLoad = TestData.updatePayloadVin(TestData.otaFeedbackPayLoad, vin);

        TestNettyClient testNettyClient = connectToTCPServer();

        sendGBPayloadsToTCPServer(vin, testNettyClient);

        log.info("等待接收升级命令...（手动运行DataserviceCommandApplicationTests.postOTAAndWaitforFeedback）");
        waitForReceivePayloadByTCP(testNettyClient, 0xD3, AckTypeEnum.COMMAND, 60);
        log.info("成功接收到升级命令");

        Thread.sleep(500);

        log.info("准备发送车辆升级结果反馈数据...");
        otaFeedbackPayLoad = TestData.bccPayload(otaFeedbackPayLoad);
        testNettyClient.sendMsg(otaFeedbackPayLoad);
        assertReceiveSuccessACKByTCP(testNettyClient, otaFeedbackPayLoad);
        log.info("成功发送车辆升级结果反馈数据");

        Thread.sleep(2000);

        disconnectToTCPServer(testNettyClient);
    }

    @Test
    void tcpQueryFirmwareVersionAndSendFeedbackTest() throws InterruptedException {
        String vin = "12345678901234567";
        byte[] firmwareVersionFeedbackPayload = TestData.updatePayloadVin(TestData.firmwareVersionFeedbackPayload, vin);

        TestNettyClient testNettyClient = connectToTCPServer();

        sendGBPayloadsToTCPServer(vin, testNettyClient);

        log.info("等待接收查询固件版本命令...（手动运行DataserviceCommandApplicationTests.postQueryFirmwareVersionAndWaitforFeedback）");
        waitForReceivePayloadByTCP(testNettyClient, 0xD3, AckTypeEnum.COMMAND, 60);
        log.info("成功接收到查询固件版本命令");

        Thread.sleep(500);

        log.info("准备发送车辆固件版本反馈数据...");
        firmwareVersionFeedbackPayload = TestData.bccPayload(firmwareVersionFeedbackPayload);
        testNettyClient.sendMsg(firmwareVersionFeedbackPayload);
        assertReceiveSuccessACKByTCP(testNettyClient, firmwareVersionFeedbackPayload);
        log.info("成功发送车辆固件版本反馈数据");

        Thread.sleep(2000);

        disconnectToTCPServer(testNettyClient);
    }

    @Test
    void mqttSendPayloadsToServerTest() throws InterruptedException {
//        subDownstreamDataByMQTT();

        int CLIENT_NUM = 10;
        String newVin;

        for (int i = 0; i < CLIENT_NUM; i++) {
            String imei = "864819059627446";  //只能在TestData.queryVinPayLoad中修改才有效
            queryVehicleVinByMQTT(imei);

            newVin = "1234567890123456" + i % 10;

            sendGBPayloadsToMQTTServer(newVin);
        }

        Thread.sleep(3000);
    }

    @Test
    void mqttReceiveCommandAndSendFeedbackTest() throws InterruptedException {
        String vin = "12345678901234567";
        byte[] commandReceivedFeedbackPayload = TestData.updatePayloadVin(TestData.commandReceivedFeedbackPayload, vin);

        sendGBPayloadsToMQTTServer(vin);

        log.info("等待接收车控命令...（手动运行DataserviceCommandApplicationTests.postCommandAndWaitforFeedback）");
        byte[] receiveBytes = waitForReceivePayloadByMQTT(0xD2, AckTypeEnum.COMMAND, 60);
        log.info("成功接收到车控命令");

        log.info("准备发送车辆接收到命令反馈数据...");
        commandReceivedFeedbackPayload[30] = receiveBytes[30];
        commandReceivedFeedbackPayload[31] = receiveBytes[31];
        commandReceivedFeedbackPayload[32] = receiveBytes[32];
        commandReceivedFeedbackPayload[33] = receiveBytes[33];
        commandReceivedFeedbackPayload[34] = receiveBytes[34];
        commandReceivedFeedbackPayload[35] = receiveBytes[35];
        commandReceivedFeedbackPayload[36] = receiveBytes[36];
        commandReceivedFeedbackPayload[37] = receiveBytes[37];

        commandReceivedFeedbackPayload[38] = receiveBytes[38];  //命令ID
        commandReceivedFeedbackPayload = TestData.bccPayload(commandReceivedFeedbackPayload);
        Thread.sleep(500);
        sendToMQTTServer(vin, commandReceivedFeedbackPayload, 0);
        assertReceiveSuccessACKByMQTT(commandReceivedFeedbackPayload);
        log.info("成功发送车辆接收到命令反馈数据");

        Thread.sleep(2000);
    }

    @Test
    void mqttOTAReceiveAndSendFeedbackTest() throws InterruptedException {
        String vin = "12345678901234567";
        byte[] otaFeedbackPayLoad = TestData.updatePayloadVin(TestData.otaFeedbackPayLoad, vin);

        sendGBPayloadsToMQTTServer(vin);

        log.info("等待接收升级命令...（手动运行DataserviceCommandApplicationTests.postOTAAndWaitforFeedback）");
        waitForReceivePayloadByMQTT(0xD3, AckTypeEnum.COMMAND, 60);
        log.info("成功接收到升级命令");

        Thread.sleep(500);

        log.info("准备发送车辆升级结果反馈数据...");
        otaFeedbackPayLoad = TestData.bccPayload(otaFeedbackPayLoad);
        sendToMQTTServer(vin, otaFeedbackPayLoad, 0);
        assertReceiveSuccessACKByMQTT(otaFeedbackPayLoad);
        log.info("成功发送车辆升级结果反馈数据");

        Thread.sleep(2000);
    }

    @Test
    void mqttQueryFirmwareVersionAndSendFeedbackTest() throws InterruptedException {
        String vin = "12345678901234567";

        sendGBPayloadsToMQTTServer(vin);

        log.info("等待接收查询固件版本命令...（手动运行DataserviceCommandApplicationTests.postQueryFirmwareVersionAndWaitforFeedback）");
        waitForReceivePayloadByMQTT(0xD3, AckTypeEnum.COMMAND, 60);
        log.info("成功接收到查询固件版本命令");

        Thread.sleep(500);

        log.info("准备发送车辆固件版本反馈数据...");
        byte[] firmwareVersionFeedbackPayload = TestData.updatePayloadVin(TestData.firmwareVersionFeedbackPayload, vin);
        firmwareVersionFeedbackPayload = TestData.bccPayload(firmwareVersionFeedbackPayload);
        sendToMQTTServer(vin, firmwareVersionFeedbackPayload, 0);
        assertReceiveSuccessACKByMQTT(firmwareVersionFeedbackPayload);
        log.info("成功发送车辆固件版本反馈数据");

        Thread.sleep(2000);
    }


    @Test
    void sendCommandToMQ() throws InterruptedException {
        byte[] payLoadBytes = Arrays.copyOf(TestData.loginPayLoad, TestData.loginPayLoad.length);

        DataPacket dataPacket = DataPacket.create(payLoadBytes, false);

        DataPacket ackDataPacket = dataPacket.createAckDataPacket(AckTypeEnum.SUCCESS);

        Message message = DataUtil.convertToMQMessage(MQDataTopicEnum.MD12_Command_DownstreamData, ackDataPacket.getVin(), "KEYS",
                ackDataPacket.toPayload(), 1, VehicleDataTransferProtocolEnum.MQTT);

//        List<Message> messageList = new ArrayList<>();
//        messageList.add(message);
        rocketMQUtil.syncSendReceiveDataToMQ(message, 1);

        Thread.sleep(5000);
    }

    @Test
    void pubAllToMQTT() {
        pubMQTTEMMC();
        pubQueryVin();
        pubMQTTLogin();
        pubMQTTMultiData();
        pubMQTTIntegrate();
        pubMQTTDriveMotor();
        pubMQTTGps();
        pubMQTTExtreme();
        pubMQTTAlert();
        pubMQTTEss();
        pubMQTTEssTemperature();
        pubMQTTLogout();

    }

    @Test
    void pubMQTTEMMC() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.emmcPayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);
    }

    @Test
    void pubQueryVin() {
        final String imei = "864819059627446";  //只能在TestData.queryVinPayLoad中修改才有效
        int qos = 0;

        byte[] payLoadBytes = TestData.bccPayload(TestData.queryVinPayLoad);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(imei, payLoadBytes, qos);
    }

    @Test
    void pubMQTTLogin() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.loginPayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);
    }

    @Test
    void pubMQTTMultiData() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.realtimeDataPayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);

    }

    @Test
    void pubMQTTIntegrate() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.integratePayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);

    }

    @Test
    void pubMQTTDriveMotor() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.driveMotorPayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);

    }

    @Test
    void pubMQTTGps() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.gpsPayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);
    }

    @Test
    void pubMQTTExtreme() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.extremePayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);

    }

    @Test
    void pubMQTTAlert() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.alertPayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);

    }

    @Test
    void pubMQTTEss() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.essPayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);

    }

    @Test
    void pubMQTTEssTemperature() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.essTemperaturePayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);

    }

    @Test
    void pubMQTTLogout() {
        String vin = "12345678901234567";
        int qos = 0;

        byte[] payLoadBytes = TestData.updatePayloadVin(TestData.logoutPayLoad, vin);

        System.out.println("Publish MQTT test data=" + HexUtil.encodeHexStr(payLoadBytes));

        sendToMQTTServer(vin, payLoadBytes, qos);
    }

    private void assertReceiveSuccessACKByTCP(TestNettyClient testNettyClient, byte[] sendPayload) throws InterruptedException {
        int blockingTimeoutSeconds = 5;

        byte[] receivePayload = testNettyClient.waitForReceiveMessage(blockingTimeoutSeconds * 1000);
        Assert.notNull(receivePayload, "超时(" + blockingTimeoutSeconds + "秒)未收到ACK");

        DataPacket dataPacket = DataPacket.create(receivePayload, false);
        log.info("收到{}数据包, vin={}", dataPacket.getDataTypeStr(), dataPacket.getVin());

        assertIsSuccessAck(sendPayload, receivePayload);

    }

    private byte[] waitForReceivePayloadByTCP(TestNettyClient testNettyClient, int dataType, int ackType) throws InterruptedException {
        return waitForReceivePayloadByTCP(testNettyClient, dataType, ackType, 5);
    }

    private byte[] waitForReceivePayloadByTCP(TestNettyClient testNettyClient, int dataType, int ackType, int blockingTimeoutSeconds) throws InterruptedException {
        byte[] receivePayload = testNettyClient.waitForReceiveMessage(blockingTimeoutSeconds * 1000);
        Assert.notNull(receivePayload, "超时(" + blockingTimeoutSeconds + "秒)未收到ACK");

        DataPacket dataPacket = DataPacket.create(receivePayload, false);
        Assert.notNull(dataPacket);

        log.info("收到{}数据包, vin={}", dataPacket.getDataTypeStr(), dataPacket.getVin());
        Assert.isTrue(dataPacket.getDataType() == dataType
                && dataPacket.getAckType() == ackType);

        return receivePayload;
    }

    private void assertReceiveSuccessACKByMQTT(byte[] sendPayload) throws InterruptedException {
        int blockingTimeoutSeconds = 5;

        byte[] receivePayload = TestDataReceiveFromMQTTCallback.waitForReceiveMessage(blockingTimeoutSeconds * 1000);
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
            payload = TestData.updatePayloadVin(vehicleSendGBPayloads[j], vin);
            testNettyClient.sendMsg(payload);
            assertReceiveSuccessACKByTCP(testNettyClient, payload);
        }
        log.info("成功发送车辆国标数据");
    }

    private void queryVehicleVinByTCP(String imei) throws InterruptedException {
        log.info("查询车辆VIN...");
        byte[] payload;
        TestNettyClient testNettyClient = connectToTCPServer();
        payload = TestData.bccPayload(TestData.queryVinPayLoad);
        testNettyClient.sendMsg(payload);
        assertReceiveSuccessACKByTCP(testNettyClient, payload);
        disconnectToTCPServer(testNettyClient);
        log.info("成功查询车辆VIN");
    }

    private void disconnectToTCPServer(TestNettyClient testNettyClient) {
        testNettyClient.disconnect();
    }

    @Resource(name = "testInbound")  //TODO
    MqttPahoMessageDrivenChannelAdapter mqttPahoMessageDrivenChannelAdapter;

    private void subDownstreamDataByMQTT() {
        String MD12_VIN_DownstreamData = "MD12/+/DownstreamData/#";
        mqttPahoMessageDrivenChannelAdapter.addTopic(MD12_VIN_DownstreamData, 0);
    }

    private void sendGBPayloadsToMQTTServer(String newVin) throws InterruptedException {
        log.info("发送车辆国标数据...");
        byte[] payload;
        for (int j = 0; j < vehicleSendGBPayloads.length; j++) {
            payload = TestData.updatePayloadVin(vehicleSendGBPayloads[j], newVin);
            sendToMQTTServer(newVin, payload, 0);
            assertReceiveSuccessACKByMQTT(payload);
        }
        log.info("成功发送车辆国标数据");
    }

    private void sendToMQTTServer(String vin, byte[] payload, int qos) {
        String topic = TestData.getUpstreamDataTopicByMQTT(vin);
        mqttUtil.sendToMQTT(topic, qos, payload);
    }

    private void queryVehicleVinByMQTT(String imei) throws InterruptedException {
        log.info("查询车辆VIN...");
        byte[] payload = TestData.bccPayload(TestData.queryVinPayLoad);
        int qos = 1;
        sendToMQTTServer(imei, payload, qos);
        assertReceiveSuccessACKByMQTT(payload);
        log.info("成功查询车辆VIN");
    }

    private byte[] waitForReceivePayloadByMQTT(int dataType, int ackType) throws InterruptedException {
        return waitForReceivePayloadByMQTT(dataType, ackType, 5);
    }

    private byte[] waitForReceivePayloadByMQTT(int dataType, int ackType, int blockingTimeoutSeconds) throws InterruptedException {
        byte[] receivePayload = TestDataReceiveFromMQTTCallback.waitForReceiveMessage(blockingTimeoutSeconds * 1000);
        Assert.notNull(receivePayload, "超时(" + blockingTimeoutSeconds + "秒)未收到ACK");

        DataPacket dataPacket = DataPacket.create(receivePayload, false);
        Assert.notNull(dataPacket);

        log.info("收到{}数据包, vin={}", dataPacket.getDataTypeStr(), dataPacket.getVin());
        Assert.isTrue(dataPacket.getDataType() == dataType
                && dataPacket.getAckType() == ackType);

        return receivePayload;
    }
}

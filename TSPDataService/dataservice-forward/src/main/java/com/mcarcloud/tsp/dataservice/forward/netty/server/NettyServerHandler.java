package com.mcarcloud.tsp.dataservice.forward.netty.server;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.AckTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.MQMessageUserPropertyEnum;
import com.mcarcloud.tsp.dataservice.data.constant.VehicleDataTransferProtocolEnum;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.forward.VehicleComplianceTesting;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.GenericMessage;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@ChannelHandler.Sharable
public class NettyServerHandler extends SimpleChannelInboundHandler<Object> {
    public static VehicleComplianceTesting vehicleComplianceTesting;
//    public static VehicleComplianceTesting vehicleComplianceTesting = new VehicleComplianceTesting(2, "12345678901234560");

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Object msg) throws Exception {
//        if (msg.getCmd().equals(MessageBase.Message.CommandType.HEARTBEAT_REQUEST)) {
//            log.info("收到客户端发来的心跳消息：{}", msg.toString());
//            //回应pong
//            ctx.writeAndFlush(new HeartbeatResponsePacket());
//        } else if (msg.getCmd().equals(MessageBase.Message.CommandType.NORMAL)) {
//            log.info("收到客户端的业务消息：{}",msg.toString());
//        }

        ByteBuf buf = (ByteBuf) msg;
        byte[] payload = new byte[buf.readableBytes()];
        buf.readBytes(payload);
        log.debug("服务器端收到[{}][{}]消息：{}", ctx.channel().remoteAddress(), msg, Arrays.toString(payload));

//        addMessageToQueue(ctx, payload);
        if (vehicleComplianceTesting != null) {
            if (vehicleComplianceTesting.receiveVehicleData(payload)) {
                log.info("VehicleComplianceTesting Result:{}", vehicleComplianceTesting.getResult());

                DataPacket dataPacket = DataPacket.create(payload, false);
                if (dataPacket.getAckType() == AckTypeEnum.COMMAND) {  //若是命令包则返回ACK
                    byte[] ackPayload = dataPacket.createAckWithData(payload, AckTypeEnum.SUCCESS);
                    sendToVehicle(ctx, ackPayload);
                    log.debug("发送ACK给车辆：remoteAddress={}, payload={}", ctx.channel().remoteAddress(), DataUtil.toHexString(ackPayload));
                }
            } else {
                log.error("测试数据与测试项目或测试车辆不匹配");

                DataPacket dataPacket = DataPacket.create(payload, false);
                if (dataPacket.getAckType() == AckTypeEnum.COMMAND) {  //若是命令包则返回ACK
                    byte[] ackPayload = dataPacket.createAckWithData(payload, AckTypeEnum.ERROR);
                    sendToVehicle(ctx, ackPayload);
                    log.debug("发送ACK给车辆：remoteAddress={}, payload={}", ctx.channel().remoteAddress(), DataUtil.toHexString(ackPayload));
                }
            }
        }
    }

    private void sendToVehicle(ChannelHandlerContext ctx, byte[] payload) {
        ctx.writeAndFlush(Unpooled.copiedBuffer(payload));
    }

//    private void addMessageToQueue(ChannelHandlerContext ctx, byte[] payload) {
//        DataPacket dataPacket = DataPacket.create(payload, false); //检查数据包是否可解析  //TODO:预先分配空间，循环使用
//        if (dataPacket != null) {  //数据包可解析
//            String vin = dataPacket.getVin();
//
//            //1.添加或更新车辆连接的channel
//            Channel ch = NettyChannelManager.getChannel(vin);
//
//            //2.将数据添加到处理队列
//            Map<String, Object> headers = new HashMap<>();
//            headers.put(DataReceiveFromMQTTCallback.MQTT_RECEIVED_TOPIC, VehicleDataTransferProtocolEnum.TCP);
//            headers.put(MQMessageUserPropertyEnum.VEHICLE_DATA_TRANSFER_PROTOCOL, VehicleDataTransferProtocolEnum.TCP);
//            DataPreprocessService.messageQueue.add(new GenericMessage(payload, new MessageHeaders(headers)));
//        } else {  //数据包不可解析
//            log.error("无法解析数据包（丢弃该数据包），关闭TCP连接: remoteAddress={}, payload={}", ctx.channel().remoteAddress(), DataUtil.toHexString(payload));
//
//            //关闭链接
//            ctx.close();
//
//            //TODO:若多次无法解析，要禁止与该IP的TCP连接，否则可能DDOS攻击
//        }
//    }
}

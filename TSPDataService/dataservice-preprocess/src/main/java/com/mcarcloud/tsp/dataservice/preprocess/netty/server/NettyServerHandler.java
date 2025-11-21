package com.mcarcloud.tsp.dataservice.preprocess.netty.server;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.MQMessageUserPropertyEnum;
import com.mcarcloud.tsp.dataservice.data.constant.VehicleDataTransferProtocolEnum;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.preprocess.DataPreprocessService;
import com.mcarcloud.tsp.dataservice.preprocess.DataReceiveFromMQTTCallback;
import com.mcarcloud.tsp.dataservice.preprocess.Status;
import com.mcarcloud.tsp.dataservice.preprocess.netty.util.NettyChannelManager;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.GenericMessage;

import java.util.*;

@Slf4j
@ChannelHandler.Sharable
public class NettyServerHandler extends SimpleChannelInboundHandler<Object> {

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        log.info("已建立TCP连接, remoteAddress={}", ctx.channel().remoteAddress());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        List<String> vinList = NettyChannelManager.getKey(ctx.channel());
        if (vinList == null || vinList.size() == 0) {
            log.info("TCP连接已断开, vin=null, remoteAddress={}", ctx.channel().remoteAddress());
        } else if (vinList.size() == 1) {
            String vin = vinList.get(0);

            log.info("TCP连接已断开, 删除车辆连接信息：vin={}, remoteAddress={}", vin, ctx.channel().remoteAddress());

            NettyChannelManager.remove(vin);

            Set<String> allKeys = NettyChannelManager.getAllKeys();
            log.info("剩余{}辆车登入={}", allKeys.size(), allKeys);
        } else {
            int size = vinList.size();
            for (int i = 0; i < size; i++) {
                String vin = vinList.get(i);

                log.error("TCP连接已断开({}个vin使用同一个Channel), 删除车辆连接信息：i={}, vin={}, remoteAddress={}", size, i, vin, ctx.channel().remoteAddress());
                NettyChannelManager.remove(vin);
            }

            Set<String> allKeys = NettyChannelManager.getAllKeys();
            log.info("剩余{}辆车登入={}", allKeys.size(), allKeys);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        // Close the connection when an exception is raised.
        cause.printStackTrace();
        ctx.close();
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Object msg) {
        ByteBuf buf = (ByteBuf) msg;
        byte[] payload = new byte[buf.readableBytes()];
        buf.readBytes(payload);
        log.debug("服务器端收到[{}][{}]消息：{}", ctx.channel().remoteAddress(), msg, Arrays.toString(payload));

        preprocessAndAddMessageToQueue(ctx, payload);
    }

    private void preprocessAndAddMessageToQueue(ChannelHandlerContext ctx, byte[] payload) {
        DataPacket dataPacket = DataPacket.create(payload, false); //检查数据包是否可解析
        if (dataPacket != null) {  //数据包可解析
            Status.getInstance().addReceiveData(VehicleDataTransferProtocolEnum.TCP, payload);

            String vin = dataPacket.getVin();

            //1.添加或更新车辆连接的channel
            Channel ch = NettyChannelManager.getChannel(vin);
            if (null == ch || ctx.channel() != ch) {
                int res = NettyChannelManager.synchronizedAddOrUpdateChannel(vin, ctx.channel());
                if (res == 1) {
                    Set<String> allKeys = NettyChannelManager.getAllKeys();
                    log.info("添加车辆连接信息：vin={}, remoteAddress={}, 当前共{}辆车登入={}", vin, ctx.channel().remoteAddress(), allKeys.size(), allKeys);
                } else {
                    log.info("更新车辆连接信息：vin={}, remoteAddress={}", vin, ctx.channel().remoteAddress());
                }
            }

            //2.将数据添加到处理队列
            Map<String, Object> headers = new HashMap<>();
            headers.put(DataReceiveFromMQTTCallback.MQTT_RECEIVED_TOPIC, VehicleDataTransferProtocolEnum.TCP);
            headers.put(MQMessageUserPropertyEnum.VEHICLE_DATA_TRANSFER_PROTOCOL, VehicleDataTransferProtocolEnum.TCP);
            DataPreprocessService.messageQueue.add(new GenericMessage(payload, new MessageHeaders(headers)));
        } else {  //数据包不可解析
            Status.getInstance().addReceiveData(VehicleDataTransferProtocolEnum.TCP, payload != null ? payload : new byte[0]);
            Status.getInstance().incrementAndGetReceiveErrDataCount();
            log.error("无法解析数据包（丢弃该数据包），关闭TCP连接: remoteAddress={}, payload={}", ctx.channel().remoteAddress(), DataUtil.toHexString(payload));

            //关闭链接
            ctx.close();

            //TODO:若多次无法解析，要禁止与该IP的TCP连接，否则可能DDOS攻击
        }
    }
}

package com.mcarcloud.tsp.dataservice.preprocess.util;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.preprocess.netty.util.NettyChannelManager;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TCPUtil implements VehicleDataTransferInterface {

    @Value("${tcp-server.enable}")
    private boolean enableTCP;

    @Override
    public void sendToVehicle(final byte[] payload) {
        if (!enableTCP) {
            log.debug("未启用TCP协议，无法发送数据给车辆, payload={}", DataUtil.toHexString(payload));
            return;
        }

        try {
            DataPacket dataPacket = DataPacket.create(payload, false);
            final String vin = dataPacket.getVin();
            final String dataTypeStr = dataPacket.getDataTypeStr();

            Channel channel = NettyChannelManager.getChannel(vin);
            if (null != channel) {
                final String remoteAddress = channel.remoteAddress().toString();

                ChannelFuture channelFuture = channel.writeAndFlush(Unpooled.copiedBuffer(payload));
                channelFuture.addListener((ChannelFutureListener) future -> {
                    if (future.isSuccess()) {
                        log.debug("成功发送{}[TCP]给车辆, vin={}, remoteAddress={}, payload={}", dataTypeStr, vin, remoteAddress, DataUtil.toHexString(payload));
                    } else {
                        log.error("失败发送{}[TCP]给车辆, vin={}, remoteAddress={}, payload={}", dataTypeStr, vin, remoteAddress, DataUtil.toHexString(payload));
                    }
                });
            } else {
                //不处理车辆不在线无法发送的情况，在命令存入MQ前应先判断车辆在线（若存入MQ前车辆在线，到这里车辆不在线，则按命令超时处理）
                log.error("无法发送{}[TCP]给车辆, 车辆不在线, vin={}, payload={}", dataTypeStr, vin, DataUtil.toHexString(payload));
            }
        } catch (Exception e) {
            e.printStackTrace();

            log.error("无法发送[TCP]给车辆, 发生异常, payload={}", DataUtil.toHexString(payload));
        }
    }
}

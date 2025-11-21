package com.mcarcloud.tsp.dataservice.forward.netty.client;

import com.mcarcloud.tsp.dataservice.forward.DataForwardService;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.concurrent.LinkedTransferQueue;
import java.util.concurrent.TimeUnit;


@Component
@Slf4j
public class NettyClient {
    @Value("${platform.vin}")
    private String platformVin;
    @Value("${platform.port}")
    private int port;
    @Value("${platform.ip}")
    private String host;

    @Value("${platform.heartbeat_interval_seconds}")
    private int heartbeatIntervalSeconds;

    @Value("${platform.auto-connect-delay-seconds}")
    private long autoConnectDelaySeconds;

    @Value("${platform.is-auto-connect}")
    private boolean isAutoConnect;

    @Value("${platform.is-auto-login}")
    private boolean isAutoLogin;

    /**
     * 收到断开TCP连接命令时设置此位，从而在channelInactive回调函数中忽略isAutoConnect不自动重连一次，下次建立TCP连接时会重置此位
     */
    private boolean isNotAutoConnectOnce = false;

    @Resource
    @Lazy
    DataForwardService dataForwardService;

    private EventLoopGroup group = new NioEventLoopGroup();

    private SocketChannel socketChannel;

    /**
     * 公共平台返回的ACK
     */
    private final LinkedTransferQueue<byte[]> ackQueue = new LinkedTransferQueue<>();

    public LinkedTransferQueue<byte[]> getAckQueue() {
        return ackQueue;
    }

    public String getPlatformVin() {
        return platformVin;
    }

    public int getHeartbeatIntervalSeconds() {
        return heartbeatIntervalSeconds;
    }

    public void connectPlatform() {
        if (!isActive()) {
            doConnectPlatform();
        } else {
            log.info("已建立TCP连接，无需重复连接！");
        }
    }

    public void doConnectPlatform() {
        log.info("建立TCP连接中...IP={}, Port={}", host, port);

        ackQueue.clear();
        isNotAutoConnectOnce = false;

        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(group)
                .channel(NioSocketChannel.class)
                .remoteAddress(host, port)
                .option(ChannelOption.SO_KEEPALIVE, true)
                .option(ChannelOption.TCP_NODELAY, true)
                .handler(new ClientHandlerInitilizer(this));
        ChannelFuture future = bootstrap.connect();
        //客户端断线重连逻辑
        future.addListener((ChannelFutureListener) future1 -> {
            if (future1.isSuccess()) {
                if (getHeartbeatIntervalSeconds() > 0) {
                    log.info("连接{}:{}成功，心跳间隔{}秒", host, port, heartbeatIntervalSeconds);
                } else {
                    log.info("连接{}:{}成功", host, port);
                }
            } else {
                log.info("连接失败，进行断线重连");
                future1.channel().eventLoop().schedule(() -> doConnectPlatform(), getAutoConnectDelaySeconds(), TimeUnit.SECONDS);
            }
        });
        socketChannel = (SocketChannel) future.channel();
    }

    public void disconnectPlatform() {
        log.info("关闭TCP连接中...");
        if (isActive()) {
            socketChannel.close();
            log.info("TCP连接关闭成功");
        } else {
            log.info("TCP未连接，无需关闭");
        }
    }

    public void disconnectPlatformAndNotAutoConnectOnce() {
        log.info("手动关闭TCP连接，并关闭本次自动连接功能");
        isNotAutoConnectOnce = true;
        disconnectPlatform();
    }

    public boolean isActive() {
        return socketChannel != null && socketChannel.isActive();
    }

    public void sendMsg(byte[] message) {
        if (isActive()) {
            log.debug("客户端发送消息：{}", Arrays.toString(message));

            socketChannel.writeAndFlush(Unpooled.copiedBuffer(message));
        } else {
            log.debug("未连接，客户端无法发送消息：{}", Arrays.toString(message));
        }
    }

    public int getPort() {
        return port;
    }

    public String getHost() {
        return host;
    }

    public boolean isAutoConnect() {
        return isAutoConnect;
    }

    public boolean isAutoLogin() {
        return isAutoLogin;
    }

    public long getAutoConnectDelaySeconds() {
        return autoConnectDelaySeconds;
    }

    public void setLogoutPlatform() {
        dataForwardService.setLogoutPlatform();
    }

    public boolean isNotAutoConnectOnce() {
        return isNotAutoConnectOnce;
    }

    public void reconnectOrLoginPlatform(boolean isAutoLogin) {
        dataForwardService.asyncConnectOrLoginPlatform(isAutoLogin);
    }
}

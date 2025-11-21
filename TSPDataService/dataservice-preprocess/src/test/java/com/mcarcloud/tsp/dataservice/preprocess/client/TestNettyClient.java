package com.mcarcloud.tsp.dataservice.preprocess.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;

import java.util.Arrays;
import java.util.concurrent.LinkedTransferQueue;
import java.util.concurrent.TimeUnit;

//@Component
@Slf4j
public class TestNettyClient {
    public static final LinkedTransferQueue<byte[]> messageQueue = new LinkedTransferQueue<>();

    private EventLoopGroup group = new NioEventLoopGroup();

    private SocketChannel socketChannel;

    public void connect(String host, int port) {
        log.info("建立TCP连接中...IP={}, Port={}", host, port);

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
                log.info("连接{}:{}成功", host, port);
            } else {
                log.info("连接失败");
            }
        });
        socketChannel = (SocketChannel) future.channel();
    }

    public void disconnect() {
        log.info("关闭TCP连接中...");
        if (isActive()) {
            socketChannel.close();
            log.info("TCP连接关闭成功");
        } else {
            log.info("TCP未连接或已关闭，无需再次关闭");
        }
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

    public void receiveMessage(ChannelHandlerContext ctx, byte[] bytes) {
        messageQueue.add(bytes);

        if(messageQueue.size() > 1024) {
            messageQueue.clear();
        }
    }

    public byte[] waitForReceiveMessage(long blockingTimeout) throws InterruptedException {
        return messageQueue.poll(blockingTimeout, TimeUnit.MILLISECONDS);
    }
}

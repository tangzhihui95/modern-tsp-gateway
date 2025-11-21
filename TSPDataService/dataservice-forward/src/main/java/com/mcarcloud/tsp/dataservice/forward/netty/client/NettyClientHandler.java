package com.mcarcloud.tsp.dataservice.forward.netty.client;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.EventLoop;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Slf4j
public class NettyClientHandler extends SimpleChannelInboundHandler<Object> {
    public final NettyClient nettyClient;

    public NettyClientHandler(NettyClient nettyClient) {
        this.nettyClient = nettyClient;
    }

    /**
     * 通道就绪后调用此方法
     *
     * @param ctx
     * @throws Exception
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        log.info("Netty: channelActive（TCP连接已建立）, remoteAddress={}", ctx.channel().remoteAddress());

//        ctx.writeAndFlush(Unpooled.copiedBuffer(new byte[]{0x05, 0x06, 0x07}));
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);

        log.info("Netty: channelInactive（TCP连接已断开）, remoteAddress={}", ctx.channel().remoteAddress());

        nettyClient.setLogoutPlatform();

        if (nettyClient.isAutoConnect()) {
            if (nettyClient.isNotAutoConnectOnce()) {
                log.info("手动关闭连接，请手动重新建立TCP连接");
            } else {
                log.info("自动连接已开启，{}秒后尝试重新建立TCP连接...", nettyClient.getAutoConnectDelaySeconds());

                EventLoop eventLoop = ctx.channel().eventLoop();
                eventLoop.schedule(() -> nettyClient.reconnectOrLoginPlatform(nettyClient.isAutoLogin()), nettyClient.getAutoConnectDelaySeconds(), TimeUnit.SECONDS);
            }
        } else {
            log.info("自动连接已关闭，请手动重新建立TCP连接");
        }
    }

    /**
     * 如果服务端发生消息给客户端，下面方法进行接收消息
     *
     * @param ctx
     * @param msg
     * @throws Exception
     */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Object msg) throws Exception {
        //TODO
        ByteBuf buf = (ByteBuf) msg;
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);

        log.debug("客户端收到({})消息：{}", ctx.channel().remoteAddress(), Arrays.toString(bytes));

        nettyClient.getAckQueue().add(bytes);
    }

    /**
     * 处理异常, 一般将实现异常处理逻辑的Handler放在ChannelPipeline的最后
     * 这样确保所有入站消息都总是被处理，无论它们发生在什么位置，下面只是简单的关闭Channel并打印异常信息
     *
     * @param ctx
     * @param cause
     * @throws Exception
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();
        ctx.close();

        log.info("Netty: exceptionCaught");
    }
}

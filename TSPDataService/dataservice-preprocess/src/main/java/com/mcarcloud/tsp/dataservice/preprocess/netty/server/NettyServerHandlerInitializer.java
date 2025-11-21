package com.mcarcloud.tsp.dataservice.preprocess.netty.server;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

public class NettyServerHandlerInitializer extends ChannelInitializer<Channel> {
    private boolean enableDebugLog;
    private boolean enableIdleStateHandler;
    private int readerIdleTime;

    public NettyServerHandlerInitializer(boolean enableDebugLog, boolean enableIdleStateHandler, int readerIdleTime) {
        this.enableDebugLog = enableDebugLog;
        this.enableIdleStateHandler = enableIdleStateHandler;
        this.readerIdleTime = readerIdleTime;
    }

    @Override
    protected void initChannel(Channel ch) {
        if (enableDebugLog) {
            ch.pipeline().addLast(new LoggingHandler(LogLevel.DEBUG));  //debug日志
        }
        if (enableIdleStateHandler) {
            ch.pipeline().addLast(new ServerIdleStateHandler(readerIdleTime));  //空闲检测
        }

        ch.pipeline().addLast(new NettyServerHandler());
    }
}

package com.mcarcloud.tsp.dataservice.preprocess.netty.server;

import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

@Slf4j
public class ServerIdleStateHandler extends IdleStateHandler {
    private int readerIdleTime;
    /**
     *
     * @param readerIdleTime 读空闲检测时间
     */
    public ServerIdleStateHandler(int readerIdleTime) {
        super(readerIdleTime, 0, 0, TimeUnit.MINUTES);

        this.readerIdleTime = readerIdleTime;
    }

    @Override
    protected void channelIdle(ChannelHandlerContext ctx, IdleStateEvent evt) throws Exception {
        log.info("{} 分内没有读取到数据,关闭连接", readerIdleTime);
        ctx.channel().close();
    }
}

package com.mcarcloud.tsp.dataservice.preprocess.netty.client;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
public class HeartbeatHandler extends ChannelInboundHandlerAdapter {
    private final NettyClient nettyClient;

    public HeartbeatHandler(NettyClient nettyClient) {
        this.nettyClient = nettyClient;
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent idleStateEvent = (IdleStateEvent) evt;
            if (idleStateEvent.state() == IdleState.WRITER_IDLE) {
                //已经X秒没有发送数据给服务端（X秒为new IdleStateHandler的第二个参数）

//                DataPacket heartbeatPacket = DataPacket.createHeartbeat(nettyClient.getPlatformVin());
//                byte[] heartbeatBytes = heartbeatPacket.toPayload();
//                log.debug("发送心跳报文，报文内容：" + DataUtil.toHexString(heartbeatBytes));
//                nettyClient.sendMsg(heartbeatBytes);
            }
        } else {
            super.userEventTriggered(ctx, evt);
        }
    }
}

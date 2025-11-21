package com.mcarcloud.tsp.dataservice.preprocess.netty.client;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.handler.timeout.IdleStateHandler;

public class ClientHandlerInitilizer extends ChannelInitializer<Channel> {
    public final NettyClient nettyClient;

    public ClientHandlerInitilizer(NettyClient nettyClient) {
        this.nettyClient = nettyClient;
    }

    @Override
    protected void initChannel(Channel ch) throws Exception {
//        if (nettyClient.getHeartbeatIntervalSeconds() > 0) {
//            ch.pipeline()
//                    .addLast(new IdleStateHandler(0, nettyClient.getHeartbeatIntervalSeconds(), 0))
//                    .addLast(new HeartbeatHandler(nettyClient));
//        }
        ch.pipeline()
//                .addLast(new ProtobufVarint32FrameDecoder())
//                .addLast(new ProtobufDecoder(MessageBase.Message.getDefaultInstance()))
//                .addLast(new ProtobufVarint32LengthFieldPrepender())
//                .addLast(new ProtobufEncoder())
                .addLast(new NettyClientHandler(nettyClient));
    }
}

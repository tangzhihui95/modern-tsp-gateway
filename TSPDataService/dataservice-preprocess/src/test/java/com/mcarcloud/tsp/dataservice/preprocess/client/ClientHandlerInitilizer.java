package com.mcarcloud.tsp.dataservice.preprocess.client;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;

public class ClientHandlerInitilizer extends ChannelInitializer<Channel> {
    public final TestNettyClient testNettyClient;

    public ClientHandlerInitilizer(TestNettyClient testNettyClient) {
        this.testNettyClient = testNettyClient;
    }

    @Override
    protected void initChannel(Channel ch) throws Exception {
//        if (testNettyClient.getHeartbeatIntervalSeconds() > 0) {
//            ch.pipeline()
//                    .addLast(new IdleStateHandler(0, testNettyClient.getHeartbeatIntervalSeconds(), 0))
//                    .addLast(new HeartbeatHandler(testNettyClient));
//        }
        ch.pipeline()
//                .addLast(new ProtobufVarint32FrameDecoder())
//                .addLast(new ProtobufDecoder(MessageBase.Message.getDefaultInstance()))
//                .addLast(new ProtobufVarint32LengthFieldPrepender())
//                .addLast(new ProtobufEncoder())
                .addLast(new NettyClientHandler(testNettyClient));
    }
}

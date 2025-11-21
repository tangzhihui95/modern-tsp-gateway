package com.mcarcloud.tsp.dataservice.forward;

import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.forward.netty.client.NettyClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class AutoStartRunner implements ApplicationRunner {

    @Resource
    DataForwardService dataForwardService;

    @Resource
    NettyClient nettyClient;

    @Override
    public void run(ApplicationArguments args) {
        dataForwardService.setLastLoginKey(DataUtil.getLastLoginKey());
        log.info("Init lastLoginKey={}", dataForwardService.getLastLoginKey());

        if (nettyClient.isAutoConnect()) {
            log.info("自动建立TCP连接");
            dataForwardService.asyncConnectOrLoginPlatform(nettyClient.isAutoLogin());
        }
        dataForwardService.dataForward();
    }
}

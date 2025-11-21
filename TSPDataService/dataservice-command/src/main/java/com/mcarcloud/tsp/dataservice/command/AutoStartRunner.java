package com.mcarcloud.tsp.dataservice.command;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class AutoStartRunner implements ApplicationRunner {

    @Resource
    CommandService commandService;

    @Override
    public void run(ApplicationArguments args) {
        commandService.handleCommandFeedbackService();
    }
}

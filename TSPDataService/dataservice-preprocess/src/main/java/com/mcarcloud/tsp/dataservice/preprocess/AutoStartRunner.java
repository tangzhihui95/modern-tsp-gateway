package com.mcarcloud.tsp.dataservice.preprocess;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class AutoStartRunner implements ApplicationRunner {

    @Resource
    private ThreadPoolTaskExecutor dataPreprocessExecutor;

    @Resource
    private DataPreprocessService dataPreprocessService;

    @Override
    public void run(ApplicationArguments args) {
        dataPreprocessService.dataPreprocess(-1);

        Status.getInstance().setMaxPoolSize(dataPreprocessExecutor.getMaxPoolSize());
    }
}

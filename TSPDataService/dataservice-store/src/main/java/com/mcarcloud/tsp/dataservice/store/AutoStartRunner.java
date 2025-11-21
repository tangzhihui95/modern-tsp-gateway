package com.mcarcloud.tsp.dataservice.store;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class AutoStartRunner implements ApplicationRunner {

    @Resource
    DataStoreService dataStoreService;

    @Override
    public void run(ApplicationArguments args) {
        dataStoreService.dataStore(-1);
    }
}

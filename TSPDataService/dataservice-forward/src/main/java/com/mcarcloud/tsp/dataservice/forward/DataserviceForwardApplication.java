package com.mcarcloud.tsp.dataservice.forward;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DataserviceForwardApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataserviceForwardApplication.class, args);
    }

}

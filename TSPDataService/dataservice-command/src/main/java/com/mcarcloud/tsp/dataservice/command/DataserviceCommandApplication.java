package com.mcarcloud.tsp.dataservice.command;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan({"com.mcarcloud.tsp.dataservice.data.customcodec", "com.mcarcloud.tsp.dataservice.command.mapper"})
public class DataserviceCommandApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataserviceCommandApplication.class, args);
    }

}

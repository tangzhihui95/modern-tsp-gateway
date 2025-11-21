package com.mcarcloud.tsp.dataservice.store;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan({"com.mcarcloud.tsp.dataservice.data.customcodec", "com.mcarcloud.tsp.dataservice.store.mapper"})
public class DataserviceStoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataserviceStoreApplication.class, args);
    }

}

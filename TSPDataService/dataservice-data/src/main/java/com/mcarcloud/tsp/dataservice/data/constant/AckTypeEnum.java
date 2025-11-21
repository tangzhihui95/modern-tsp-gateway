package com.mcarcloud.tsp.dataservice.data.constant;

public interface AckTypeEnum {
    int SUCCESS = 0x01;
    int ERROR = 0x02;
    int VIN_REPEAT = 0x03;
    int COMMAND = 0xFE;
}

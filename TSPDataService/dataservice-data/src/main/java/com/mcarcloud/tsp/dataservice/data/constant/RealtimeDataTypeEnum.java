package com.mcarcloud.tsp.dataservice.data.constant;

/**
 * 增加实时数据类型时，应同步增加DataPacket.parseToObject、DataPacket.parseToDO、DataStoreService.dataStore、dataForwardService.dataForward对新类型的处理代码
 */
public interface RealtimeDataTypeEnum {
    int INTEGRATE = 0x01;
    int DRIVE_MOTOR = 0x02;


    int GPS = 0x05;
    int EXTREME = 0x06;
    int ALERT = 0x07;
    int ESS = 0x08;
    int ESS_TEMPERATURE = 0x09;
}

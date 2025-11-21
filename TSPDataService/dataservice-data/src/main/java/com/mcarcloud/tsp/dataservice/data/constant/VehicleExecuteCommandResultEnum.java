package com.mcarcloud.tsp.dataservice.data.constant;

public interface VehicleExecuteCommandResultEnum {
    int RECEIVED_COMMAND = 0x00;
    int EXECUTE_SUCCESS = 0x01;
    int EXECUTE_FAILED = 0x02;
    int COMMAND_FORMAT_ERROR = 0x03;
    int COMMAND_NOT_SUPPORT = 0x04;
    int VEHICLE_STATE_NOT_ALLOW = 0x05;
    int AUTHENTICATION_FAILED = 0x06;
}

package com.mcarcloud.tsp.dataservice.data.constant;

/**
 * 增加数据包类型时，应同步增加DataPacket.parseToObject、DataPacket.parseToDO、DataStoreService.dataStore、dataForwardService.dataForward对新类型的处理代码
 */
public interface DataTypeEnum {
    /**
     * preprocess模块返回ACK
     */
    int LOGIN = 0x01;

    /**
     * preprocess模块返回ACK
     */
    int REAL_TIME_DATA = 0x02;

    /**
     * preprocess模块返回ACK
     */
    int HISTORICAL_DATA = 0x03;

    /**
     * preprocess模块返回ACK
     */
    int LOGOUT = 0x04;

    /**
     * 国家平台返回ACK
     */
    int PLATFORM_LOGIN = 0x05;

    /**
     * 国家平台返回ACK
     */
    int PLATFORM_LOGOUT = 0x06;

    /**
     * preprocess模块返回ACK
     */
    int HEARTBEAT = 0x07;

    /**
     * 终端校时
     */
    int TIMING = 0x08;

    /**
     * 移动报警信息上报，preprocess模块返回ACK
     */
//    int MOVING_ALERT_DATA = 0xC0;

    /**
     * 云向车发命令，vc_command模块返回ACK
     */
//    int COMMAND = 0xD2;

    /**
     * 车向云反馈命令执行结果，vc_command模块返回ACK
     */
//    int VEHICLE_EXECUTE_COMMAND_FEEDBACK = 0xE2;

    /**
     * 车向云反馈查询TBOX参数结果，vc_command模块返回ACK
     */
//    int TBOX_SETTINGS_FEEDBACK = 0x80;

    /**
     * 车向云反馈设置TBOX参数结果，vc_command模块返回ACK
     */
//    int SET_TBOX_SETTINGS_FEEDBACK = 0x81;

    /**
     * 云向车发升级指令，ota_command模块返回ACK
     */
//    int OTA_COMMAND = 0xD3;

    /**
     * 车向云反馈升级状态，ota_command模块返回ACK
     */
//    int OTA_FEEDBACK = 0xE3;

    /**
     * 车辆EMMC信息上报，vc_command模块返回ACK
     */
//    int EMMC = 0xFD;

    /**
     * 车辆查询VIN，vc_command模块返回ACK
     */
//    int QUERY_VIN = 0xFE;
}

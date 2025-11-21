package com.mcarcloud.tsp.dataservice.preprocess.util;

/**
 * 不同的车辆与云端传输协议需实现这个接口使得云端可以向车辆发送数据
 */
public interface VehicleDataTransferInterface {
    void sendToVehicle(final byte[] payload);
}

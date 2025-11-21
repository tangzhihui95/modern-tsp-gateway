package com.mcarcloud.tsp.dataservice.data.pojo.dto;

import com.mcarcloud.tsp.dataservice.data.util.DataUtil;

import java.time.LocalDateTime;

public class AckQueryVehicleVinDTO {
    /**
     * 0-5
     */
    private LocalDateTime dateTime;
    /**
     * 6-20
     */
    private String imei;
    /**
     * 21-37
     */
    private String vin;

    public AckQueryVehicleVinDTO(LocalDateTime dateTime, String imei, String vin) {
        this.dateTime = dateTime;
        this.imei = imei;
        this.vin = vin;
    }

    public byte[] toData() {
        byte data[] = new byte[38];
        byte[] dateBytes = DataUtil.dateToBytes(dateTime);
        byte[] imeiBytes = imei.getBytes();
        byte[] vinBytes = vin.getBytes();

        System.arraycopy(dateBytes, 0, data, 0, dateBytes.length);
        System.arraycopy(imeiBytes, 0, data, dateBytes.length, imeiBytes.length);
        System.arraycopy(vinBytes, 0, data, dateBytes.length + imeiBytes.length, vinBytes.length);

        return data;
    }
}

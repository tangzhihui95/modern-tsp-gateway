package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleBasicDataDO implements Serializable {
//    @TableField(exist = false)
    private static final long serialVersionUID = 6578316401132340931L;

//    @TableField(exist = false)
    public static final int DATA_LENGTH = 21;

    /**
     * 主键
     */
//    @TableId(value = "id")
    private Long id;

    /**
     * VIN，应符合GB16735的规定(byte[17])
     */
//    @TableId(value = "vin")
    private String vin;

    /**
     * IMEI号(byte[15])
     */
//    @TableId(value = "imei")
    private String imei;

}
package com.mcarcloud.tsp.dataservice.data.pojo.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * vehicle_gps
 *
 * @TableName vehicle_gps
 */
@TableName(value = "vehicle_gps")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleGpsDO extends BaseDO {
    /**
     * gps坐标类型;（0-3bit:
     * 0bit: 0,有效定位；1,无效定位（当数据通信正常，而不能获取定位信息时，发送最后一次有效定位信息，并将定位状态置为无效。）
     * 1bit: 0,北纬；1,南纬。
     * 2bit: 0,东经；1,西经。)
     * (4-7bit:
     * 0x0：wgs84（GPS标准坐标）；
     * 0x1：gcj02（火星坐标，即高德地图、腾讯地图和MapABC等地图使用的坐标；）；
     * 0x2：bd09ll（百度地图采用的经纬度坐标）；
     * 0x3：bd09mc（百度地图采用的墨卡托平面坐标））
     */
    protected Integer gpsType;

    /**
     * 经度,以度为单位的纬度值乘以 10 的 6 次方，精确到百万分之一度。
     */
    protected Integer longitude;

    /**
     * 纬度,以度为单位的纬度值乘以 10 的 6 次方，精确到百万分之一度。
     */
    protected Integer latitude;
}
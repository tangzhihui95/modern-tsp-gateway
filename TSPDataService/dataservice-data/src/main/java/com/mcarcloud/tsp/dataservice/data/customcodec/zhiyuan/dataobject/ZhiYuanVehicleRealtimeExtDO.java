package com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.BaseDO;
import lombok.*;

/**
 * 智源车辆实时信息自定义数据（0x80）
 */
@TableName(value = "vehicle_zhiyuan_realtime_ext")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ZhiYuanVehicleRealtimeExtDO extends BaseDO {

    /** 数据长度;（WORD） */
    private Integer dataLength ;

    /** 方向;（WORD；有效值0-359，正北为0，顺时针，精度1，0xfffe表示异常，0xffff表示无效） */
    private Integer direction ;

    /** 坡度;（WORD；有效值0-60，偏移量30，精度1，0xfffe表示异常，0xffff表示无效） */
    private Integer gradient ;

    /** 车辆本次运行实际放电能量累计;（WORD；有效值0-9999，精度0.1kWh，0xfffe表示异常，0xffff表示无效） */
    private Integer dischargeEnergy ;

    /** 车辆本次运行实际回馈能量累计;（WORD；有效值0-9999，精度0.1kWh，0xfffe表示异常，0xffff表示无效） */
    private Integer feedbackEnergy ;
}

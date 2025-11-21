package com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.BaseDO;
import lombok.*;

/**
 * 智源TBox设置数据
 */
@TableName(value = "vehicle_zhiyuan_tbox_settings")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ZhiYuanVehicleTboxSettingsDO extends BaseDO {
    /** 车载终端本地存储时间周期 */
    private Integer storeCycle ;
    /** 正常时，信息上报时间周期 */
    private Integer sendInterval ;
    /** 出现报警时，信息上报时间周期 */
    private Integer sendIntervalDuringAlarm ;
    /** 远程服务与管理平台域名长度m */
    private Integer serverPlatformDomainNameLength ;
    /** 远程服务与管理平台域名 */
    private String serverPlatformDomainName ;
    /** 远程服务与管理平台端口 */
    private Integer serverPlatformPort ;
    /** 硬件版本 */
    private String hardwareVersion ;
    /** 固件版本 */
    private String firmwareVersion ;
    /** 车载终端心跳发送周期 */
    private Integer heartbeatInterval ;
    /** 终端应答超时时间 */
    private Integer responseTimeout ;
    /** 平台应答超时时间 */
    private Integer serverResponseTimeout ;
    /** 连续三次登入失败后，到下一次登入的间隔时间 */
    private Integer loginIntervalAfterFailure ;
    /** 公共平台域名长度n */
    private Integer nationalPlatformDomainNameLength ;
    /** 公共平台域名 */
    private String nationalPlatformDomainName ;
    /** 公共平台端口 */
    private Integer nationalPlatformPort ;
    /** 是否处于抽样监测中 */
    private Integer whetherSamplingMonitoring ;
    /** http服务器域名或ip长度n */
    private Integer httpServerDomainNameLength ;
    /** http域名或ip */
    private String httpServerDomainName ;
    /** http端口号 */
    private Integer httpServerPort ;
    /** 设备注册接口连接地址长度m */
    private Integer deviceRegisteredAddressLength ;
    /** 设备注册接口连接地址 */
    private String deviceRegisteredAddress ;
    /** 车载储能装置类型 */
    private Integer energyStorageEquipmentType ;
    /** 冷却类型 */
    private Integer coolingType ;
}

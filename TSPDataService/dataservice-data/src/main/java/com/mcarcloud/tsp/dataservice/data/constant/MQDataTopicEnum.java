package com.mcarcloud.tsp.dataservice.data.constant;

public interface MQDataTopicEnum {
    /**
     * 车辆上传数据
     */
    String MD12_UpstreamData = "MD12_UpstreamData";

    /**
     * 平台补发数据
     */
    String MD12_ReissueData = "MD12_ReissueData";

    /**
     * ACK等数据
     */
    String MD12_DownstreamData = "MD12_DownstreamData";

    /**
     * 下发车辆命令数据
     */
    String MD12_Command_DownstreamData = "MD12_Command_DownstreamData";

    /**
     * 车辆上传OTA数据
     */
    String MD12_OTA_UpstreamData = "MD12_OTA_UpstreamData";

    /**
     * 云端下发OTA数据
     */
    String MD12_OTA_DownstreamData = "MD12_OTA_DownstreamData";

    /**
     * 代理转发车辆上传OTA数据给Web后端
     */
    String MD12_OTA_UpstreamData_To_Web = "MD12_OTA_UpstreamData_To_Web";

    /**
     * Web后端下发OTA数据给代理
     */
    String MD12_OTA_DownstreamData_From_Web = "MD12_OTA_DownstreamData_From_Web";


    String DATA_TOPIC_UNKNOW = "UNKNOW";
}

package com.mcarcloud.tsp.dataservice.data.constant;

import java.util.regex.Pattern;

public enum DataTopicEnum {
    MD12_VIN_UpstreamData("MD12/VIN/UpstreamData"),
    MD12_VIN_DownstreamData("MD12/VIN/DownstreamData"),
    MD12_IMEI_UpstreamData("MD12/IMEI/UpstreamData"),
    MD12_IMEI_DownstreamData("MD12/IMEI/DownstreamData"),

    DATA_TOPIC_UNKNOW("UNKNOW");

    private String topicString;

    DataTopicEnum(String topicString) {
        this.topicString = topicString;
    }

    public String getTopicString() {
        return topicString;
    }

    static Pattern MD12_VIN_UpstreamData_Pattern = Pattern.compile("^MD12/(VIN|\\w{17}+)/UpstreamData$");
    static Pattern MD12_VIN_DownstreamData_Pattern = Pattern.compile("^MD12/(VIN|\\w{17}+)/DownstreamData$");
    static Pattern MD12_IMEI_UpstreamData_Pattern = Pattern.compile("^MD12/(IMEI|\\w{15}+)/UpstreamData$");
    static Pattern MD12_IMEI_DownstreamData_Pattern = Pattern.compile("^MD12/(IMEI|\\w{15}+)/DownstreamData$");

    public static DataTopicEnum topicToEnum(String topic) {
        if (topic == null || topic.isEmpty()) {
            return DATA_TOPIC_UNKNOW;
        }

        if (topic.equals(MD12_VIN_UpstreamData.getTopicString())) {
            return MD12_VIN_UpstreamData;
        } else if (topic.equals(MD12_VIN_DownstreamData.getTopicString())) {
            return MD12_VIN_DownstreamData;
        } else if (topic.equals(MD12_IMEI_UpstreamData.getTopicString())) {
            return MD12_IMEI_UpstreamData;
        } else if (topic.equals(MD12_IMEI_DownstreamData.getTopicString())) {
            return MD12_IMEI_DownstreamData;
        }

        if (MD12_VIN_UpstreamData_Pattern.matcher(topic).find()) {
            return MD12_VIN_UpstreamData;
        } else if (MD12_VIN_DownstreamData_Pattern.matcher(topic).find()) {
            return MD12_VIN_DownstreamData;
        } else if (MD12_IMEI_UpstreamData_Pattern.matcher(topic).find()) {
            return MD12_IMEI_UpstreamData;
        } else if (MD12_IMEI_DownstreamData_Pattern.matcher(topic).find()) {
            return MD12_IMEI_DownstreamData;
        } else {
            return DATA_TOPIC_UNKNOW;
        }
    }
}

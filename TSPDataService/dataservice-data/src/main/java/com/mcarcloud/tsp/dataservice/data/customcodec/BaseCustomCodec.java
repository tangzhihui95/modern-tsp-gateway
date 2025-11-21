package com.mcarcloud.tsp.dataservice.data.customcodec;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 自定义数据编解码器
 */
@Getter
public abstract class BaseCustomCodec {
    public abstract CustomObjectWrapper decode(byte[] data, int offset, String vin, Integer dataType, Integer ackType, LocalDateTime collectTime);
}

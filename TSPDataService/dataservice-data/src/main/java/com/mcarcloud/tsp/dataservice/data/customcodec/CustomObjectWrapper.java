package com.mcarcloud.tsp.dataservice.data.customcodec;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.BaseDO;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 自定义数据包装
 */
@Getter
@AllArgsConstructor
public class CustomObjectWrapper {
    private int dataCategory;

    private String vin;
    private Integer dataType;
    private Integer ackType;
    private LocalDateTime collectTime;

    private byte[] encodedData;

    private BaseDO decodedObjectDO;

    private Object decodedObject;

    private IService service;

    private CustomObjectWrapper() {

    }
}

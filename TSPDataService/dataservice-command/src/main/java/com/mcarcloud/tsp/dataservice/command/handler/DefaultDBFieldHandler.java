package com.mcarcloud.tsp.dataservice.command.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dataobject.BaseDO;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

@Component
public class DefaultDBFieldHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        if (Objects.nonNull(metaObject) && metaObject.getOriginalObject() instanceof BaseDO) {
            BaseDO baseDO = (BaseDO) metaObject.getOriginalObject();

            LocalDateTime current = DataUtil.now();
            // 创建时间为空，则以当前时间为插入时间
            if (Objects.isNull(baseDO.getCreateTime())) {
                baseDO.setCreateTime(current);
            }
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        if (Objects.nonNull(metaObject) && metaObject.getOriginalObject() instanceof BaseDO) {
            BaseDO baseDO = (BaseDO) metaObject.getOriginalObject();

            LocalDateTime current = DataUtil.now();
            // 更新更新时间为当前时间
            baseDO.setUpdateTime(current);
        }
    }
}

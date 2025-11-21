package com.mcarcloud.tsp.dataservice.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleAlertDO;
import com.mcarcloud.tsp.dataservice.store.service.VehicleAlertService;
import com.mcarcloud.tsp.dataservice.store.mapper.VehicleAlertMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
* @author kelly
* @description 针对表【vehicle_alert(vehicle_alert;报警数据)】的数据库操作Service实现
* @createDate 2022-06-23 12:30:39
*/
@Service
public class VehicleAlertServiceImpl extends ServiceImpl<VehicleAlertMapper, VehicleAlertDO>
    implements VehicleAlertService{

    @Override
    public boolean saveBatch(Collection<VehicleAlertDO> entityList) {
        try {
            return super.saveBatch(entityList);
        } catch (Exception e) {
            return false;
        }
    }
}





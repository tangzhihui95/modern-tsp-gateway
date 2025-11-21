package com.mcarcloud.tsp.dataservice.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleGpsDO;
import com.mcarcloud.tsp.dataservice.store.service.VehicleGpsService;
import com.mcarcloud.tsp.dataservice.store.mapper.VehicleGpsMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
* @author kelly
* @description 针对表【vehicle_gps(vehicle_gps)】的数据库操作Service实现
* @createDate 2022-06-18 13:30:59
*/
@Service
public class VehicleGpsServiceImpl extends ServiceImpl<VehicleGpsMapper, VehicleGpsDO>
    implements VehicleGpsService{

    @Override
    public boolean saveBatch(Collection<VehicleGpsDO> entityList) {
        try {
            return super.saveBatch(entityList);
        } catch (Exception e) {
            return false;
        }
    }
}





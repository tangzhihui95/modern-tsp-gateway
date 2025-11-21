package com.mcarcloud.tsp.dataservice.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleIntegrateDO;
import com.mcarcloud.tsp.dataservice.store.service.VehicleIntegrateService;
import com.mcarcloud.tsp.dataservice.store.mapper.VehicleIntegrateMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
* @author kelly
* @description 针对表【vehicle_integrate(vehicle_integrate;整车数据)】的数据库操作Service实现
* @createDate 2022-06-23 12:30:39
*/
@Service
public class VehicleIntegrateServiceImpl extends ServiceImpl<VehicleIntegrateMapper, VehicleIntegrateDO>
    implements VehicleIntegrateService{

    @Override
    public boolean saveBatch(Collection<VehicleIntegrateDO> entityList) {
        try {
            return super.saveBatch(entityList);
        } catch (Exception e) {
            return false;
        }
    }
}





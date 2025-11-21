package com.mcarcloud.tsp.dataservice.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleEssTemperatureDO;
import com.mcarcloud.tsp.dataservice.store.service.VehicleEssTemperatureService;
import com.mcarcloud.tsp.dataservice.store.mapper.VehicleEssTemperatureMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
* @author kelly
* @description 针对表【vehicle_ess_temperature(vehicle_ess_temperature;可充电储能装置温度数据)】的数据库操作Service实现
* @createDate 2022-06-23 12:30:39
*/
@Service
public class VehicleEssTemperatureServiceImpl extends ServiceImpl<VehicleEssTemperatureMapper, VehicleEssTemperatureDO>
    implements VehicleEssTemperatureService{

    @Override
    public boolean saveBatch(Collection<VehicleEssTemperatureDO> entityList) {
        try {
            return super.saveBatch(entityList);
        } catch (Exception e) {
            return false;
        }
    }
}





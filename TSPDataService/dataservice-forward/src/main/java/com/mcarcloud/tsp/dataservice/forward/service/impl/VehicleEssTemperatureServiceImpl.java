package com.mcarcloud.tsp.dataservice.forward.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.forward.mapper.VehicleEssTemperatureMapper;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleEssTemperatureDO;
import com.mcarcloud.tsp.dataservice.forward.service.VehicleEssTemperatureService;
import org.springframework.stereotype.Service;

/**
* @author kelly
* @description 针对表【vehicle_ess_temperature(vehicle_ess_temperature;可充电储能装置温度数据)】的数据库操作Service实现
* @createDate 2022-06-23 12:30:39
*/
@Service
public class VehicleEssTemperatureServiceImpl extends ServiceImpl<VehicleEssTemperatureMapper, VehicleEssTemperatureDO>
    implements VehicleEssTemperatureService{

}





package com.mcarcloud.tsp.dataservice.forward.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.forward.mapper.VehicleEssMapper;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleEssDO;
import com.mcarcloud.tsp.dataservice.forward.service.VehicleEssService;
import org.springframework.stereotype.Service;

/**
* @author kelly
* @description 针对表【vehicle_ess(vehicle_ess;可充电储能装置电压数)】的数据库操作Service实现
* @createDate 2022-06-23 12:30:39
*/
@Service
public class VehicleEssServiceImpl extends ServiceImpl<VehicleEssMapper, VehicleEssDO>
    implements VehicleEssService {

}





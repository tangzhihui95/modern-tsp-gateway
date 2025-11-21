package com.mcarcloud.tsp.dataservice.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleEssDO;
import com.mcarcloud.tsp.dataservice.store.service.VehicleEssService;
import com.mcarcloud.tsp.dataservice.store.mapper.VehicleEssMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
* @author kelly
* @description 针对表【vehicle_ess(vehicle_ess;可充电储能装置电压数)】的数据库操作Service实现
* @createDate 2022-06-23 12:30:39
*/
@Service
public class VehicleEssServiceImpl extends ServiceImpl<VehicleEssMapper, VehicleEssDO>
    implements VehicleEssService{

    @Override
    public boolean saveBatch(Collection<VehicleEssDO> entityList) {
        try {
            return super.saveBatch(entityList);
        } catch (Exception e) {
            return false;
        }
    }
}





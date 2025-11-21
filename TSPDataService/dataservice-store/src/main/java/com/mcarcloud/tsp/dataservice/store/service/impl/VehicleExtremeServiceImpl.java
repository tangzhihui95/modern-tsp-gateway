package com.mcarcloud.tsp.dataservice.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleExtremeDO;
import com.mcarcloud.tsp.dataservice.store.service.VehicleExtremeService;
import com.mcarcloud.tsp.dataservice.store.mapper.VehicleExtremeMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
* @author kelly
* @description 针对表【vehicle_extreme(vehicle_extreme;极值数据)】的数据库操作Service实现
* @createDate 2022-06-23 12:30:39
*/
@Service
public class VehicleExtremeServiceImpl extends ServiceImpl<VehicleExtremeMapper, VehicleExtremeDO>
    implements VehicleExtremeService{

    @Override
    public boolean saveBatch(Collection<VehicleExtremeDO> entityList) {
        try {
            return super.saveBatch(entityList);
        } catch (Exception e) {
            return false;
        }
    }
}





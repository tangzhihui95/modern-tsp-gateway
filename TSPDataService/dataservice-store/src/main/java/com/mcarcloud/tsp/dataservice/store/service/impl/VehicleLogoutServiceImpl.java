package com.mcarcloud.tsp.dataservice.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleLogoutDO;
import com.mcarcloud.tsp.dataservice.store.service.VehicleLogoutService;
import com.mcarcloud.tsp.dataservice.store.mapper.VehicleLogoutMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
* @author kelly
* @description 针对表【vehicle_logout(vehicle_logout)】的数据库操作Service实现
* @createDate 2022-06-18 13:30:59
*/
@Service
public class VehicleLogoutServiceImpl extends ServiceImpl<VehicleLogoutMapper, VehicleLogoutDO>
    implements VehicleLogoutService{

    @Override
    public boolean saveBatch(Collection<VehicleLogoutDO> entityList) {
        try {
            return super.saveBatch(entityList);
        } catch (Exception e) {
            return false;
        }
    }
}





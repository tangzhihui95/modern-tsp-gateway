package com.mcarcloud.tsp.dataservice.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleLoginDO;
import com.mcarcloud.tsp.dataservice.store.service.VehicleLoginService;
import com.mcarcloud.tsp.dataservice.store.mapper.VehicleLoginMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
* @author kelly
* @description 针对表【vehicle_login(vehicle_login)】的数据库操作Service实现
* @createDate 2022-06-18 13:30:59
*/
@Service
public class VehicleLoginServiceImpl extends ServiceImpl<VehicleLoginMapper, VehicleLoginDO>
    implements VehicleLoginService{

    @Override
    public boolean saveBatch(Collection<VehicleLoginDO> entityList) {
        try {
            return super.saveBatch(entityList);
        } catch (Exception e) {
            return false;
        }
    }
}





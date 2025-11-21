package com.mcarcloud.tsp.dataservice.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleDriveMotorDO;
import com.mcarcloud.tsp.dataservice.store.service.VehicleDriveMotorService;
import com.mcarcloud.tsp.dataservice.store.mapper.VehicleDriveMotorMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
* @author kelly
* @description 针对表【vehicle_drive_motor(vehicle_drive_motor;驱动电机数据)】的数据库操作Service实现
* @createDate 2022-06-23 12:30:39
*/
@Service
public class VehicleDriveMotorServiceImpl extends ServiceImpl<VehicleDriveMotorMapper, VehicleDriveMotorDO>
    implements VehicleDriveMotorService{

    @Override
    public boolean saveBatch(Collection<VehicleDriveMotorDO> entityList) {
        try {
            return super.saveBatch(entityList);
        } catch (Exception e) {
            return false;
        }
    }
}





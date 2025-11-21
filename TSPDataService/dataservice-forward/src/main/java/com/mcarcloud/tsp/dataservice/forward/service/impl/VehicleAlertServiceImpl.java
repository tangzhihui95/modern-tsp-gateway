package com.mcarcloud.tsp.dataservice.forward.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.forward.mapper.VehicleAlertMapper;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleAlertDO;
import com.mcarcloud.tsp.dataservice.forward.service.VehicleAlertService;
import org.springframework.stereotype.Service;

/**
* @author kelly
* @description 针对表【vehicle_alert(vehicle_alert;报警数据)】的数据库操作Service实现
* @createDate 2022-06-23 12:30:39
*/
@Service
public class VehicleAlertServiceImpl extends ServiceImpl<VehicleAlertMapper, VehicleAlertDO>
    implements VehicleAlertService {

}





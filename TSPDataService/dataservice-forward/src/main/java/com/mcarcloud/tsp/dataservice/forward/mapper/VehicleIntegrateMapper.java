package com.mcarcloud.tsp.dataservice.forward.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleIntegrateDO;
import org.apache.ibatis.annotations.Mapper;

/**
* @author kelly
* @description 针对表【vehicle_integrate(vehicle_integrate;整车数据)】的数据库操作Mapper
* @createDate 2022-06-23 12:30:39
* @Entity com.mcarcloud.tsp.dataservice.store.datastore.pojo.VehicleIntegrate
*/
@Mapper
public interface VehicleIntegrateMapper extends BaseMapper<VehicleIntegrateDO> {

}





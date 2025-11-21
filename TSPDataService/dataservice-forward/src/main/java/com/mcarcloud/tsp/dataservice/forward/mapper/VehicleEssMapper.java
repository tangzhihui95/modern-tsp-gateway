package com.mcarcloud.tsp.dataservice.forward.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleEssDO;
import org.apache.ibatis.annotations.Mapper;

/**
* @author kelly
* @description 针对表【vehicle_ess(vehicle_ess;可充电储能装置电压数)】的数据库操作Mapper
* @createDate 2022-06-23 12:30:39
* @Entity com.mcarcloud.tsp.dataservice.store.datastore.pojo.VehicleEss
*/
@Mapper
public interface VehicleEssMapper extends BaseMapper<VehicleEssDO> {

}





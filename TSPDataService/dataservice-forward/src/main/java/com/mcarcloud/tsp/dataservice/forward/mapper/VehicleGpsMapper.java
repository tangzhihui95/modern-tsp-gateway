package com.mcarcloud.tsp.dataservice.forward.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleGpsDO;
import org.apache.ibatis.annotations.Mapper;

/**
* @author kelly
* @description 针对表【vehicle_gps(vehicle_gps)】的数据库操作Mapper
* @createDate 2022-06-18 13:30:59
* @Entity com.mcarcloud.tsp.dataservice.store.handledata.pojo.VehicleGps
*/
@Mapper
public interface VehicleGpsMapper extends BaseMapper<VehicleGpsDO> {

}





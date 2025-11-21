package com.mcarcloud.tsp.dataservice.forward.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.VehicleBasicDataDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface VehicleBasicDataMapper extends BaseMapper<VehicleBasicDataDO> {
//    @Select(value = {
//            "select id,vin,sim from tsp_vehicle where is_delete = 0 and sim = ${sim}"
//    })
//    VehicleBasicDataDO getByIMEI(@Param("sim") String sim);

    @Select({"SELECT e.id,e.imei,v.vin FROM tsp_equipment e " +
            "LEFT JOIN tsp_vehicle v ON e.id = v.tsp_equipment_id " +
            "WHERE e.imei = '${imei}';"})
    VehicleBasicDataDO getByIMEI(@Param("imei") String imei);
}
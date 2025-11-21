package com.mcarcloud.tsp.dataservice.command.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface VehicleBasicDataMapper extends BaseMapper<Object> {
//    @Select(value = {
//            "select id,vin,sim from tsp_vehicle where is_delete = 0 and sim = ${sim}"
//    })
//    VehicleBasicDataDO getByIMEI(@Param("sim") String sim);

    @Select({"SELECT v.vin FROM tsp_equipment e " +
            "LEFT JOIN tsp_vehicle v ON e.id = v.tsp_equipment_id " +
            "WHERE e.imei = '${imei}';"})
    String getByIMEI(@Param("imei") String imei);
}
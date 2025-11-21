package com.mcarcloud.tsp.dataservice.command.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dataobject.VehicleCommandDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author kelly
 * @description 针对表【vehicle_command(vehicle_command)】的数据库操作Mapper
 * @createDate 2023-02-23 19:34:59
 */
@Mapper
public interface VehicleCommandMapper extends BaseMapper<VehicleCommandDO> {

}





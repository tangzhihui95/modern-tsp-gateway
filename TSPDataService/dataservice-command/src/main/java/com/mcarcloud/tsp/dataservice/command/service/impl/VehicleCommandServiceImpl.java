package com.mcarcloud.tsp.dataservice.command.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mcarcloud.tsp.dataservice.command.CommandService;
import com.mcarcloud.tsp.dataservice.command.mapper.VehicleCommandMapper;
import com.mcarcloud.tsp.dataservice.command.service.VehicleCommandService;
import com.mcarcloud.tsp.dataservice.command.util.RedisUtil;
import com.mcarcloud.tsp.dataservice.data.pojo.command.VehicleCommand;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dataobject.VehicleCommandDO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author kelly
 * @description 针对表【vehicle_command(vehicle_command)】的数据库操作Service
 * @createDate 2023-02-23 19:34:59
 */
@Service
public class VehicleCommandServiceImpl extends ServiceImpl<VehicleCommandMapper, VehicleCommandDO>
        implements VehicleCommandService {
    private final static String VEHICLE_COMMAND_KEY_PREFIX = "VehicleCommand";

    @Resource
    RedisUtil redisUtil;

    private Map<String, VehicleCommand> vehicleCommandMap = new HashMap<>();

    public void writeVehicleCommandToCache(String vin, VehicleCommand vehicleCommand) {
        redisUtil.writeToCache(VEHICLE_COMMAND_KEY_PREFIX + ":" + vin, "VehicleCommand", vehicleCommand);
    }

    public void deleteVehicleCommandFromCache(String vin) {
        redisUtil.deleteCacheByKey(VEHICLE_COMMAND_KEY_PREFIX + ":" + vin);
    }

    public void putToVehicleCommandMap(String vin, VehicleCommand vehicleCommand) {
        vehicleCommandMap.put(vin, vehicleCommand);
    }

    public void removeVehicleCommandFromMap(String vin) {
        vehicleCommandMap.remove(vin);
    }

    public VehicleCommand getVehicleCommand(String vin) {
        return vehicleCommandMap.get(vin);
    }

    @Override
    public void writeVehicleTboxSettingsToCache(String vin, Object obj) {
        redisUtil.writeToCache(VEHICLE_COMMAND_KEY_PREFIX + ":" + vin, "ZhiYuanVehicleTboxSettings", obj);
    }
}





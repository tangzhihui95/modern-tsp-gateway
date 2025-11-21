package com.mcarcloud.tsp.dataservice.command.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mcarcloud.tsp.dataservice.data.pojo.command.VehicleCommand;
import com.mcarcloud.tsp.dataservice.data.pojo.command.dataobject.VehicleCommandDO;

/**
 * @author kelly
 * @description 针对表【vehicle_command(vehicle_command)】的数据库操作Service
 * @createDate 2023-02-23 19:34:59
 */
public interface VehicleCommandService extends IService<VehicleCommandDO> {

    void writeVehicleCommandToCache(String vin, VehicleCommand vehicleCommand);

    void deleteVehicleCommandFromCache(String vin);

    void putToVehicleCommandMap(String vin, VehicleCommand vehicleCommand);

    void removeVehicleCommandFromMap(String vin);

    VehicleCommand getVehicleCommand(String vin);

    void writeVehicleTboxSettingsToCache(String vin, Object obj);
}

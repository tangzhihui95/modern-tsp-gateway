package com.mcarcloud.tsp.dataservice.preprocess.util;

import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.DataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class VehicleConnectedManager {
    private Map<String, VehicleConnectedStatus> vehicleConnectedStatusMap = new HashMap<>();

    @Data
    @EqualsAndHashCode
    @ToString(callSuper = true)
    @NoArgsConstructor
    public static class VehicleConnectedStatus implements Serializable {
        private static final long serialVersionUID = 6907902279807142240L;

        private String vin;
        private String transferProtocol;

        private LocalDateTime lastLoginServerTime;  //服务器收到车辆登入数据的时间，下同
        private LocalDateTime lastLogoutServerTime;
        private LocalDateTime lastReceivedDataServerTime;
        private LocalDateTime lastReceivedHeartbeatServerTime;

        public VehicleConnectedStatus(String vin, String transferProtocol) {
            this.vin = vin;
            this.transferProtocol = transferProtocol;
        }
    }

    public void updateVehicleConnectedStatus(DataPacket dataPacket, String topic, String transferProtocol) {
        String vin = dataPacket.getVin();
        int dataType = dataPacket.getDataType();
        VehicleConnectedStatus vehicleConnectedStatus = vehicleConnectedStatusMap.get(vin);

        if (vehicleConnectedStatus == null) {
            log.info("车辆（vin={}）开始传输数据，传输协议为：{}", vin, transferProtocol);
            vehicleConnectedStatus = new VehicleConnectedStatus(vin, transferProtocol);
        }

        //更新车辆使用的传输协议
        if (StringUtils.isNotEmpty(transferProtocol) &&
                !StringUtils.equals(transferProtocol, vehicleConnectedStatus.getTransferProtocol())) {
            log.warn("车辆（vin={}）传输协议由{}更改为：{}", vin, vehicleConnectedStatus.getTransferProtocol(), transferProtocol);
            vehicleConnectedStatus.setTransferProtocol(transferProtocol);
        }

        //更新时间
        LocalDateTime now = DataUtil.now();
        switch (dataType) {
            case DataTypeEnum.LOGIN:
                vehicleConnectedStatus.setLastLoginServerTime(now);
                break;
            case DataTypeEnum.LOGOUT:
                vehicleConnectedStatus.setLastLogoutServerTime(now);
                break;
            case DataTypeEnum.HEARTBEAT:
                vehicleConnectedStatus.setLastReceivedHeartbeatServerTime(now);
                break;
            default:
                break;
        }
        vehicleConnectedStatus.setLastReceivedDataServerTime(now);

        vehicleConnectedStatusMap.put(vin, vehicleConnectedStatus);

//        updateVehicleConnectedStatusInRedis(vehicleConnectedStatus);  //TODO:是否要定时将数据保存到Redis
    }

    @Nullable
    public String getVehicleUsedTransferProtocol(final String vin) {
        VehicleConnectedStatus vehicleConnectedStatus = vehicleConnectedStatusMap.get(vin);
        if (vehicleConnectedStatus != null) {
            return vehicleConnectedStatus.getTransferProtocol();
        } else {
            return null;
        }
    }
}

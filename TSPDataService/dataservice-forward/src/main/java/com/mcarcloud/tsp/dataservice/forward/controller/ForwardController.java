package com.mcarcloud.tsp.dataservice.forward.controller;

import com.mcarcloud.tsp.dataservice.forward.VehicleComplianceTesting;
import com.mcarcloud.tsp.dataservice.forward.netty.server.NettyServerHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/forward")
public class ForwardController {
    @Value("${tcp-server.port}")
    private Integer port;

    @CrossOrigin
    @GetMapping("/test/{vin}/{testItemIndex}")
    public String startTest(@PathVariable("vin") String vin, @PathVariable("testItemIndex") int testItemIndex) {
        if (testItemIndex < VehicleComplianceTesting.TESTING_ITEM_NAMES.length) {
            NettyServerHandler.vehicleComplianceTesting = new VehicleComplianceTesting(testItemIndex, vin);

            return "开始测试！vin=" + vin + ", 当前测试项目=" + VehicleComplianceTesting.TESTING_ITEM_NAMES[testItemIndex] + "，测试TCP端口号：" + port;
        } else {
            return "没有该测试项目";
        }
    }

    @GetMapping("/test/{vin}/{testItemIndex}/res")
    public VehicleComplianceTesting.VehicleComplianceTestingResult getTestRes(@PathVariable("vin") String vin, @PathVariable("testItemIndex") int testItemIndex) {
        if (StringUtils.equals(vin, NettyServerHandler.vehicleComplianceTesting.getVin())
                && testItemIndex == NettyServerHandler.vehicleComplianceTesting.getTestingItemIndex()) {
            return NettyServerHandler.vehicleComplianceTesting.getResult();
        } else {
            return null;
        }
    }

}

package com.mcarcloud.tsp.dataservice.store;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.mcarcloud.tsp.dataservice.data.DataPacket;
import com.mcarcloud.tsp.dataservice.data.constant.DataCategoryEnum;
import com.mcarcloud.tsp.dataservice.data.constant.DataTypeEnum;
import com.mcarcloud.tsp.dataservice.data.constant.MQDataTopicEnum;
import com.mcarcloud.tsp.dataservice.data.customcodec.BaseCustomCodec;
import com.mcarcloud.tsp.dataservice.data.customcodec.CustomObjectWrapper;
import com.mcarcloud.tsp.dataservice.data.customcodec.zhiyuan.ZhiYuanCustomCodec;
import com.mcarcloud.tsp.dataservice.data.pojo.*;
import com.mcarcloud.tsp.dataservice.data.pojo.dataobject.*;
import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import com.mcarcloud.tsp.dataservice.store.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DataStoreService {
    private final String VEHICLE_REALTIME_DATA_KEY_PREFIX = "VehicleRealtimeData";

    @Resource
    VehicleGpsService vehicleGpsService;

    @Resource
    VehicleLoginService vehicleLoginService;

    @Resource
    VehicleLogoutService vehicleLogoutService;

    @Resource
    VehicleIntegrateService vehicleIntegrateService;

    @Resource
    VehicleExtremeService vehicleExtremeService;

    @Resource
    VehicleAlertService vehicleAlertService;

    @Resource
    VehicleDriveMotorService vehicleDriveMotorService;

    @Resource
    VehicleEssService vehicleEssService;

    @Resource
    VehicleEssTemperatureService vehicleEssTemperatureService;

    @Resource
    RedisTemplate redisTemplate;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Value("${rocketmq.consumer.pull-loop-max-count}")
    private int pullLoopMaxCount;

    @Value("${my.data-store.retry_save_interval_when_exception_occured}")
    private long retrySaveIntervalWhenExceptionOccured;

    private ZhiYuanCustomCodec zhiYuanCustomCodec = new ZhiYuanCustomCodec();

    /**
     * @param blockingTimeout -1:持续延时等待，线程永不退出；>=0:延时等待，超过timeout时间未等到数据即结束该线程。
     */
    // 指定使用beanname为dataStoreExecutor的线程池
    @Async("dataStoreExecutor")
    public void dataStore(long blockingTimeout) {
        log.info("-------------------------------------DataStoreService start(blockingTimeout = {})-------------------------------------",
                blockingTimeout);

        init();

        Status.getInstance().activeThreadCountPlusOne();

        String topic;
        byte[] payload;
        List<MessageExt> messageExtList;
        MessageExt messageExt;
        Object obj;

        List<VehicleLoginDO> vehicleLoginDOList = new ArrayList<>();
        List<VehicleIntegrateDO> vehicleIntegrateDOList = new ArrayList<>();
        List<VehicleDriveMotorDO> vehicleDriveMotorDOList = new ArrayList<>();
        List<VehicleGpsDO> vehicleGpsDOList = new ArrayList<>();
        List<VehicleExtremeDO> vehicleExtremeDOList = new ArrayList<>();
        List<VehicleAlertDO> vehicleAlertDOList = new ArrayList<>();
        List<VehicleEssDO> vehicleEssDOList = new ArrayList<>();
        List<VehicleEssTemperatureDO> vehicleEssTemperatureDOList = new ArrayList<>();
        List<VehicleLogoutDO> vehicleLogoutDOList = new ArrayList<>();
        Map<String, List<CustomObjectWrapper>> vehicleCustomCodecDataMap = new HashMap<>();

        ObjectMapper objectMapper = JsonMapper.builder().findAndAddModules().build();

        while (true) {
            //1.拉取数据
            if (blockingTimeout < 0) {
                messageExtList = pullRealtimeMessages(500);  //从RocketMQ拉取数据（若拉取后未处理完程序被关闭则可能丢失数据或因位点未及时提交下次重复拉取相同数据）
                if (messageExtList == null || messageExtList.size() == 0) {
                    continue;  //未拉取到数据，继续拉取
                }
            } else {
                messageExtList = pullRealtimeMessages(blockingTimeout);  //从RocketMQ拉取数据（若拉取后未处理完程序被关闭则可能丢失数据或因位点未及时提交下次重复拉取相同数据）
                if (messageExtList == null || messageExtList.size() == 0) {
                    break;  //延时结束，未拉取到数据结束该线程
                }
            }

//            log.debug("开始处理数据包：size={}", messageExtList.size());
            //2.解析数据
            for (int i = 0; i < messageExtList.size(); i++) {
//                log.debug("i={}, 处理数据包：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));

                messageExt = messageExtList.get(i);
                topic = (messageExt.getTopic() != null) ? messageExt.getTopic() : "";
                payload = (messageExt.getBody() != null) ? messageExt.getBody() : new byte[0];

                Status.getInstance().addReceiveData(topic, payload);

                switch (topic) {
                    case MQDataTopicEnum.MD12_UpstreamData:
                        DataPacket dataPacket = DataPacket.create(payload, true, getCustomCodec(payload)); //TODO:预先分配空间，循环使用
                        if (dataPacket == null) {
                            log.error("i={}, 无法解析数据包（丢弃该数据包）: topic = {}, payload = {}", i, topic, DataUtil.toHexString(payload));
                            Status.getInstance().AddParseErrData(topic, payload);
                            continue;
                        }

                        //3.1将解析后数据存入对应DOList和Redis缓存
                        try {
                            switch (dataPacket.getDataType()) {
                                case DataTypeEnum.LOGIN:
                                    log.debug("i={}, 车辆登入数据包：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));

                                    deleteRealtimeDataCacheByHashKey(dataPacket.getVin(), "VehicleLogout");

                                    obj = dataPacket.parseToObject();
                                    vehicleLoginDOList.add((VehicleLoginDO) obj);

                                    writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), "VehicleLogin", obj);
//                                VehicleLogin vehicleLogin = readRealtimeDataFromCache(objectMapper, dataPacket.getVin(), "VehicleLogin", VehicleLogin.class);
//                                log.info("--------------------{}", vehicleLogin.toString());
                                    continue;

                                case DataTypeEnum.REAL_TIME_DATA:
                                case DataTypeEnum.HISTORICAL_DATA:
//                                case DataTypeEnum.MOVING_ALERT_DATA:
                                    if (dataPacket.getDataType() == DataTypeEnum.REAL_TIME_DATA) {
                                        log.debug("i={}, 车辆实时数据包：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));
                                    } else if (dataPacket.getDataType() == DataTypeEnum.HISTORICAL_DATA) {
                                        log.debug("i={}, 车辆补发数据包：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));
                                    }
//                                    else if (dataPacket.getDataType() == DataTypeEnum.MOVING_ALERT_DATA) {
//                                        log.debug("i={}, 车辆移动报警数据包：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));
//                                    }

                                    List<VehicleDriveMotor> driveMotorList = new ArrayList<>();
                                    List<VehicleEss> essList = new ArrayList<>();
                                    List<VehicleEssTemperature> essTemperatureList = new ArrayList<>();

                                    List objectList = (List<?>) dataPacket.parseToObject();
                                    for (Object o : objectList) {
                                        if (o instanceof VehicleIntegrate) {
                                            vehicleIntegrateDOList.add((VehicleIntegrateDO) o);

                                            writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), "VehicleIntegrate", o);

//                                        VehicleIntegrate vehicleIntegrate = readRealtimeDataFromCache(objectMapper, dataPacket.getVin(), "VehicleIntegrate", VehicleIntegrate.class);
//                                        log.info("--------------------{}", vehicleIntegrate.toString());
                                        } else if (o instanceof VehicleDriveMotor) {
                                            vehicleDriveMotorDOList.add((VehicleDriveMotorDO) o);

                                            driveMotorList.add((VehicleDriveMotor) o);
                                        } else if (o instanceof VehicleGps) {
                                            vehicleGpsDOList.add((VehicleGpsDO) o);

                                            writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), "VehicleGps", o);

//                                        VehicleGps vehicleGps = readRealtimeDataFromCache(objectMapper, dataPacket.getVin(), "VehicleGps", VehicleGps.class);
//                                        log.info("--------------------{}", vehicleGps.toString());
                                        } else if (o instanceof VehicleExtreme) {
                                            vehicleExtremeDOList.add((VehicleExtremeDO) o);

                                            writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), "VehicleExtreme", o);

//                                        VehicleExtreme vehicleExtreme = readRealtimeDataFromCache(objectMapper, dataPacket.getVin(), "VehicleExtreme", VehicleExtreme.class);
//                                        log.info("--------------------{}", vehicleExtreme.toString());
                                        } else if (o instanceof VehicleAlert) {
                                            vehicleAlertDOList.add((VehicleAlertDO) o);

                                            writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), "VehicleAlert", o);

//                                        VehicleAlert vehicleAlert = readRealtimeDataFromCache(objectMapper, dataPacket.getVin(), "VehicleAlert", VehicleAlert.class);
//                                        log.info("--------------------{}", vehicleAlert.toString());
                                        } else if (o instanceof VehicleEss) {
                                            vehicleEssDOList.add((VehicleEssDO) o);

                                            essList.add((VehicleEss) o);

                                        } else if (o instanceof VehicleEssTemperature) {
                                            vehicleEssTemperatureDOList.add((VehicleEssTemperatureDO) o);

                                            essTemperatureList.add((VehicleEssTemperature) o);

                                        } else if (o instanceof CustomObjectWrapper) {
                                            //自定义数据
                                            String key = ((CustomObjectWrapper) o).getDecodedObjectDO().getClass().getSimpleName().replace("DO", "");
                                            List<CustomObjectWrapper> value = vehicleCustomCodecDataMap.get(key);
                                            if (value == null) {
                                                List<CustomObjectWrapper> list = new ArrayList<>();
                                                list.add((CustomObjectWrapper) o);
                                                vehicleCustomCodecDataMap.put(key, list);
                                            } else {
                                                value.add((CustomObjectWrapper) o);
                                            }

                                            writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), key, ((CustomObjectWrapper) o).getDecodedObjectDO());
                                        } else {
                                            //Should not occur
                                            log.error("无法解析该数据包（部分）实时（补发）数据单元: topic = {}, payload = {}", topic, DataUtil.toHexString(payload));
                                            Status.getInstance().addUnsupportedTypeData(topic, payload);
                                        }
                                    }

                                    if (driveMotorList.size() > 0) {
                                        writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), "VehicleDriveMotor", driveMotorList);

//                                    List<VehicleDriveMotor> vehicleDriveMotorList = readRealtimeDataListFromCache(objectMapper, dataPacket.getVin(), "VehicleDriveMotor", VehicleDriveMotor.class);
//                                    log.info("--------------------{}", vehicleDriveMotorList.toString());
                                    }

                                    if (essList.size() > 0) {
                                        writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), "VehicleEss", essList);

//                                    List<VehicleEss> vehicleEssList = readRealtimeDataListFromCache(objectMapper, dataPacket.getVin(), "VehicleEss", VehicleEss.class);
//                                    log.info("--------------------{}", vehicleEssList.toString());
                                    }

                                    if (essTemperatureList.size() > 0) {
                                        writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), "VehicleEssTemperature", essTemperatureList);

//                                    List<VehicleEssTemperature> vehicleEssTemperatureList = readRealtimeDataListFromCache(objectMapper, dataPacket.getVin(), "VehicleEssTemperature", VehicleEssTemperature.class);
//                                    log.info("--------------------{}", vehicleEssTemperatureList.toString());
                                    }
                                    continue;

                                case DataTypeEnum.LOGOUT:
                                    log.debug("i={}, 车辆登出数据包：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));

                                    obj = dataPacket.parseToObject();
                                    vehicleLogoutDOList.add((VehicleLogoutDO) obj);

                                    writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), "VehicleLogout", obj);
//                                VehicleLogout vehicleLogout = readRealtimeDataFromCache(objectMapper, dataPacket.getVin(), "VehicleLogout", VehicleLogout.class);
//                                log.info("--------------------{}", vehicleLogout.toString());
                                    continue;

                                default:
                                    obj = dataPacket.parseToObject();
                                    if (obj != null && obj instanceof CustomObjectWrapper) {
                                        if (((CustomObjectWrapper) obj).getDataCategory() == DataCategoryEnum.STORE) {
                                            String key = ((CustomObjectWrapper) obj).getDecodedObjectDO().getClass().getSimpleName().replace("DO", "");
                                            List<CustomObjectWrapper> value = vehicleCustomCodecDataMap.get(key);
                                            if (value == null) {
                                                List<CustomObjectWrapper> list = new ArrayList<>();
                                                list.add((CustomObjectWrapper) obj);
                                                vehicleCustomCodecDataMap.put(key, list);
                                            } else {
                                                value.add((CustomObjectWrapper) obj);
                                            }

                                            log.debug("i={}, " + key +"数据包：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));

                                            writeRealtimeDataToCache(objectMapper, dataPacket.getVin(), key, ((CustomObjectWrapper) obj).getDecodedObjectDO());
                                        } else {
//                                            log.debug("i={}, 未处理（其他数据包）：{}", i, DataUtil.messageExtToString(messageExtList.get(i)));

                                            //empty（解析的数据为Command包或OTA包，由相应程序处理）
                                            continue;
                                        }
                                    } else {
                                        log.error("i={}, 不支持的数据包类型（丢弃该数据包）: topic = {}, payload = {}", i, topic, DataUtil.toHexString(payload));
                                        Status.getInstance().addUnsupportedTypeData(topic, payload);
                                    }
                                    continue;
                            }
                        } catch (Exception e) {
                            log.error("i={}, 无法解析数据包（丢弃该数据包）: topic = {}, payload = {}", i, topic, DataUtil.toHexString(payload));
                            e.printStackTrace();

                            Status.getInstance().AddParseErrData(topic, payload);
                            continue;
                        }
                    default:
                        log.error("i={}, 不支持的消息主题（丢弃该数据包）: topic = {}, payload = {}", i, topic, DataUtil.toHexString(payload));
                        Status.getInstance().addUnsupportedTopicData(topic, payload);
                        continue;
                }
            }

            //3.2存入数据库(阻塞直到数据均正确存入数据库)
            while (true) {
                if (!vehicleLoginDOList.isEmpty()) {
                    if (vehicleLoginService.saveBatch(vehicleLoginDOList)) {  //saveBatch方法当数据库无法连接时会阻塞并尝试重新连接，如果过一段时间仍无法连接好像会抛出异常
                        Status.getInstance().addAndGetInsertDataCount(vehicleLoginDOList.size());
                        log.debug("成功存入数据库: Login size={}", vehicleLoginDOList.size());

                        vehicleLoginDOList.clear();
                    } else {
                        log.error("存入数据库失败: Login size={}", vehicleLoginDOList.size());
                        Status.getInstance().addAndGetInsertErrDataCount(vehicleLoginDOList.size());
                    }
                }
                if (!vehicleIntegrateDOList.isEmpty()) {
                    if (vehicleIntegrateService.saveBatch(vehicleIntegrateDOList)) {
                        Status.getInstance().addAndGetInsertDataCount(vehicleIntegrateDOList.size());
                        log.debug("成功存入数据库: Integrate size={}", vehicleIntegrateDOList.size());

                        vehicleIntegrateDOList.clear();
                    } else {
                        Status.getInstance().addAndGetInsertErrDataCount(vehicleIntegrateDOList.size());
                        log.error("存入数据库失败: Integrate size={}", vehicleIntegrateDOList.size());
                    }
                }
                if (!vehicleDriveMotorDOList.isEmpty()) {
                    if (vehicleDriveMotorService.saveBatch(vehicleDriveMotorDOList)) {
                        Status.getInstance().addAndGetInsertDataCount(vehicleDriveMotorDOList.size());
                        log.debug("成功存入数据库: DriveMotor size={}", vehicleDriveMotorDOList.size());

                        vehicleDriveMotorDOList.clear();
                    } else {
                        Status.getInstance().addAndGetInsertErrDataCount(vehicleDriveMotorDOList.size());
                        log.error("存入数据库失败: DriveMotor size={}", vehicleDriveMotorDOList.size());
                    }
                }
                if (!vehicleGpsDOList.isEmpty()) {
                    if (vehicleGpsService.saveBatch(vehicleGpsDOList)) {
                        Status.getInstance().addAndGetInsertDataCount(vehicleGpsDOList.size());
                        log.debug("成功存入数据库: Gps size={}", vehicleGpsDOList.size());

                        vehicleGpsDOList.clear();
                    } else {
                        Status.getInstance().addAndGetInsertErrDataCount(vehicleGpsDOList.size());
                        log.error("存入数据库失败: Gps size={}", vehicleGpsDOList.size());
                    }
                }
                if (!vehicleExtremeDOList.isEmpty()) {
                    if (vehicleExtremeService.saveBatch(vehicleExtremeDOList)) {
                        Status.getInstance().addAndGetInsertDataCount(vehicleExtremeDOList.size());
                        log.debug("成功存入数据库: Extreme size={}", vehicleExtremeDOList.size());

                        vehicleExtremeDOList.clear();
                    } else {
                        Status.getInstance().addAndGetInsertErrDataCount(vehicleExtremeDOList.size());
                        log.error("存入数据库失败: Extreme size={}", vehicleExtremeDOList.size());
                    }
                }
                if (!vehicleAlertDOList.isEmpty()) {
                    if (vehicleAlertService.saveBatch(vehicleAlertDOList)) {
                        Status.getInstance().addAndGetInsertDataCount(vehicleAlertDOList.size());
                        log.debug("成功存入数据库: Alert size={}", vehicleAlertDOList.size());

                        vehicleAlertDOList.clear();
                    } else {
                        Status.getInstance().addAndGetInsertErrDataCount(vehicleAlertDOList.size());
                        log.error("存入数据库失败: Alert size={}", vehicleAlertDOList.size());
                    }
                }
                if (!vehicleEssDOList.isEmpty()) {
                    if (vehicleEssService.saveBatch(vehicleEssDOList)) {
                        Status.getInstance().addAndGetInsertDataCount(vehicleEssDOList.size());
                        log.debug("成功存入数据库: Ess size={}", vehicleEssDOList.size());

                        vehicleEssDOList.clear();
                    } else {
                        Status.getInstance().addAndGetInsertErrDataCount(vehicleEssDOList.size());
                        log.error("存入数据库失败: Ess size={}", vehicleEssDOList.size());
                    }
                }
                if (!vehicleEssTemperatureDOList.isEmpty()) {
                    if (vehicleEssTemperatureService.saveBatch(vehicleEssTemperatureDOList)) {
                        Status.getInstance().addAndGetInsertDataCount(vehicleEssTemperatureDOList.size());
                        log.debug("成功存入数据库: EssTemperature size={}", vehicleEssTemperatureDOList.size());

                        vehicleEssTemperatureDOList.clear();
                    } else {
                        Status.getInstance().addAndGetInsertErrDataCount(vehicleEssTemperatureDOList.size());
                        log.error("存入数据库失败: EssTemperature size={}", vehicleEssTemperatureDOList.size());
                    }
                }
                if (!vehicleLogoutDOList.isEmpty()) {
                    if (vehicleLogoutService.saveBatch(vehicleLogoutDOList)) {
                        Status.getInstance().addAndGetInsertDataCount(vehicleLogoutDOList.size());
                        log.debug("成功存入数据库: Logout size={}", vehicleLogoutDOList.size());

                        vehicleLogoutDOList.clear();
                    } else {
                        Status.getInstance().addAndGetInsertErrDataCount(vehicleLogoutDOList.size());
                        log.error("存入数据库失败: Logout size={}", vehicleLogoutDOList.size());
                    }
                }

                if (!vehicleCustomCodecDataMap.isEmpty()) {
                    Iterator<Map.Entry<String, List<CustomObjectWrapper>>> iterator = vehicleCustomCodecDataMap.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry<String, List<CustomObjectWrapper>> entry = iterator.next();

                        IService service = entry.getValue().get(0).getService();
                        List<BaseDO> doList = entry.getValue().stream().map(s -> s.getDecodedObjectDO()).collect(Collectors.toList());

                        if (service.saveBatch(doList)) {
                            Status.getInstance().addAndGetInsertDataCount(doList.size());
                            log.debug("成功存入数据库: " + entry.getKey() + " size={}", doList.size());

                            iterator.remove();
                        } else {
                            Status.getInstance().addAndGetInsertErrDataCount(doList.size());
                            log.error("存入数据库失败: " + entry.getKey() + " size={}", doList.size());
                        }
                    }
                }

                if (vehicleLoginDOList.isEmpty()
                        && vehicleIntegrateDOList.isEmpty()
                        && vehicleDriveMotorDOList.isEmpty()
                        && vehicleGpsDOList.isEmpty()
                        && vehicleExtremeDOList.isEmpty()
                        && vehicleAlertDOList.isEmpty()
                        && vehicleEssDOList.isEmpty()
                        && vehicleEssTemperatureDOList.isEmpty()
                        && vehicleLogoutDOList.isEmpty()
                        && vehicleCustomCodecDataMap.isEmpty()) {
                    break;
                } else {
                    try {
                        log.warn("{}毫秒后重新尝试将数据保存到数据库", retrySaveIntervalWhenExceptionOccured);
                        Thread.sleep(retrySaveIntervalWhenExceptionOccured);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        log.info("-------------------------------------DataStoreService end(blockingTimeout = {})-------------------------------------", blockingTimeout);

        Status.getInstance().activeThreadCountMinusOne();
    }

    private BaseCustomCodec getCustomCodec(byte[] payload) {
        return zhiYuanCustomCodec;
    }

    private void init() {
        log.info("初始化消息中间件...");
        while (rocketMQTemplate.getConsumer() == null || rocketMQTemplate.getProducer() == null
                || !rocketMQTemplate.getConsumer().isRunning()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        log.info("消息中间件初始化已完成");
    }

    /**
     * @return 从MQ拉取实时数据
     */
    private List<MessageExt> pullRealtimeMessages(long timeout) {
        List<MessageExt> list = rocketMQTemplate.receive(MessageExt.class, timeout);  //拉取实时数据，rocketmq限制一次最多32条

        if (list != null && list.size() > 0) {
            int batchSize = rocketMQTemplate.getConsumer().getPullBatchSize();
            for (int i = 1; i < pullLoopMaxCount; i++) {
                if (list.size() < i * batchSize) {
                    break;
                }

                list.addAll(rocketMQTemplate.receive(MessageExt.class, 30));
            }

            log.debug("从消息队列拉取到上传数据：size={}", list.size());
        }

        return list;
    }

    private void writeRealtimeDataToCache(ObjectMapper objectMapper, String key, String hashKey, Object o) {
        writeToCache(objectMapper, VEHICLE_REALTIME_DATA_KEY_PREFIX + ":" + key, hashKey, o);
    }

    private void writeToCache(ObjectMapper objectMapper, String key, String hashKey, Object o) {
        try {
            redisTemplate.opsForHash().put(key, hashKey, objectMapper.writeValueAsString(o));
        } catch (Exception e) {
            e.printStackTrace();

            log.error("存入Redis失败：key={}, hashKey={}, Object={}", key, hashKey, (o == null ? "null" : o.toString()));
        }
    }

    private <T> T readRealtimeDataFromCache(ObjectMapper objectMapper, String key, String hashKey, Class<T> valueType) {
        return readFromCache(objectMapper, VEHICLE_REALTIME_DATA_KEY_PREFIX + ":" + key, hashKey, valueType);
    }

    private <T> T readFromCache(ObjectMapper objectMapper, String key, String hashKey, Class<T> valueType) {
        try {
            Object o = redisTemplate.opsForHash().get(key, hashKey);
            return objectMapper.readValue((String) o, valueType);
        } catch (Exception e) {
            e.printStackTrace();

            log.error("读取Redis失败：key={}, hashKey={}", key, hashKey);
        }
        return null;
    }

    private <T> List<T> readRealtimeDataListFromCache(ObjectMapper objectMapper, String key, String hashKey, Class<T> valueType) {
        return readListFromCache(objectMapper, VEHICLE_REALTIME_DATA_KEY_PREFIX + ":" + key, hashKey, valueType);
    }

    private <T> List<T> readListFromCache(ObjectMapper objectMapper, String key, String hashKey, Class<T> valueType) {
        try {
            Object o = redisTemplate.opsForHash().get(key, hashKey);
            JavaType type = objectMapper.getTypeFactory().constructParametricType(List.class, valueType);
            return objectMapper.readValue((String) o, type);
        } catch (Exception e) {
            e.printStackTrace();

            log.error("读取Redis失败：key={}, hashKey={}", key, hashKey);
        }
        return null;
    }

    private void deleteRealtimeDataCacheByKey(String key) {
        deleteCacheByKey(VEHICLE_REALTIME_DATA_KEY_PREFIX + ":" + key);
    }

    private void deleteRealtimeDataCacheByHashKey(String key, String hashKey) {
        deleteCacheByHashKey(VEHICLE_REALTIME_DATA_KEY_PREFIX + ":" + key, hashKey);
    }

    private void deleteCacheByKey(String key) {
        if (redisTemplate.delete(key)) {
            log.debug("成功删除Redis Key: key={}", key);
        } else {
            log.error("删除Redis Key失败: key={}", key);
        }
    }

    private void deleteCacheByHashKey(String key, String hashKey) {
        if (redisTemplate.opsForHash().delete(key, hashKey) != null) {
            log.debug("成功删除Redis HashKey: key={}, HashKey={}", key, hashKey);
        } else {
            log.error("删除Redis HashKey失败: key={}, HashKey={}", key, hashKey);
        }
    }
}

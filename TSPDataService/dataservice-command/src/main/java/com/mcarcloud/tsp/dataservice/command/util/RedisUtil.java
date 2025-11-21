package com.mcarcloud.tsp.dataservice.command.util;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class RedisUtil {
    @Resource
    private RedisTemplate redisTemplate;

    private ObjectMapper objectMapper = JsonMapper.builder().findAndAddModules().build();

    public void writeToCache(String key, String hashKey, Object o) {
        try {
            redisTemplate.opsForHash().put(key, hashKey, objectMapper.writeValueAsString(o));
        } catch (Exception e) {
            e.printStackTrace();

            log.error("存入Redis失败：key={}, hashKey={}, Object={}", key, hashKey, (o == null ? "null" : o.toString()));
        }
    }

    public <T> T readFromCache(String key, String hashKey, Class<T> valueType) {
        try {
            Object o = redisTemplate.opsForHash().get(key, hashKey);
            return objectMapper.readValue((String) o, valueType);
        } catch (Exception e) {
            e.printStackTrace();

            log.error("读取Redis失败：key={}, hashKey={}", key, hashKey);
        }
        return null;
    }

//    private <T> T readRealtimeDataFromCache(ObjectMapper objectMapper, String key, String hashKey, Class<T> valueType) {
//        return readFromCache(objectMapper, VEHICLE_COMMAND_KEY_PREFIX + ":" + key, hashKey, valueType);
//    }
//
//    private <T> List<T> readRealtimeDataListFromCache(ObjectMapper objectMapper, String key, String hashKey, Class<T> valueType) {
//        return readListFromCache(objectMapper, VEHICLE_COMMAND_KEY_PREFIX + ":" + key, hashKey, valueType);
//    }
//
//    private <T> List<T> readListFromCache(ObjectMapper objectMapper, String key, String hashKey, Class<T> valueType) {
//        try {
//            Object o = redisTemplate.opsForHash().get(key, hashKey);
//            JavaType type = objectMapper.getTypeFactory().constructParametricType(List.class, valueType);
//            return objectMapper.readValue((String) o, type);
//        } catch (Exception e) {
//            e.printStackTrace();
//
//            log.error("读取Redis失败：key={}, hashKey={}", key, hashKey);
//        }
//        return null;
//    }
//
//    private void deleteRealtimeDataCacheByKey(String key) {
//        deleteCacheByKey(VEHICLE_COMMAND_KEY_PREFIX + ":" + key);
//    }
//
//    private void deleteRealtimeDataCacheByHashKey(String key, String hashKey) {
//        deleteCacheByHashKey(VEHICLE_COMMAND_KEY_PREFIX + ":" + key, hashKey);
//    }

    public void deleteCacheByKey(String key) {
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

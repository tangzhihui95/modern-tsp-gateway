package com.mcarcloud.tsp.dataservice.preprocess.netty.util;

import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class NettyChannelManager {
    /**
     * 保存连接 Channel 的地方
     */
    private static Map<String, Channel> map = new ConcurrentHashMap<>();

    /**
     * 多线程安全，添加或更新(若key存在) Channel
     *
     * @param key
     * @param channel
     * @return
     */
    public synchronized static int synchronizedAddOrUpdateChannel(String key, Channel channel) {
        if (!hasKey(key)) {
            addChannel(key, channel);
            return 1;
        } else {
            updateChannel(key, channel);
            return 2;
        }
    }

    /**
     * 删除Channel
     *
     * @param key
     */
    public static void remove(String key) {
        map.remove(key);
    }

    /**
     * 删除并同步关闭连接
     *
     * @param key
     */
    public static void removeAndCloseChannel(String key) {
        Channel channel = map.remove(key);
        if (channel != null) {
            // 关闭连接
            try {
                channel.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 获得 Channel
     *
     * @param key
     * @return String
     */
    public static Channel getChannel(String key) {
        return map.get(key);
    }

    /**
     * 更新key对应的Channel为新Channel后，关闭旧Channel
     *
     * @param key
     * @param newChannel
     */
    public static void updateChannel(String key, Channel newChannel) {
        Channel channel = map.get(key);
        map.put(key, newChannel);

        if (channel != null) {
            // 关闭连接
            try {
                channel.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 添加Channel（若key存在，则不添加）
     *
     * @param key
     * @param channel
     */
    public static void addChannel(String key, Channel channel) {
        Channel ch = map.get(key);
        if (ch != null) {
            return;
        }
        map.put(key, channel);
    }

    /**
     * 获得 key（可能返回多个key）
     *
     * @param channel
     * @return key list or null
     */
    public static List<String> getKey(Channel channel) {
        List<String> keys = new ArrayList<>();
        map.forEach((key, ch) -> {
            if (ch == channel) {
                keys.add(key);
            }
        });
        return keys.size() > 0 ? keys : null;
    }

    /**
     * 判断是否存在key
     *
     * @param key
     * @return boolean
     **/
    public static boolean hasKey(String key) {
        return map.containsKey(key);
    }

    /**
     * 判断是否存在channel
     *
     * @param channel
     * @return
     */
    public static boolean hasChannel(Channel channel) {
        Collection<Channel> channelCollection = map.values();
        for (Channel ch : channelCollection) {
            if (ch == channel) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return key总数
     */
    public static int size() {
        return map.size();
    }

    /**
     * 获取所有key
     *
     * @return
     */
    public static Set<String> getAllKeys() {
        return map.keySet();
    }
}
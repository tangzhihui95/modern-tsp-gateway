package com.mcarcloud.tsp.dataservice.forward;

import lombok.ToString;

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicLong;

@ToString
public class Status implements Serializable {
    private static final long serialVersionUID = 8979041560975273283L;

    /**
     * 收到的MQTT消息总数(AllReceiveDataCount = receiveDataCount + receiveErrDataCount)
     */
    private final AtomicLong receiveDataCount = new AtomicLong(0);
    /**
     * 收到的MQTT错误消息总数(AllReceiveDataCount = receiveDataCount + receiveErrDataCount)
     */
    private final AtomicLong receiveErrDataCount = new AtomicLong(0);

    /**
     * 插入数据库的数据总数(receiveDataCount <= insertDataCount + insertErrDataCount + unsupportedTopicDataCount + unsupportedTypeDataCount + parseErrDataCount)
     */
    private final AtomicLong insertDataCount = new AtomicLong(0);
    /**
     * 插入数据库失败的数据总数
     */
    private final AtomicLong insertErrDataCount = new AtomicLong(0);
    /**
     * 不支持的消息主题的数据总数
     */
    private final AtomicLong unsupportedTopicDataCount = new AtomicLong(0);
    /**
     * 不支持的数据类型的数据总数
     */
    private final AtomicLong unsupportedTypeDataCount = new AtomicLong(0);

    /**
     * 解析（格式）错误的数据总数
     */
    private final AtomicLong parseErrDataCount = new AtomicLong(0);

    /**
     * 接收MQTT消息速率 xx/s（多线程高并发时值可能不精确）
     */
    private long receiveDataRate = 0;

    /**
     * 接收MQTT消息最大速率 xx/s（多线程高并发时值可能不精确）
     */
    private long maxReceiveDataRate = 0;

    /**
     * 消息接收队列当前大小（多线程高并发时值可能不精确）
     */
    private long messageQueueSize = 0;

    /**
     * 消息接收队列最大值（没来的及处理的数据保存在队列中的最大值）（多线程高并发时值可能不精确）
     */
    private long maxMessageQueueSize = 0;

    /**
     * 当前实际运行的数据处理线程数
     */
    private int activeThreadCount = 0;

    /**
     * 数据处理最大线程数
     */
    private int maxPoolSize = 0;

    /**
     * 最近一次收到的数据（多线程高并发时值可能不精确）
     */
    private String lastReceiveMessage = "";

    // 枚举类型是线程安全的，并且只会装载一次
    private enum SingletonEnum {
        INSTANCE;

        // 声明单例对象
        private final Status instance;

        // 实例化
        SingletonEnum() {
            instance = new Status();
        }

        private Status getInstance() {
            return instance;
        }
    }

    // 获取实例（单例对象）
    public static Status getInstance() {
        return SingletonEnum.INSTANCE.getInstance();
    }

    private Status() {
    }

    public void init() {
        receiveDataCount.set(0);
        receiveErrDataCount.set(0);
        insertDataCount.set(0);
        insertErrDataCount.set(0);
        unsupportedTopicDataCount.set(0);
        unsupportedTypeDataCount.set(0);
        parseErrDataCount.set(0);
        receiveDataRate = 0;
        maxReceiveDataRate = 0;
        messageQueueSize = 0;
        maxMessageQueueSize = 0;

        lastRateTimeMillis = 0;
        lastRateReceiveDataCount = 0;
    }

    public long getReceiveDataCount() {
        return receiveDataCount.get();
    }

    private long lastRateTimeMillis = 0;
    private long lastRateReceiveDataCount = 0;
    public long incrementAndGetReceiveDataCount() {
        long count = receiveDataCount.incrementAndGet();
        long curTimeMillis = System.currentTimeMillis();
        if (curTimeMillis - lastRateTimeMillis >= 1000) {
            lastRateTimeMillis = curTimeMillis;
            receiveDataRate = count - lastRateReceiveDataCount;
            if (receiveDataRate > maxReceiveDataRate) {
                maxReceiveDataRate = receiveDataRate;
            }
            lastRateReceiveDataCount = count;
        }

        return count;
    }

    public AtomicLong getReceiveErrDataCount() {
        return receiveErrDataCount;
    }

    public long incrementAndGetReceiveErrDataCount() {
        return receiveErrDataCount.incrementAndGet();
    }

    public long getInsertDataCount() {
        return insertDataCount.get();
    }

    public long addAndGetInsertDataCount(long addValue) {
        return insertDataCount.addAndGet(addValue);
    }

    public long getMaxMessageQueueSize() {
        return maxMessageQueueSize;
    }

    public void setMaxMessageQueueSize(long maxMessageQueueSize) {
        this.maxMessageQueueSize = maxMessageQueueSize;
    }

    public AtomicLong getInsertErrDataCount() {
        return insertErrDataCount;
    }

    public long  addAndGetInsertErrDataCount(long addValue) {
        return insertErrDataCount.addAndGet(addValue);
    }

    public AtomicLong getUnsupportedTopicDataCount() {
        return unsupportedTopicDataCount;
    }

    public long incrementAndGetUnsupportedTopicDataCount() {
        return unsupportedTopicDataCount.incrementAndGet();
    }

    public AtomicLong getUnsupportedTypeDataCount() {
        return unsupportedTypeDataCount;
    }

    public long incrementAndGetUnsupportedTypeDataCount() {
        return unsupportedTypeDataCount.incrementAndGet();
    }

    public AtomicLong getParseErrDataCount() {
        return parseErrDataCount;
    }

    public long incrementAndGetParseErrDataCount() {
        return parseErrDataCount.incrementAndGet();
    }


    public long getMessageQueueSize() {
        return messageQueueSize;
    }

    public void setMessageQueueSize(long messageQueueSize) {
        this.messageQueueSize = messageQueueSize;
    }

    public long getReceiveDataRate() {
        long curTimeMillis = System.currentTimeMillis();
        if (curTimeMillis - lastRateTimeMillis > 2000) {
            receiveDataRate = 0;
        }
        return receiveDataRate;
    }

    public long getMaxReceiveDataRate() {
        return maxReceiveDataRate;
    }

    public int getActiveThreadCount() {
        return activeThreadCount;
    }

    public void setActiveThreadCount(int activeThreadCount) {
        this.activeThreadCount = activeThreadCount;
    }

    public void activeThreadCountPlusOne() {
        activeThreadCount++;
    }

    public void activeThreadCountMinusOne() {
        activeThreadCount--;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public void setMaxPoolSize(int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    public String getLastReceiveMessage() {
        return lastReceiveMessage;
    }

    public void setLastReceiveMessage(String lastReceiveMessage) {
        this.lastReceiveMessage = lastReceiveMessage;
    }
}

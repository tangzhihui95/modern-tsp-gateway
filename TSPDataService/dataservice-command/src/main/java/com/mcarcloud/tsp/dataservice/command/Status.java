package com.mcarcloud.tsp.dataservice.command;

import com.mcarcloud.tsp.dataservice.data.util.DataUtil;
import lombok.ToString;

import java.io.Serializable;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

@ToString
public class Status implements Serializable {
    private static final long serialVersionUID = 4382317911469300218L;

    private final int MAX_DEQUE_SIZE = 50;

    /**
     * 收到的MQTT消息总数=receiveDataCount
     */
    private final AtomicLong receiveDataCount = new AtomicLong(0);
    /**
     * 收到的MQTT错误消息总数(即收到receiveDataCount条消息中的错误消息数)
     */
    private final AtomicLong receiveErrDataCount = new AtomicLong(0);

    /**
     * 发送往MQ的消息总数
     */
    private final AtomicLong sendDataNumber = new AtomicLong(0);

    /**
     * 发送到MQ成功的消息总数
     */
    private final AtomicLong sendSuccessDataNumber = new AtomicLong(0);

    /**
     * 发送到MQ时发生异常的消息总数
     */
    private final AtomicLong sendExceptionDataNumber = new AtomicLong(0);

    /**
     * 插入数据库的数据总数(receiveDataCount <= receiveErrDataCount + insertDataCount + insertErrDataCount + unsupportedTopicDataCount + unsupportedTypeDataCount + parseErrDataCount)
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
    private String lastReceiveData = "";

    /**
     * 最近MAX_DEQUE_SIZE条收到的数据
     */
    private final ConcurrentLinkedDeque<String> receiveData = new ConcurrentLinkedDeque<>();

    /**
     * 最近一次解析错误的数据（多线程高并发时值可能不精确）
     */
    private String lastParseErrData = "";

    /**
     * 解析（格式）错误的数据
     */
    private final ConcurrentLinkedDeque<String> parseErrData = new ConcurrentLinkedDeque<>();

    /**
     * 最近MAX_DEQUE_SIZE条不支持的消息主题数据
     */
    private final ConcurrentLinkedDeque<String> unsupportedTopicData = new ConcurrentLinkedDeque<>();

    /**
     * 最近MAX_DEQUE_SIZE条不支持的数据类型数据
     */
    private final ConcurrentLinkedDeque<String> unsupportedTypeData = new ConcurrentLinkedDeque<>();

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
        sendDataNumber.set(0);
        sendSuccessDataNumber.set(0);
        sendExceptionDataNumber.set(0);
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

        lastReceiveData = "";
        lastParseErrData = "";

        parseErrData.clear();
        receiveData.clear();
        unsupportedTopicData.clear();
        unsupportedTypeData.clear();
    }

    public long getReceiveDataCount() {
        return receiveDataCount.get();
    }

    private long lastRateTimeMillis = 0;
    private long lastRateReceiveDataCount = 0;

    public long addReceiveData(String topic, byte[] payload) {
        long totalCount = receiveDataCount.incrementAndGet();
        long curTimeMillis = System.currentTimeMillis();
        if (curTimeMillis - lastRateTimeMillis >= 1000) {
            lastRateTimeMillis = curTimeMillis;
            receiveDataRate = totalCount - lastRateReceiveDataCount;
            if (receiveDataRate > maxReceiveDataRate) {
                maxReceiveDataRate = receiveDataRate;
            }
            lastRateReceiveDataCount = totalCount;
        }

        String str = "Time=" + DataUtil.now() + "    topic=" + topic + "    payloadLength=" + payload.length + "    payload=" + DataUtil.toHexString(payload);
        lastReceiveData = str;
        receiveData.addFirst(str);
        if (totalCount > MAX_DEQUE_SIZE) {
            receiveData.removeLast();
        }

        return totalCount;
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

    public long addAndGetInsertErrDataCount(long addValue) {
        return insertErrDataCount.addAndGet(addValue);
    }

    public AtomicLong getUnsupportedTopicDataCount() {
        return unsupportedTopicDataCount;
    }

    public long addUnsupportedTopicData(String topic, byte[] payload) {
        String str = "Time=" + DataUtil.now() + "    topic=" + topic + "    payloadLength=" + payload.length + "    payload=" + DataUtil.toHexString(payload);
        unsupportedTopicData.addFirst(str);
        long totalCount = unsupportedTopicDataCount.incrementAndGet();
        if (totalCount > MAX_DEQUE_SIZE) {
            unsupportedTopicData.removeLast();
        }
        return totalCount;
    }

    public AtomicLong getUnsupportedTypeDataCount() {
        return unsupportedTypeDataCount;
    }

    public long addUnsupportedTypeData(String topic, byte[] payload) {
        String str = "Time=" + DataUtil.now() + "    topic=" + topic + "    payloadLength=" + payload.length + "    payload=" + DataUtil.toHexString(payload);
        unsupportedTypeData.addFirst(str);
        long totalCount = unsupportedTypeDataCount.incrementAndGet();
        if (totalCount > MAX_DEQUE_SIZE) {
            unsupportedTypeData.removeLast();
        }
        return totalCount;
    }

    public AtomicLong getParseErrDataCount() {
        return parseErrDataCount;
    }

    public long AddParseErrData(String topic, byte[] payload) {
        String str = "Time=" + DataUtil.now() + "    topic=" + topic + "    payloadLength=" + payload.length + "    payload=" + DataUtil.toHexString(payload);
        lastParseErrData = str;
        parseErrData.addFirst(str);
        long totalCount = parseErrDataCount.incrementAndGet();
        //TODO
//        if (totalCount > MAX_DEQUE_SIZE) {
//            parseErrData.removeLast();
//        }
        return totalCount;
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

    public String getLastReceiveData() {
        return lastReceiveData;
    }

    public void setLastReceiveData(String lastReceiveData) {
        this.lastReceiveData = lastReceiveData;
    }

    public String getLastParseErrData() {
        return lastParseErrData;
    }

    public void setLastParseErrData(String lastParseErrData) {
        this.lastParseErrData = lastParseErrData;
    }

    public ConcurrentLinkedDeque<String> recentParseErrData() {
        return parseErrData;
    }

    public ConcurrentLinkedDeque<String> recentReceiveData() {
        return receiveData;
    }

    public ConcurrentLinkedDeque<String> recentUnsupportedTopicData() {
        return unsupportedTopicData;
    }

    public ConcurrentLinkedDeque<String> recentUnsupportedTypeData() {
        return unsupportedTypeData;
    }

    public long getSendDataNumber() {
        return sendDataNumber.get();
    }
    public long incrementAndGetSendDataNumber() {
        return sendDataNumber.incrementAndGet();
    }

    public AtomicLong getSendSuccessDataNumber() {
        return sendSuccessDataNumber;
    }
    public long addAndGetSendSuccessDataNumber(long addValue) {
        return sendSuccessDataNumber.addAndGet(addValue);
    }

    public AtomicLong getSendExceptionDataNumber() {
        return sendExceptionDataNumber;
    }
    public long addAndGetSendExceptionDataNumber(long addValue) {
        return sendExceptionDataNumber.addAndGet(addValue);
    }
}

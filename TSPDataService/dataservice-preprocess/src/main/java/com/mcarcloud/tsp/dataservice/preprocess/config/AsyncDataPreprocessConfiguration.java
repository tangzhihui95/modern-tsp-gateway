package com.mcarcloud.tsp.dataservice.preprocess.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;


@Configuration
@EnableAsync
public class AsyncDataPreprocessConfiguration {

    @Value("${my.thread-pool.core-pool-size}")
    private int corePoolSize;

    @Value("${my.thread-pool.max-pool-size}")
    private int maxPoolSize;

    @Value("${my.thread-pool.queue-capacity}")
    private int queueCapacity;

    @Value("${my.thread-pool.keep-alive-seconds}")
    private int keepAliveSeconds;

    @Value("${my.thread-pool.thread-name-prefix}")
    private String threadNamePrefix;

    @Bean("dataPreprocessExecutor")
    public ThreadPoolTaskExecutor dataPreprocessExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数：线程池创建时候初始化的线程数
        executor.setCorePoolSize(corePoolSize);
        // 最大线程数：线程池最大的线程数，只有在缓冲队列满了之后才会申请超过核心线程数的线程
        executor.setMaxPoolSize(maxPoolSize);
        // 缓冲队列：用来缓冲执行任务的队列
        executor.setQueueCapacity(queueCapacity);
        // 允许线程的空闲时间60秒：当超过了核心线程之外的线程在空闲时间到达之后会被销毁
        executor.setKeepAliveSeconds(keepAliveSeconds);
        // 线程池名的前缀：设置好了之后可以方便我们定位处理任务所在的线程池
        executor.setThreadNamePrefix(threadNamePrefix);
        // 缓冲队列满了之后的拒绝策略：由调用线程处理（一般是主线程）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());  //TODO
        executor.initialize();
        return executor;
    }

}

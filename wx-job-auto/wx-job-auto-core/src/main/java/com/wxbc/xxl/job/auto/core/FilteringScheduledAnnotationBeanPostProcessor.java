package com.wxbc.xxl.job.auto.core;

import com.wxbc.xxl.job.auto.core.config.XxlJobAutoConfigProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 自定义的 ScheduledAnnotationBeanPostProcessor
 * 在部分接入模式下，过滤掉已匹配 XXL-JOB 规则的方法，避免双重调度
 *
 * @author chenyong
 */
@Slf4j
public class FilteringScheduledAnnotationBeanPostProcessor extends ScheduledAnnotationBeanPostProcessor {

    private final List<String> includes;
    private final List<String> excludes;

    public FilteringScheduledAnnotationBeanPostProcessor(List<String> includes, List<String> excludes) {
        this.includes = includes;
        this.excludes = excludes;
    }

    @Override
    protected void processScheduled(Scheduled scheduled, Method method, Object bean) {
        String handlerName = method.getDeclaringClass().getName() + "#" + method.getName();
        
        // 如果该方法匹配 XXL-JOB 规则，则跳过 Spring 调度
        if (JobFilterMatcher.shouldInclude(handlerName, includes, excludes)) {
            log.info("任务 [{}] 已匹配 XXL-JOB 规则，跳过 Spring 原生调度", handlerName);
            return;
        }
        
        // 不匹配 XXL-JOB 规则的方法，继续使用 Spring 原生调度
        log.info("任务 [{}] 未匹配 XXL-JOB 规则，使用 Spring 原生调度", handlerName);
        super.processScheduled(scheduled, method, bean);
    }
}

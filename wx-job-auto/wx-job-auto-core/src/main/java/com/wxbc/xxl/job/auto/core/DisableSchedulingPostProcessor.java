package com.wxbc.xxl.job.auto.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class DisableSchedulingPostProcessor implements BeanDefinitionRegistryPostProcessor, EnvironmentAware {
    private Environment environment;
    // 这是 @EnableScheduling 自动注册的 BeanPostProcessor 的默认名称
    private static final String SCHEDULING_ANNOTATION_PROCESSOR_BEAN_NAME =
        "org.springframework.context.annotation.internalScheduledAnnotationProcessor";

    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
        boolean xxlJobEnable = environment.getProperty("xxl.job.enable", Boolean.class, false);
        
        // 收集 includes 和 excludes 配置
        List<String> includes = getListProperty("xxl.job.includes");
        List<String> excludes = getListProperty("xxl.job.excludes");
        boolean hasPartialConfig = !includes.isEmpty() || !excludes.isEmpty();

        // 检查容器中是否存在这个bean的定义.
        if (registry.containsBeanDefinition(SCHEDULING_ANNOTATION_PROCESSOR_BEAN_NAME) && xxlJobEnable) {
            // 移除默认的 ScheduledAnnotationBeanPostProcessor
            registry.removeBeanDefinition(SCHEDULING_ANNOTATION_PROCESSOR_BEAN_NAME);
            
            if (hasPartialConfig) {
                // 部分接入模式：注册自定义的过滤处理器
                BeanDefinitionBuilder builder = BeanDefinitionBuilder
                        .genericBeanDefinition(FilteringScheduledAnnotationBeanPostProcessor.class)
                        .addConstructorArgValue(includes)
                        .addConstructorArgValue(excludes);
                
                registry.registerBeanDefinition(
                        SCHEDULING_ANNOTATION_PROCESSOR_BEAN_NAME,
                        builder.getBeanDefinition()
                );
                
                log.info("检测到部分接入配置（includes/excludes），已替换为自定义调度处理器，匹配规则的任务接入 XXL-JOB，其余任务使用 Spring 原生调度。");
            } else {
                // 全局模式：完全禁用 Spring 调度
                log.info("ScheduledAnnotationBeanPostProcessor 已被成功移除，所有 @Scheduled 注解将不会生效。");
            }
        }
    }

    /**
     * 从 Environment 中获取列表属性
     */
    private List<String> getListProperty(String prefix) {
        List<String> result = new ArrayList<>();
        int index = 0;
        while (true) {
            String value = environment.getProperty(prefix + "[" + index + "]");
            if (value == null) {
                break;
            }
            result.add(value);
            index++;
        }
        return result;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        // 这个方法在这里不需要做什么特别处理
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }
}

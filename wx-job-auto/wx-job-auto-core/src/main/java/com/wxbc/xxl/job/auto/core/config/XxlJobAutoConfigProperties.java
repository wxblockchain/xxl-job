package com.wxbc.xxl.job.auto.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenyong
 * @since 2023/5/25 21:30
 */
@Configuration
@ConfigurationProperties(prefix = XxlJobAutoConfigProperties.PREFIX)
@Data
public class XxlJobAutoConfigProperties {

    public static final String PREFIX = "xxl.job";
    private boolean enable; // 用于控制是否启用xxl-job

    /**
     * 包含规则列表，支持通配符匹配
     * 格式: com.example.job.MyJob#* 或 com.example.job.*#methodName
     * 为空时默认包含所有 @Scheduled 方法
     */
    private List<String> includes = new ArrayList<>();

    /**
     * 排除规则列表，优先于 includes
     * 格式同 includes
     */
    private List<String> excludes = new ArrayList<>();

    @NestedConfigurationProperty
    AdminProperties admin;

    @NestedConfigurationProperty
    ExecutorProperties executor;

}

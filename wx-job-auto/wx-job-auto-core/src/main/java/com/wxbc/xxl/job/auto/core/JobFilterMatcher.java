package com.wxbc.xxl.job.auto.core;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 任务过滤匹配器
 * 支持通配符 * 匹配任意字符
 *
 * @author chenyong
 */
public class JobFilterMatcher {

    /**
     * 判断 handlerName 是否应该被接入 XXL-JOB
     *
     * @param handlerName 格式: com.example.MyJob#myMethod
     * @param includes    包含规则列表
     * @param excludes    排除规则列表（优先级高于 includes）
     * @return true 表示应该接入 XXL-JOB
     */
    public static boolean shouldInclude(String handlerName, List<String> includes, List<String> excludes) {
        // 1. 先检查排除规则，匹配则直接返回 false
        if (excludes != null && !excludes.isEmpty()) {
            for (String pattern : excludes) {
                if (matches(handlerName, pattern)) {
                    return false;
                }
            }
        }

        // 2. 如果 includes 为空，默认包含所有
        if (includes == null || includes.isEmpty()) {
            return true;
        }

        // 3. 检查包含规则
        for (String pattern : includes) {
            if (matches(handlerName, pattern)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 通配符匹配
     * 将 * 转换为正则 .*
     *
     * @param handlerName 任务处理器名称
     * @param pattern     匹配模式
     * @return 是否匹配
     */
    private static boolean matches(String handlerName, String pattern) {
        String regex = pattern
                .replace(".", "\\.")
                .replace("*", ".*");
        return Pattern.matches(regex, handlerName);
    }
}

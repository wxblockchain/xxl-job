package com.wxbc.xxl.job.auto.core;


import cn.hutool.json.JSONUtil;
import com.wxbc.xxl.job.auto.core.config.XxlJobAutoConfigProperties;
import com.wxbc.xxl.job.auto.core.model.XxlJobGroup;
import com.wxbc.xxl.job.auto.core.model.XxlJobInfo;
import com.wxbc.xxl.job.auto.core.service.JobGroupService;
import com.wxbc.xxl.job.auto.core.service.JobInfoService;
import com.xxl.job.core.executor.XxlJobExecutor;
import com.xxl.job.core.handler.impl.MethodJobHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author chenyong
 * @description xxl-job 自动注册实现
 * @since 2023/04/07 15:57
 */
@Component
@Slf4j
public class JobAutoRegister {

    @Resource
    private JobGroupService jobGroupService;

    @Resource
    private JobInfoService jobInfoService;

    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private ConfigurableBeanFactory beanFactory;

    @Resource
    private XxlJobAutoConfigProperties properties;

    /**
     * 监听事件实现自动注册逻辑
     * 不影响主线程序启动速度，使用异步执行
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationEvent(ApplicationReadyEvent event) {
        // 注册执行器
          addJobGroupIfNeed();
            // 执行全量同步
            syncJobInfo();
            log.info("******* xxl-job auto register success");
    }

    //自动注册执行器
    private void addJobGroupIfNeed() {
        if (jobGroupService.preciselyCheck()){
        } else{
            jobGroupService.autoRegisterGroup();
            log.info("******* xxl-job auto register group  success!");
        }

    }
    /**
     * 全量同步JobInfo的核心逻辑
     */
    private void syncJobInfo() {
        // 1. 获取代码中定义的所有任务
        Map<String, XxlJobInfo> codeJobs = scanLocalJobs();
        if (codeJobs.isEmpty()) {
            log.warn("未在代码中扫描到任何 @Scheduled 方法，不执行任何同步操作。");
            return;
        }

        // 2. 获取DB中该执行器下的所有任务
        XxlJobGroup xxlJobGroup = jobGroupService.getJobGroup().get(0);
        List<XxlJobInfo> dbJobList = jobInfoService.getJobsByGroupId(xxlJobGroup.getId());
        Map<String, XxlJobInfo> dbJobs = dbJobList.stream()
                .collect(Collectors.toMap(XxlJobInfo::getExecutorHandler, Function.identity(), (existingValue, newValue) -> newValue));
        log.info("dbJobs:{}",dbJobs);
        // 3. 对比并执行操作
        // 3.1 处理新增和更新
        for (Map.Entry<String, XxlJobInfo> entry : codeJobs.entrySet()) {
            String handlerName = entry.getKey();
            XxlJobInfo codeJob = entry.getValue();
            log.info("handlerName:{}",handlerName);
            if (dbJobs.containsKey(handlerName)) {
                // DB中存在，检查是否需要更新
                XxlJobInfo dbJob = dbJobs.get(handlerName);
                // 核心：只对比关键的、由代码控制的属性
                if (isJobInfoChanged(codeJob, dbJob)) {

                    // 将 codeJob 的配置更新到 dbJob 对象上，同时保留 dbJob 的 ID 和触发状态等信息
                    dbJob.setScheduleConf(codeJob.getScheduleConf());
                    dbJob.setScheduleType(codeJob.getScheduleType());
                    dbJob.setJobDesc(codeJob.getJobDesc()); // 也可以同步描述信息
                    dbJob.setAlarmEmail(properties.getExecutor().getAlarmEmail());
                    jobInfoService.updateJobInfo(dbJob);
                    log.info("******* xxl-job auto update jobInfo success! Handler[{}], NewCron[{}]",
                            handlerName, codeJob.getScheduleConf());
                } else {
                    // 如果信息完全一致，则不执行任何操作
                    log.info("Job [{}] configuration is up-to-date. No update needed.", handlerName);
                }
                // 从dbJobs中移除已匹配的，剩下的就是需要删除的
                dbJobs.remove(handlerName);
            } else {
                // DB中不存在，新增
                Integer jobInfoId = jobInfoService.addJobInfo(codeJob);
                log.info("******* xxl-job auto add jobInfo success! JobInfoId[{}], Handler[{}]",
                        jobInfoId, handlerName);
            }
        }

        // 3.2 处理删除
        // 此时dbJobs中剩下的都是代码里已经不存在的“僵尸任务”
        if (!dbJobs.isEmpty()) {
            for (XxlJobInfo jobToDelete : dbJobs.values()) {
                jobInfoService.stopJobInfo(jobToDelete.getId());
                log.warn("******* xxl-job auto remove jobInfo (zombie task) success! Handler[{}]",
                        jobToDelete.getExecutorHandler());
            }
        }
    }
    private boolean isJobInfoChanged(XxlJobInfo codeJob, XxlJobInfo dbJob) {
        // 比较 scheduleType
        if (!codeJob.getScheduleType().equals(dbJob.getScheduleType())) {
            log.info("getScheduleType diff:{},{}",codeJob.getScheduleType(),dbJob.getScheduleType());
            return true;
        }
        // 比较 scheduleConf
        if (!codeJob.getScheduleConf().equals(dbJob.getScheduleConf())) {
            log.info("getScheduleConf diff:{},{}",codeJob.getScheduleConf(),dbJob.getScheduleConf());
            return true;
        }
        // 比较 alarmemail
        if (StringUtils.hasText(properties.getExecutor().getAlarmEmail())&&
                !properties.getExecutor().getAlarmEmail().equals(dbJob.getAlarmEmail())) {
            log.info("getAlarmEmail diff:{},{}",properties.getExecutor().getAlarmEmail(),dbJob.getAlarmEmail());
            return true;
        }




        // 所有核心字段都相同，返回 false
        return false;
    }
    /**
     * 扫描本地所有 @Scheduled 方法，并构建成 XxlJobInfo 的 Map
     * @return Map<handlerName, XxlJobInfo>
     */
    private Map<String, XxlJobInfo> scanLocalJobs() {
        Map<String, XxlJobInfo> codeJobs = new HashMap<>();
        XxlJobGroup xxlJobGroup = jobGroupService.getJobGroup().get(0);

        String[] beanNames = applicationContext.getBeanNamesForAnnotation(Component.class);
        ConfigurableListableBeanFactory beanFactory = (ConfigurableListableBeanFactory) applicationContext.getAutowireCapableBeanFactory();

        for (String beanName : beanNames) {
            BeanDefinition beanDefinition = beanFactory.getBeanDefinition(beanName);
            if ("request".equals(beanDefinition.getScope()) || "session".equals(beanDefinition.getScope())) {
                continue;
            }

            Object bean = applicationContext.getBean(beanName);
            Map<Method, Scheduled> annotatedMethods = MethodIntrospector.selectMethods(bean.getClass(),
                    (MethodIntrospector.MetadataLookup<Scheduled>) method -> AnnotatedElementUtils.findMergedAnnotation(method, Scheduled.class));

            annotatedMethods.forEach((method, scheduled) -> {
                String handlerName = method.getDeclaringClass().getName() + "#" + method.getName();

                // 根据 includes/excludes 过滤
                if (!JobFilterMatcher.shouldInclude(handlerName, properties.getIncludes(), properties.getExcludes())) {
                    log.info("跳过任务 [{}]，不符合 includes/excludes 规则", handlerName);
                    return;
                }

                // 注册到本地执行器
                registJobHandler(handlerName, method);

                XxlJobInfo jobInfo = createXxlJobInfo(xxlJobGroup, scheduled, handlerName);
                codeJobs.put(handlerName, jobInfo);
            });
        }
        return codeJobs;
    }



    /**
     * 构造任务详情对象
     *
     * @param xxlJobGroup 执行器信息
     * @param scheduled   spring注解信息
     * @param handlerName handler名称
     * @return 任务详情对象
     */
    private XxlJobInfo createXxlJobInfo(XxlJobGroup xxlJobGroup, Scheduled scheduled, String handlerName) {
        //目前存在默认配置，后续有需求再修改
        String scheduleType = "CRON";
        String scheduleConf = scheduled.cron();
        // 判断调度类型
        if (!StringUtils.hasText(scheduleConf)) {
            long fixed = scheduled.fixedDelay() == -1L ? scheduled.fixedRate() : scheduled.fixedDelay();
            scheduleType = "FIX_RATE";
            String fixedRateString=scheduled.fixedRateString();
            String fixedDelayString=scheduled.fixedDelayString();
            if(StringUtils.hasText(fixedRateString)){
                if (fixedRateString.contains("${") || fixedRateString.contains("#{")){
                    fixed =Long.parseLong( beanFactory.resolveEmbeddedValue(fixedRateString));
                }
            }
            if(StringUtils.hasText(fixedDelayString)){
                if (fixedDelayString.contains("${") || fixedDelayString.contains("#{")){
                    fixed =Long.parseLong( beanFactory.resolveEmbeddedValue(fixedDelayString));
                }
            }
            //xxljob 的固定速率 是以秒为单位，但是Spring的fixedDelay和fixedRate是以毫秒为单位，所以要转换一下
            scheduleConf = String.valueOf(fixed / 1000<1?1:fixed/1000);
        }else {
            // 判断是否为 Spring EL 表达式
            if (scheduleConf.contains("${") || scheduleConf.contains("#{")) {
                try {
                    // 解析 Spring EL 表达式
                    scheduleConf = beanFactory.resolveEmbeddedValue(scheduleConf);

                } catch (Exception e) {
                    log.error("解析 Spring EL 表达式失败: {}", scheduleConf, e);
                    // 如果解析失败，可以选择抛出异常或使用默认值
                    scheduleConf = "";

                }
            }
        }
        return XxlJobInfo.builder()
                .scheduleType(scheduleType)
                .scheduleConf(scheduleConf)
                .jobGroup(xxlJobGroup.getId())
                .jobDesc(handlerName)
                .author("JobAutoRegister")
                .glueType("BEAN")
                .alarmEmail(properties.getExecutor().getAlarmEmail())
                .executorHandler(handlerName)
                .executorRouteStrategy("FIRST")
                .misfireStrategy("DO_NOTHING")
                .executorBlockStrategy("SERIAL_EXECUTION")
                .executorTimeout(0)
                .executorFailRetryCount(0)
                .glueRemark("GLUE代码初始化")
                .triggerStatus(1)
                .build();
    }




    /**
     * 注册任务到xxl-job上
     *
     * @param handlerName   JobHandler名称
     * @param executeMethod 执行定时任务的方法
     */
    private void registJobHandler(String handlerName, Method executeMethod) {
        executeMethod.setAccessible(true);
        // xxl-job初始化和销毁方法对象，后续有需要再赋值
        Method initMethod = null;
        Method destroyMethod = null;
        //获取方法的Bean对象
        Object bean = applicationContext.getBean(executeMethod.getDeclaringClass());
        XxlJobExecutor.registJobHandler(handlerName, new MethodJobHandler(bean, executeMethod, initMethod, destroyMethod));
    }

}

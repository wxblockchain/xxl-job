package com.wxbc.job.auto.samples.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @author chenyong
 * @since 2023/04/19 10:14
 */
@Slf4j
@Component
public class XxlJobAutoSamplesJob {

    /**
     * 固定速度(FIX_RATE)
     */
    @Scheduled(fixedRate = 1000*10)
    public void fixedRateJob2() {
        log.info("fixedRateJob executor success!");
    }


    /**
     * CORN
     */
    @Scheduled(cron = "0/50 * * * * ?")
    public void cronJob2() {
        log.info("cronJob executor success!");
    }

    @Scheduled(cron = "${cou.mail.job.cron:0/30 * * * * ? }")
    public void elcronJob() {
        log.info("el cronJob executor success!");
    }


    @Scheduled(fixedDelayString = "${a.b:60000}")
    public void test3() {
        log.info("test3");
    }

    @Scheduled(fixedRateString = "${a.b:60000}")
    public void test4() {
        log.info("test4");
    }


}

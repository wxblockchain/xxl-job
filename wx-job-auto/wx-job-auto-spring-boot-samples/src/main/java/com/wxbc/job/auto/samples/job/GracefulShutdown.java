package com.wxbc.job.auto.samples.job;

import com.xxl.job.core.executor.XxlJobExecutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

@Component
public class GracefulShutdown implements ApplicationListener<ContextClosedEvent> {

    @Autowired(required = false) // required = false 避免在没有xxljob的环境报错
    private XxlJobExecutor xxlJobExecutor;

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        if (xxlJobExecutor != null) {
            // 这是关键步骤
            xxlJobExecutor.destroy();
            System.out.println("XXL-JOB executor has been destroyed gracefully.");
        }
    }
}

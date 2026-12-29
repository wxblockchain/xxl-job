package com.wxbc.xxl.job.auto.core.log;

import com.xxl.job.core.context.XxlJobContext;
import com.xxl.job.core.context.XxlJobHelper;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.filter.AbstractFilter;
@Plugin(name = "XxljobLogFilter", category = "Core", elementType = "filter", printObject = true)
public class XxljobLogFilter extends AbstractFilter {

    @Override
    public Result filter(LogEvent event) {
        // 自定义条件逻辑
        XxlJobContext xxlJobContext = XxlJobContext.getXxlJobContext();

        if (XxlJobHelper.getJobId() == -1||xxlJobContext==null) {
            return Result.ACCEPT;
        }else{
            if(event.getLevel() == Level.ERROR){
                XxlJobHelper.log(event.getThrown());
            }else{
                XxlJobHelper.log(event.getMessage().getFormattedMessage());
            }
            String spa=System.getProperties().getProperty("spring.profiles.active");
            String env=System.getProperties().getProperty("env");
            if( "prod".equals(env)|| "prod".equals(spa)){
                return Result.DENY;
            }
            return Result.ACCEPT;
        }
    }
    @PluginFactory
    public static XxljobLogFilter createFilter() {

        return new XxljobLogFilter();
    }
}

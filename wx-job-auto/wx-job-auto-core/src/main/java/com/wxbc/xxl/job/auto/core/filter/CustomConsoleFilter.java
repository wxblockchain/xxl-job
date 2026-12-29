package com.wxbc.xxl.job.auto.core.filter;

import com.xxl.job.core.context.XxlJobContext;
import com.xxl.job.core.context.XxlJobHelper;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.filter.AbstractFilter;
@Plugin(name = "CustomConsoleFilter", category = "Core", elementType = "filter", printObject = true)
public class CustomConsoleFilter extends AbstractFilter {
    // 添加构造函数
//    private CustomConsoleFilter(Filter.Result onMatch, Filter.Result onMismatch) {
//        super(onMatch, onMismatch);
//    }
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
                return Result.ACCEPT;
            }
            return Result.DENY;
        }
    }
    @PluginFactory
    public static CustomConsoleFilter createFilter() {

        return new CustomConsoleFilter();
    }
}

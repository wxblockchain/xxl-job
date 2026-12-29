//package com.wxbc.xxl.job.auto.core.log;
//
//import com.xxl.job.core.context.XxlJobContext;
//import com.xxl.job.core.context.XxlJobHelper;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.logging.log4j.Level;
//import org.apache.logging.log4j.core.Filter;
//import org.apache.logging.log4j.core.Layout;
//import org.apache.logging.log4j.core.LogEvent;
//import org.apache.logging.log4j.core.appender.AbstractAppender;
//import org.apache.logging.log4j.core.config.plugins.Plugin;
//import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
//import org.apache.logging.log4j.core.config.plugins.PluginElement;
//import org.apache.logging.log4j.core.config.plugins.PluginFactory;
//import org.apache.logging.log4j.core.layout.PatternLayout;
//
//import java.io.Serializable;
//
//@Plugin(name = "My", category = "Core", elementType = "appender", printObject = true)
//@Slf4j
//public class MyAppender extends AbstractAppender {
//
//
//    /* 构造函数 */
//    public MyAppender(String name, Filter filter, Layout<? extends Serializable> layout, boolean ignoreExceptions) {
//        super(name, filter, layout, ignoreExceptions);
//    }
//
//    @Override
//    public void append(LogEvent event) {
//        XxlJobContext xxlJobContext = XxlJobContext.getXxlJobContext();
//
//
//        if(xxlJobContext==null){
//            System.out.println( event.getMessage().getFormattedMessage());
//            log.error("xxlJobContext is null");
//            return;
//        }
//        if(event.getLevel() == Level.ERROR){
//
//            XxlJobHelper.log(event.getThrown());
//        }else{
//
//            XxlJobHelper.log(event.getMessage().getFormattedMessage());
//        }
//    }
//
//    /*  接收配置文件中的参数 */
//    @PluginFactory
//    public static MyAppender createAppender(@PluginAttribute("name") String name,
//
//                                            @PluginElement("Filter") final Filter filter,
//                                            @PluginElement("Layout") Layout<? extends Serializable> layout,
//                                            @PluginAttribute("ignoreExceptions") boolean ignoreExceptions) {
//        if (name == null) {
//            LOGGER.error("no name defined in conf.");
//            return null;
//        }
//        if (layout == null) {
//            layout = PatternLayout.createDefaultLayout();
//        }
//
//        return new MyAppender(name, filter, layout, ignoreExceptions);
//    }
//
//
//
//
//}

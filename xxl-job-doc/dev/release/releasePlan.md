#  迭代v0.0.2

## 组件版本号

xxl-job-admin: release.0.0.3_2026-01-12-15-31-18

## 交付组件

xxl-job-admin,部署2个节点

#  迭代v0.0.1

## 组件版本号

xxl-job-admin: release.0.0.2_2025-07-11-13-52-43

## 交付组件

xxl-job-admin,部署2个节点

## sql变更

注意:程序需要删除权限的用户权限

https://git.i.wxblockchain.com/Everest/infrastructure/xxl-job/src/xxl-job/blob/release.0.0.2/xxl-job-admin/src/main/resources/sql/V001__update_ddl.sql

## 配置变更

nacos group:  common-infrastructure
nacos dataId: xxl-job-admin.properties

```properties
### web
server.port=8899


### actuator
management.server.base-path=/actuator
management.health.mail.enabled=false
management.metrics.tags.application=xxl-job-admin
### resources
spring.mvc.servlet.load-on-startup=0
spring.mvc.static-path-pattern=/static/**
spring.web.resources.static-locations=classpath:/static/

### freemarker
spring.freemarker.templateLoaderPath=classpath:/templates/
spring.freemarker.suffix=.ftl
spring.freemarker.charset=UTF-8
spring.freemarker.request-context-attribute=request
spring.freemarker.settings.number_format=0.##########
spring.freemarker.settings.new_builtin_class_resolver=safer

### mybatis
mybatis.mapper-locations=classpath:/mybatis-mapper/*Mapper.xml
#mybatis.type-aliases-package=com.xxl.job.admin.core.model

### xxl-job, datasource,生产需修改
spring.datasource.url=jdbc:mysql://mysql-svc.public-server:3306/xxl_job_admin_perf?useUnicode=true&characterEncoding=UTF-8&autoReconnect=true&serverTimezone=Asia/Shanghai
spring.datasource.username=xxljobperf
spring.datasource.password=<REDACTED>
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver



### xxl-job, email
spring.mail.host=smtp.qiye.aliyun.com
spring.mail.port=465
spring.mail.username=its@wxblockchain.com
spring.mail.from=its@wxblockchain.com
spring.mail.password=<REDACTED>
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
spring.mail.properties.mail.smtp.socketFactory.class=javax.net.ssl.SSLSocketFactory

### xxl-job, access token
xxl.job.accessToken=<REDACTED>

### xxl-job, i18n (default is zh_CN, and you can choose "zh_CN", "zh_TC" and "en")
xxl.job.i18n=zh_CN

## xxl-job, triggerpool max size
xxl.job.triggerpool.fast.max=200
xxl.job.triggerpool.slow.max=100

### xxl-job, log retention days
xxl.job.logretentiondays=30
#logging.level.com.xxl.job.admin.dao=debug
```





## 账户权限

性能环境域名参考:

https://xxljobperf.i.wxblockchain.com/

默认登录账号 “admin/[REDACTED]”
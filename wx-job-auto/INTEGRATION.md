# wx-job-auto 接入文档

本文档旨在指导用户如何将 `wx-job-auto` 集成到 Spring Boot 项目中，并利用 Spring 的 `@Scheduled` 注解定义定时任务，同时实现与 XXL-JOB 的兼容。

## 1. 项目依赖

首先，在您的 Spring Boot 项目的 `pom.xml` 文件中添加 `wx-job-auto-spring-boot-starter` 的依赖（已发布到 Maven Central）：

```xml
<dependency>
    <groupId>com.wxblockchain</groupId>
    <artifactId>wx-job-auto-spring-boot-starter</artifactId>
    <version>1.1.2</version>
</dependency>
```

Starter 已传递依赖 `com.wxblockchain:wx-job-auto-core` 和 `com.xuxueli:xxl-job-core`。Java 包名保持 `com.wxbc.xxl.job.auto.*`，与 Maven groupId 无关。

## 2. 配置

在您的 Spring Boot 配置文件（如 `application.properties` 或 `application.yml`）中添加 XXL-JOB 相关的配置。这些配置与标准的 XXL-JOB 执行器配置相同。

**application.properties 示例:**

```properties
# XXL-JOB Admin 地址与登录账号（用于自动注册执行器、同步任务）
xxl.job.admin.addresses=http://localhost:8080/xxl-job-admin
xxl.job.admin.username=${XXL_JOB_ADMIN_USERNAME}
xxl.job.admin.password=${XXL_JOB_ADMIN_PASSWORD}
xxl.job.enable=true
# XXL-JOB 执行器配置
xxl.job.executor.appname=your-app-name
xxl.job.executor.access-token=${XXL_JOB_ACCESS_TOKEN}

xxl.job.executor.logpath=/app/xxljoblogs/xxl-job/jobhandler
xxl.job.executor.logretentiondays=30
```

**application.yml 示例:**

```yaml
xxl:
  job:
    enable: true
    admin:
      addresses: http://localhost:8080/xxl-job-admin
      username: ${XXL_JOB_ADMIN_USERNAME}
      password: ${XXL_JOB_ADMIN_PASSWORD}
    executor:
      appname: your-app-name
      access-token: ${XXL_JOB_ACCESS_TOKEN}
      logpath: /app/xxljoblogs/xxl-job/jobhandler
      logretentiondays: 30
```

请根据您的实际情况修改 `xxl.job.admin.addresses` 和 `xxl.job.executor.appname`。

## 2.1 配置项说明

以下是 `xxl-job-auto` 相关的配置项详细说明：

*   `xxl.job.admin.addresses`: XXL-JOB Admin 的地址。如果您的 Admin 部署在多个节点上，可以使用逗号分隔多个地址。
*   `xxl.job.admin.username` / `xxl.job.admin.password`: 调用 Admin 接口（自动注册执行器、同步任务）使用的登录账号，请用环境变量或占位符注入，不要写入仓库。
*   `xxl.job.includes` / `xxl.job.excludes`: 任务包含/排除规则，支持通配符（格式 `com.example.job.MyJob#*` 或 `com.example.job.*#methodName`）；`excludes` 优先，`includes` 为空时默认包含全部 `@Scheduled` 方法。
*   `xxl.job.executor.appname`: 执行器的应用名称。这个名称会在 XXL-JOB Admin 界面中显示，用于标识不同的执行器应用。请确保每个执行器的 `appname` 是唯一的。
*   `xxl.job.executor.ip`: 执行器的 IP 地址。通常情况下，可以留空，系统会自动获取本机 IP。如果您的服务器有多个网卡或需要指定特定的 IP，可以在这里配置。
*   `xxl.job.executor.port`: 执行器的端口号。默认9999,执行器会监听此端口，用于接收 XXL-JOB Admin 的调度请求。请确保此端口在服务器上是开放且未被占用的。
*   `xxl.job.executor.logpath`: 执行器任务日志的存储路径。任务执行的日志会写入到此目录下。
*   `xxl.job.executor.logretentiondays`: 执行器任务日志的保留天数。超过此天数的日志将被自动清理。
*   `xxl.job.executor.access-token`: 与 Admin 通信的 AccessToken，需与部署的 XXL-JOB 配置一致；不要写入仓库。
*   `xxl.job.executor.group-name` / `title` / `alarm-email`: 自动注册的执行器分组名、显示名称与任务告警邮箱。

## 3. 定义定时任务

`xxl-job-auto` 允许您使用 Spring 自带的 `@Scheduled` 注解来定义定时任务。您只需要在 Spring Bean 中使用 `@Scheduled` 注解标记您的方法即可。

以下是一个示例：

```java
package com.yourcompany.yourapp.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SampleJob {

    /**
     * 固定速度执行的任务 (fixedRate)
     */
    @Scheduled(fixedRate = 10000)
    public void fixedRateSampleJob() {
        log.info("fixedRateSampleJob executed successfully!");
    }

    /**
     * Cron 表达式执行的任务
     */
    @Scheduled(cron = "0/10 * * * * ?")
    public void cronSampleJob() {
        log.info("cronSampleJob executed successfully!");
    }
}
```

请注意：

*   您的 Job 类需要是一个 Spring Bean，例如使用 `@Component` 或其他 Spring 注解进行标记。
*   使用 `@Scheduled` 注解标记需要执行的定时任务方法。
*   `xxl-job-auto` 会自动扫描带有 `@Scheduled` 注解的方法，并将其注册到 XXL-JOB 执行器中。

## 4. 启动应用

启动您的 Spring Boot 应用。`xxl-job-auto` 会在应用启动时自动完成 XXL-JOB 执行器的初始化和任务注册。

## 5. 在 XXL-JOB Admin 中管理任务

应用启动并成功注册任务后，您可以在 XXL-JOB Admin 界面中看到您的 `@Scheduled` 任务。任务 handler 名为 `全限定类名#方法名`（例如 `com.example.MyJob#fixedRateSampleJob`）。您可以在 Admin 界面中对这些任务进行管理，如启动、停止、修改调度配置等。应用重启后会以代码中的调度配置为准做全量同步：新增、更新调度配置，并停用代码中已删除的任务。

## 6. 注意事项

*   确保您的 Spring Boot 应用中启用了定时任务功能，例如在主应用类上添加 `@EnableScheduling` 注解（如果您的 Spring Boot 版本没有自动启用）。
*   `xxl-job-auto` 兼容 `@Scheduled` 的 `fixedRate`, `cron` 等属性。
*   任务的参数和返回值处理可能需要根据您的具体需求进行调整。

希望这份文档能帮助您顺利接入 `xxl-job-auto`。

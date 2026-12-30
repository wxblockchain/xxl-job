# xxl-job

XXL-JOB 定时任务组件仓库，包含 XXL-JOB 调度平台与 `wx-job-auto` SDK。

## 目录结构

| 目录 | 说明 |
| --- | --- |
| [`xxl-job/`](xxl-job) | XXL-JOB 分布式任务调度平台（`xxl-job-admin` 调度中心、`xxl-job-core`、执行器示例等），详见 [xxl-job/README.md](xxl-job/README.md) |
| [`wx-job-auto/`](wx-job-auto) | Spring `@Scheduled` 与 XXL-JOB 灵活切换的 Spring Boot Starter SDK，用法见 [wx-job-auto/README.md](wx-job-auto/README.md) |
| [`xxl-job-doc/`](xxl-job-doc) | 版本迭代与发布文档，见 [dev/release/releasePlan.md](xxl-job-doc/dev/release/releasePlan.md) |

## wx-job-auto SDK

已发布到 Maven Central（groupId `com.wxblockchain`）：

```xml
<dependency>
    <groupId>com.wxblockchain</groupId>
    <artifactId>wx-job-auto-spring-boot-starter</artifactId>
    <version>1.1.2</version>
</dependency>
```

- 核心包：`com.wxblockchain:wx-job-auto-core`
- 用 `@Scheduled` 写任务，`xxl.job.enable=true` 时自动注册到 XXL-JOB，关闭时走 Spring 原生调度
- Java 包名保持 `com.wxbc.xxl.job.auto.*`，与 Maven groupId 无关
- 配置示例、任务写法、发布脚本（`wx-job-auto/publish-central.sh`）见 [wx-job-auto/README.md](wx-job-auto/README.md)

## 构建

- `wx-job-auto`：JDK 8 + Maven 3.8+，`cd wx-job-auto && mvn -B package`
- `xxl-job`：`cd xxl-job && mvn -B package`（详见 `xxl-job/pom.xml` 与 `xxl-job/doc/`）

## License

- `xxl-job/` 遵循其原有许可证，见 [xxl-job/LICENSE](xxl-job/LICENSE)
- `wx-job-auto/` 使用 Apache License 2.0

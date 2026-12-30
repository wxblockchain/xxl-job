# wx-job-auto

让 Spring Boot 定时任务（`@Scheduled`）与 XXL-JOB 灵活切换的 Starter。

- `xxl.job.enable=false`（默认）：走 Spring 原生 `@Scheduled` 调度，不接入 XXL-JOB
- `xxl.job.enable=true`：禁用 Spring 内置调度，把 `@Scheduled` 任务自动注册到 XXL-JOB，由 XXL-JOB Admin 统一调度管理

## 引入依赖

已发布到 Maven Central（groupId `com.wxblockchain`）：

```xml
<dependency>
    <groupId>com.wxblockchain</groupId>
    <artifactId>wx-job-auto-spring-boot-starter</artifactId>
    <version>1.1.2</version>
</dependency>
```

- Starter 已传递依赖 `com.wxblockchain:wx-job-auto-core` 和 `com.xuxueli:xxl-job-core`，无需重复引入
- 只需要核心能力时可单独依赖 `com.wxblockchain:wx-job-auto-core`
- Java 包名保持不变：`com.wxbc.xxl.job.auto.*`（与 Maven groupId 无关，`import` 用这个）

## 配置

在 `application.yml`（或 `application.properties`）中配置：

```yaml
xxl:
  job:
    enable: true
    includes: []
    excludes: []
    admin:
      addresses: http://localhost:8080/xxl-job-admin
      username: ${XXL_JOB_ADMIN_USERNAME}
      password: ${XXL_JOB_ADMIN_PASSWORD}
    executor:
      appname: ${spring.application.name}
      group-name: my-group
      title: ${spring.application.name}
      address-type: 0
      address-list:
      ip:
      port: 0
      logpath: ./jobhandler
      logretentiondays: 3
      access-token: ${XXL_JOB_ACCESS_TOKEN}
      alarm-email:
```

配置项说明：

| 配置项 | 说明 |
| --- | --- |
| `xxl.job.enable` | 是否启用 XXL-JOB 接入；`true` 时禁用 Spring 内置调度并同步任务到 XXL-JOB |
| `xxl.job.includes` | 包含的任务规则，支持通配符，格式 `com.example.job.MyJob#*` 或 `com.example.job.*#methodName`；为空时默认包含全部 `@Scheduled` 方法 |
| `xxl.job.excludes` | 排除的任务规则，格式同上，优先级高于 `includes` |
| `xxl.job.admin.addresses` | XXL-JOB Admin 地址，多地址用逗号分隔 |
| `xxl.job.admin.username` / `password` | 调用 Admin 接口（自动注册执行器、同步任务）使用的登录账号；建议用环境变量/占位符注入，不要写入仓库 |
| `xxl.job.executor.appname` | 执行器 AppName，在 Admin 中唯一标识一个应用 |
| `xxl.job.executor.group-name` | 自动注册的执行器分组名 |
| `xxl.job.executor.title` | 执行器显示名称 |
| `xxl.job.executor.address-type` | 执行器地址类型：`0` 自动注册（默认），`1` 手动录入 |
| `xxl.job.executor.address-list` | `address-type=1` 时手动录入的执行器地址，多地址用逗号分隔 |
| `xxl.job.executor.ip` / `port` | 执行器 IP 与端口（可留空自动获取） |
| `xxl.job.executor.logpath` | 执行器任务日志目录 |
| `xxl.job.executor.logretentiondays` | 执行器日志保留天数 |
| `xxl.job.executor.access-token` | 与 Admin 通信的 AccessToken，需与部署的 XXL-JOB 配置一致；不要写入仓库 |
| `xxl.job.executor.alarm-email` | 任务告警邮箱（同步到任务配置） |

## 定义任务

在 Spring Bean 中用 `@Scheduled` 声明定时任务即可：

```java
@Slf4j
@Component
public class SampleJob {

    /** Cron 表达式任务 */
    @Scheduled(cron = "0/10 * * * * ?")
    public void cronJob() {
        log.info("cronJob executed");
    }

    /** 固定速率（毫秒） */
    @Scheduled(fixedRate = 10000)
    public void fixedRateJob() {
        log.info("fixedRateJob executed");
    }

    /** 固定间隔（毫秒） */
    @Scheduled(fixedDelay = 30000)
    public void fixedDelayJob() {
        log.info("fixedDelayJob executed");
    }
}
```

说明：

- `@Scheduled` 方法所在类需要是 Spring Bean（如 `@Component`）
- 启用 XXL-JOB 后，任务自动以 `全限定类名#方法名` 作为 handler 名注册到 XXL-JOB
- `cron` 原样同步；`fixedRate` / `fixedDelay` 由毫秒换算为秒（最小 1 秒），调度类型为 `FIX_RATE`
- 应用启动完成后全量同步代码里的任务：不存在的新增、调度配置变化的更新、代码中已删除的任务在 Admin 中停用
- 与其他 Spring Boot 定时任务一样，在主类上使用 `@EnableScheduling`（参考 `wx-job-auto-spring-boot-samples` 中的示例工程）

## 构建与发布

- JDK 8、Maven 3.8+；版本号取根 `pom.xml` 的 `<revision>`（当前 `1.1.2`）
- 本地构建：`mvn -B -DskipTests package`
- 模块：`wx-job-auto-core`、`wx-job-auto-spring-boot-starter`、`wx-job-auto-spring-boot-samples`
- 发布到 Maven Central：
  - 云效流水线 / Linux：`bash publish-central.sh`，需要环境变量 `CENTRAL_USER`、`CENTRAL_PASS`（Sonatype Central Portal User Token）、`SIGNING_KEY_BASE64`（GPG 私钥 ASCII armor 的 base64）、`SIGNING_PASSWORD`（私钥口令，无口令可留空）
  - Windows 本地：`publish-central.ps1`
  - 脚本会在临时目录中把 `<groupId>com.wxbc.wx-base` 替换为 `<groupId>com.wxblockchain` 后执行 `mvn -Pcentral clean deploy`；发布不可撤回，同版本不能覆盖，发布前确认 `<revision>` 版本已递增

更多说明见 [INTEGRATION.md](INTEGRATION.md)（接入文档）和 [TECHNICAL_DEEP_DIVE.md](TECHNICAL_DEEP_DIVE.md)（实现原理）。

## License

Apache License 2.0

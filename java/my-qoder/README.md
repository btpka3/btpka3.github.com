# Qoder Agent SDK × Spring Boot 4

最小命令行示例：Spring Boot 启动后，使用 Qoder **CLI Agent SDK Java** 发起一次请求，把模型返回的 `Hello, world!` 打印到终端，然后退出。不启动 Web 服务。

- Java 21、Gradle Wrapper 9.2.0、Spring Boot 4.0.0（与仓库的 `first-spring-boot4` 示例一致）
- Maven Central 依赖：`com.qoder.sdk:qoder-agent-sdk:0.3.0`（不是 Cloud Agents SDK）

## 运行

示例按以下顺序读取 [Qoder Personal Access Token](https://docs.qoder.com/zh/cli/sdk/authentication)：

1. `QODER_PERSONAL_ACCESS_TOKEN` 有非空白内容时直接使用，不读取文件。
2. 否则从 `QODER_PERSONAL_ACCESS_TOKEN_FILE` 指定的文件读取；未指定路径时，读取 `~/.my-qoder-token`。

文件应为 UTF-8 文本，只包含 PAT（末尾可以有换行）。不要把实际 Token 写入源码或提交到 Git。

```bash
# 使用默认的 ~/.my-qoder-token：
./gradlew bootRun

# 或指定其他 PAT 文件（不设置 QODER_PERSONAL_ACCESS_TOKEN）：
QODER_PERSONAL_ACCESS_TOKEN_FILE="$HOME/.config/qoder/pat" ./gradlew bootRun
```

示例使用 SDK 的 daemon 模式。支持的平台上，SDK 默认下载并校验其锁定的 `qodercli 1.1.111`。如果要改用支持 SDK daemon 的本机 CLI，可在运行前设置 `QODERCLI_PATH` 为可执行文件的绝对路径。

未指定模型时沿用 CLI 默认值；如果默认模型不在当前账号的目录中，用 `QODER_MODEL` 环境变量指定可用的模型 ID。

```text
Hello, world!
```

## 构建和测试

```bash
./gradlew test bootJar
java -jar build/libs/my-qoder-0.0.1-SNAPSHOT.jar
```

`test` 检查 Spring 配置和 PAT 读取逻辑，不调用模型，也不需要真实 Token；运行 JAR 与 `bootRun` 的认证要求相同。

官方文档：[Agent SDK 概述](https://docs.qoder.com/zh/cli/sdk/overview) · [Java API 参考](https://docs.qoder.com/zh/cli/sdk/references-java)

# SPEC.md - test-ipDisplay

## 1. 项目概述

- **项目名称**: test-ipDisplay (JOSP-ipDisplay)
- **项目类型**: Spring Boot Web 应用
- **核心功能**: 基于 ip2region 离线库的 IP 地址地理位置查询工具，提供 REST API 与命令行演示

## 2. 技术栈

| 组件 | 版本 |
|------|------|
| Spring Boot | 4.2.1 |
| Java | 25 |
| ip2region | 3.3.8 |

## 3. 功能规格

### 3.1 核心功能

- **离线 IP 查询**: 使用 ip2region xdb 数据库进行离线 IP 地理位置查询（国家 / 省份 / 城市 / 运营商）
- **REST 接口**:
  - `GET /api/ip/{ip}`：路径参数查询
  - `GET /api/ip/query?ip=`：查询参数查询
  - 错误映射：非法/空 IP → 400；xdb 缺失或加载失败 → 503；其他查询失败 → 500
- **命令行演示**: `demo/testIp.java` 复用 `Ip2RegionService`，日志走 SLF4J
- **配置项**: `application.properties` 的 `ip2region.xdb-path` 指定 xdb 文件路径；xdb 文件不入库（`.gitignore` 忽略 `*.xdb`，获取方式见 README）

### 3.2 项目结构

```
src/main/java/wo1261931780/JOSPipDisplay/
├── JospIpDisplayApplication.java   # 启动类
├── demo/testIp.java                # 命令行演示
├── domain/IpLocation.java          # 查询结果模型
├── service/
│   ├── IpQueryService.java         # 查询接口
│   ├── Ip2RegionService.java       # ip2region 封装 / xdb 加载
│   └── IpDataUnavailableException.java
├── util/IpValidator.java           # IP 合法性校验
└── web/IpController.java           # REST 接口
src/main/resources/application.properties
```

## 4. 测试

- `mvn test`：`IpControllerTest`(10 MockMvc) / `IpValidatorTest`(20) / `IpLocationTest`(3) / `Ip2RegionServiceTest`(3) / contextLoads(1)，共 37 个用例，不依赖 xdb 文件与外部网络。
- 测试通过 mock 查询服务隔离离线库；本地运行前需按 README 下载 ip2region.xdb 放到配置路径。

## 5. 配置信息

- **Java 版本**: 25
- **端口**: 默认 8080
- **打包方式**: JAR（`mvn package`）

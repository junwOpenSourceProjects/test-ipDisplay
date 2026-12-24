# 🌍 JOSP-IPDisplay - IP 地址地理位置查询工具

![Java](https://img.shields.io/badge/Java-25-orange?logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-brightgreen?logo=springboot)
![ip2region](https://img.shields.io/badge/ip2region-3.3.8-blue)
![License](https://img.shields.io/badge/License-MIT-blue)

## 📖 项目简介

基于 [ip2region](https://github.com/lionsoul2014/ip2region) 离线库（xdb）的 IPv4 地理位置查询服务，提供命令行演示与 Spring Web REST 接口，支持查询国家、区域、省份、城市、运营商信息，查询过程无需联网。

## 🛠️ 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 25 | 编程语言 |
| Spring Boot | 4.2.1 | Web 框架（`spring-boot-starter-web`） |
| ip2region | 3.3.8 | 离线 IP 库 |
| SLF4J + Logback | Spring Boot 默认 | 日志 |

## 📦 离线库文件获取与放置

`ip2region.xdb` 体积约 10.6MB，**不纳入版本控制**（`.gitignore` 已忽略 `*.xdb`），克隆仓库后需自行下载并按以下路径放置：

```
src/main/java/wo1261931780/JOSPipDisplay/demo/ip2region.xdb
```

从 ip2region 官方仓库下载（IPv4 离线库，需与 ip2region 3.x 兼容）：

```bash
curl -L -o src/main/java/wo1261931780/JOSPipDisplay/demo/ip2region.xdb \
  https://github.com/lionsoul2014/ip2region/raw/master/data/ip2region.xdb
```

也可从 [ip2region Releases](https://github.com/lionsoul2014/ip2region/releases) 下载后改名放置。如需放到其他位置，修改 `src/main/resources/application.properties` 中的 `ip2region.xdb-path` 即可：

```properties
ip2region.xdb-path=src/main/java/wo1261931780/JOSPipDisplay/demo/ip2region.xdb
```

> 离线库在首次查询时懒加载到内存，文件缺失不会阻止应用启动；查询时会返回 HTTP 503 并在错误信息中提示文件路径。

## 🚀 快速开始

```bash
# 运行 Web 服务（默认端口 8080）
mvn spring-boot:run

# 或运行命令行演示（可传 IP 参数）
mvn -q compile
mvn -q org.codehaus.mojo:exec-maven-plugin:3.5.0:java \
  -Dexec.mainClass=wo1261931780.JOSPipDisplay.demo.testIp \
  -Dexec.args="74.48.4.5"
```

## 🔌 REST API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/ip/{ip}` | 路径参数查询，例如 `/api/ip/74.48.4.5` |
| GET | `/api/ip/query?ip={ip}` | 查询参数查询，例如 `/api/ip/query?ip=74.48.4.5` |

成功响应（200）：

```bash
curl http://localhost:8080/api/ip/74.48.4.5
```

```json
{
  "ip": "74.48.4.5",
  "country": "加拿大",
  "area": "",
  "province": "安大略",
  "city": "多伦多",
  "isp": "Telus",
  "raw": "加拿大|0|安大略|多伦多|Telus"
}
```

错误响应：

| HTTP 状态码 | 场景 | 响应示例 |
|-------------|------|----------|
| 400 | IP 为空、格式非法（仅支持 IPv4）或缺少 `ip` 参数 | `{"error":"IP 地址格式不合法，仅支持 IPv4: not-an-ip"}` |
| 503 | 离线库文件缺失或加载失败 | `{"error":"IP 数据库文件不存在: ..."}` |
| 500 | 查询过程出现未预期异常 | `{"error":"查询 IP 失败: ..."}` |

## 🧪 运行测试

```bash
mvn -q test
```

测试全部为纯单元测试 / MockMvc standalone 测试（Mock 查询服务），**不依赖真实 `ip2region.xdb` 文件，也不访问外部网络**，覆盖：

- `IpControllerTest`：合法 IP 查询结果、非法/越界/空白 IP、缺少参数、离线库缺失（503）、服务异常映射
- `IpValidatorTest`：IPv4 合法性校验
- `IpLocationTest`：ip2region region 字符串解析
- `Ip2RegionServiceTest`：非法 IP 拦截、离线库文件缺失处理

## 📁 项目结构

```
test-ipDisplay/
├── src/main/java/wo1261931780/JOSPipDisplay/
│   ├── JospIpDisplayApplication.java      # Spring Boot 启动类
│   ├── domain/IpLocation.java             # 查询结果模型 + region 解析
│   ├── service/
│   │   ├── IpQueryService.java            # 查询服务接口
│   │   ├── Ip2RegionService.java          # ip2region 离线库实现（懒加载）
│   │   └── IpDataUnavailableException.java
│   ├── util/IpValidator.java              # IPv4 格式校验
│   ├── web/IpController.java              # REST 接口与异常映射
│   └── demo/
│       ├── testIp.java                    # 命令行演示
│       └── ip2region.xdb                  # 本地离线库（不入库，按上文下载）
├── src/main/resources/application.properties
├── src/test/java/wo1261931780/JOSPipDisplay/  # 单元测试与 MockMvc 测试
└── pom.xml
```

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

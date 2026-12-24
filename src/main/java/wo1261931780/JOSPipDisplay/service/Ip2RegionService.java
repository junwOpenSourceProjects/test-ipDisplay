package wo1261931780.JOSPipDisplay.service;

import jakarta.annotation.PreDestroy;
import java.nio.file.Files;
import java.nio.file.Path;
import org.lionsoul.ip2region.xdb.Searcher;
import org.lionsoul.ip2region.xdb.Version;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import wo1261931780.JOSPipDisplay.domain.IpLocation;
import wo1261931780.JOSPipDisplay.util.IpValidator;

/**
 * 基于 ip2region 离线库（xdb）的 IP 地理位置查询实现。
 *
 * <p>离线库在首次查询时按配置路径懒加载到内存（{@link Searcher#newWithBuffer}），
 * 加载后线程安全；文件缺失不会阻止应用启动，只会在查询时抛出
 * {@link IpDataUnavailableException}。
 */
@Service
public class Ip2RegionService implements IpQueryService {

    public static final String DEFAULT_DB_PATH = "src/main/java/wo1261931780/JOSPipDisplay/demo/ip2region.xdb";

    private static final Logger log = LoggerFactory.getLogger(Ip2RegionService.class);

    private final String dbPath;
    private volatile Searcher searcher;

    public Ip2RegionService(@Value("${ip2region.xdb-path:" + DEFAULT_DB_PATH + "}") String dbPath) {
        this.dbPath = dbPath;
    }

    @Override
    public IpLocation query(String ip) {
        IpValidator.requireValid(ip);
        try {
            String region = searcher().search(ip);
            return IpLocation.fromRegion(ip, region);
        } catch (IpDataUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("查询 IP 失败: " + ip, e);
        }
    }

    public String getDbPath() {
        return dbPath;
    }

    private Searcher searcher() {
        Searcher local = this.searcher;
        if (local != null) {
            return local;
        }
        synchronized (this) {
            if (this.searcher == null) {
                this.searcher = loadSearcher();
            }
            return this.searcher;
        }
    }

    private Searcher loadSearcher() {
        Path path = Path.of(dbPath);
        if (!Files.isRegularFile(path)) {
            throw new IpDataUnavailableException(
                    "IP 数据库文件不存在: " + path + "，请按 README 下载 ip2region.xdb 并放到该路径，或通过 ip2region.xdb-path 配置");
        }
        try {
            var content = Searcher.loadContentFromFile(path.toString());
            Searcher created = Searcher.newWithBuffer(Version.IPv4, content);
            log.info("已加载 ip2region 离线库: {}", path.toAbsolutePath());
            return created;
        } catch (Exception e) {
            throw new IpDataUnavailableException("加载 IP 数据库失败: " + path, e);
        }
    }

    @PreDestroy
    public void close() {
        Searcher local = this.searcher;
        if (local != null) {
            try {
                local.close();
            } catch (Exception e) {
                log.warn("关闭 ip2region Searcher 失败", e);
            } finally {
                this.searcher = null;
            }
        }
    }
}

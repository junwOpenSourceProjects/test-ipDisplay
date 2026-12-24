package wo1261931780.JOSPipDisplay.demo;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import wo1261931780.JOSPipDisplay.domain.IpLocation;
import wo1261931780.JOSPipDisplay.service.Ip2RegionService;

/**
 * ip2region 离线查询命令行演示。
 *
 * <p>离线库路径优先取 JVM 参数 -Dip2region.xdb-path=...，默认与 application.properties 一致。
 * 可通过命令行第一个参数指定要查询的 IP，默认 74.48.4.5。
 */
public class testIp {

    private static final Logger log = LoggerFactory.getLogger(testIp.class);

    public static void main(String[] args) {
        String dbPath = System.getProperty("ip2region.xdb-path", Ip2RegionService.DEFAULT_DB_PATH);
        String ip = args.length > 0 ? args[0] : "74.48.4.5";
        Ip2RegionService service = new Ip2RegionService(dbPath);
        try {
            long start = System.nanoTime();
            IpLocation location = service.query(ip);
            long cost = TimeUnit.NANOSECONDS.toMicros(System.nanoTime() - start);
            log.info("{ip: {}, region: {}, took: {} μs}", location.ip(), location.raw(), cost);
        } catch (RuntimeException e) {
            log.error("failed to search({}): {}", ip, e.getMessage(), e);
        } finally {
            service.close();
        }
    }
}

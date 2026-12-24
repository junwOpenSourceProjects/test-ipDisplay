package wo1261931780.JOSPipDisplay.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * 不依赖真实 ip2region.xdb 文件的单元测试。
 */
class Ip2RegionServiceTest {

    private static final String MISSING_DB = "/nonexistent/definitely-missing-ip2region.xdb";

    @Test
    void invalidIpIsRejectedBeforeLoadingDataFile() {
        Ip2RegionService service = new Ip2RegionService(MISSING_DB);

        assertThatThrownBy(() -> service.query("not-an-ip"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("IP 地址格式不合法");
    }

    @Test
    void missingDataFileRaisesDataUnavailableException() {
        Ip2RegionService service = new Ip2RegionService(MISSING_DB);

        assertThatThrownBy(() -> service.query("74.48.4.5"))
                .isInstanceOf(IpDataUnavailableException.class)
                .hasMessageContaining("IP 数据库文件不存在");
    }

    @Test
    void exposesConfiguredDbPathAndCloseIsSafeWhenNotLoaded() {
        Ip2RegionService service = new Ip2RegionService("data/ip2region.xdb");

        assertThat(service.getDbPath()).isEqualTo("data/ip2region.xdb");
        assertThatCode(service::close).doesNotThrowAnyException();
    }
}

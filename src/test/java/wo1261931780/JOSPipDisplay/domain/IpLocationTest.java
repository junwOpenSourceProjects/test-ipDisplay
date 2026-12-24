package wo1261931780.JOSPipDisplay.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IpLocationTest {

    @Test
    void fromRegionParsesAllFiveFields() {
        IpLocation location = IpLocation.fromRegion("74.48.4.5", "加拿大|0|安大略|多伦多|Telus");

        assertThat(location.ip()).isEqualTo("74.48.4.5");
        assertThat(location.country()).isEqualTo("加拿大");
        assertThat(location.area()).isEmpty();
        assertThat(location.province()).isEqualTo("安大略");
        assertThat(location.city()).isEqualTo("多伦多");
        assertThat(location.isp()).isEqualTo("Telus");
        assertThat(location.raw()).isEqualTo("加拿大|0|安大略|多伦多|Telus");
    }

    @Test
    void fromRegionPadsMissingFieldsWithEmptyStrings() {
        IpLocation location = IpLocation.fromRegion("1.2.3.4", "中国|0|广东省");

        assertThat(location.country()).isEqualTo("中国");
        assertThat(location.province()).isEqualTo("广东省");
        assertThat(location.city()).isEmpty();
        assertThat(location.isp()).isEmpty();
    }

    @Test
    void fromRegionHandlesNullOrAllZeroRegion() {
        IpLocation nullRegion = IpLocation.fromRegion("1.2.3.4", null);
        assertThat(nullRegion.raw()).isEmpty();
        assertThat(nullRegion.country()).isEmpty();
        assertThat(nullRegion.city()).isEmpty();

        IpLocation zeroRegion = IpLocation.fromRegion("1.2.3.4", "0|0|0|0|0");
        assertThat(zeroRegion.country()).isEmpty();
        assertThat(zeroRegion.area()).isEmpty();
        assertThat(zeroRegion.province()).isEmpty();
        assertThat(zeroRegion.city()).isEmpty();
        assertThat(zeroRegion.isp()).isEmpty();
        assertThat(zeroRegion.raw()).isEqualTo("0|0|0|0|0");
    }
}

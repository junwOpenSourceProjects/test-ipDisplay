package wo1261931780.JOSPipDisplay.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class IpValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"0.0.0.0", "127.0.0.1", "74.48.4.5", "110.242.68.66", "192.168.1.255", "255.255.255.255"})
    void acceptsValidIpv4(String ip) {
        assertThat(IpValidator.isValid(ip)).isTrue();
        IpValidator.requireValid(ip);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
        " ",
        "not-an-ip",
        "256.1.1.1",
        "999.1.1.1",
        "1.2.3",
        "1.2.3.4.5",
        "01.2.3.4",
        "1.2.3.4 ",
        " 1.2.3.4",
        "1.2.3.-1",
        "1.2.3.4a"
    })
    void rejectsInvalidIpv4(String ip) {
        assertThat(IpValidator.isValid(ip)).isFalse();
    }

    @Test
    void requireValidThrowsWithClearMessage() {
        assertThatThrownBy(() -> IpValidator.requireValid("bad"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("IP 地址格式不合法")
                .hasMessageContaining("bad");
    }
}

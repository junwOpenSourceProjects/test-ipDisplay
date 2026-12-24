package wo1261931780.JOSPipDisplay.util;

import java.util.regex.Pattern;

/**
 * IPv4 地址格式校验工具（纯语法校验，不触发 DNS 解析）。
 */
public final class IpValidator {

    private static final Pattern IPV4 = Pattern.compile(
            "^(25[0-5]|2[0-4][0-9]|1[0-9][0-9]|[1-9]?[0-9])([.](25[0-5]|2[0-4][0-9]|1[0-9][0-9]|[1-9]?[0-9])){3}$");

    private IpValidator() {
    }

    public static boolean isValid(String ip) {
        return ip != null && IPV4.matcher(ip).matches();
    }

    public static void requireValid(String ip) {
        if (!isValid(ip)) {
            throw new IllegalArgumentException("IP 地址格式不合法，仅支持 IPv4: " + ip);
        }
    }
}

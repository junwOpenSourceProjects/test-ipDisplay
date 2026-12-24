package wo1261931780.JOSPipDisplay.domain;

import java.util.regex.Pattern;

/**
 * IP 地理位置查询结果。
 *
 * @param ip 查询的 IP
 * @param country 国家
 * @param area 区域（ip2region 第二段，通常为 0）
 * @param province 省份
 * @param city 城市
 * @param isp 运营商
 * @param raw ip2region 返回的原始字符串（国家|区域|省份|城市|运营商）
 */
public record IpLocation(
        String ip, String country, String area, String province, String city, String isp, String raw) {

    private static final Pattern SEPARATOR = Pattern.compile(Pattern.quote("|"));

    public static IpLocation fromRegion(String ip, String region) {
        String raw = region == null ? "" : region;
        String[] parts = SEPARATOR.split(raw, -1);
        return new IpLocation(
                ip,
                part(parts, 0),
                part(parts, 1),
                part(parts, 2),
                part(parts, 3),
                part(parts, 4),
                raw);
    }

    private static String part(String[] parts, int index) {
        if (index >= parts.length) {
            return "";
        }
        String value = parts[index].trim();
        return "0".equals(value) ? "" : value;
    }
}

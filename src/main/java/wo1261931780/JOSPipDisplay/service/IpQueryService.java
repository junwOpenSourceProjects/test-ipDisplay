package wo1261931780.JOSPipDisplay.service;

import wo1261931780.JOSPipDisplay.domain.IpLocation;

/**
 * IP 地理位置查询服务。
 */
public interface IpQueryService {

    /**
     * 查询指定 IPv4 地址的地理位置。
     *
     * @throws IllegalArgumentException IP 格式不合法
     * @throws IpDataUnavailableException 离线库文件缺失或无法加载
     */
    IpLocation query(String ip);
}

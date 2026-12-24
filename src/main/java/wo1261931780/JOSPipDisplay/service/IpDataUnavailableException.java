package wo1261931780.JOSPipDisplay.service;

/**
 * ip2region 离线库文件缺失或加载失败时抛出。
 */
public class IpDataUnavailableException extends RuntimeException {

    public IpDataUnavailableException(String message) {
        super(message);
    }

    public IpDataUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}

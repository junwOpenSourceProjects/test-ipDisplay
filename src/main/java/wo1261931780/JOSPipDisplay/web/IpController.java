package wo1261931780.JOSPipDisplay.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import wo1261931780.JOSPipDisplay.domain.IpLocation;
import wo1261931780.JOSPipDisplay.service.IpDataUnavailableException;
import wo1261931780.JOSPipDisplay.service.IpQueryService;
import wo1261931780.JOSPipDisplay.util.IpValidator;

/**
 * IP 地理位置查询 REST 接口。
 */
@RestController
@RequestMapping("/api/ip")
public class IpController {

    private final IpQueryService ipQueryService;

    public IpController(IpQueryService ipQueryService) {
        this.ipQueryService = ipQueryService;
    }

    /**
     * 示例：GET /api/ip/74.48.4.5
     */
    @GetMapping("/{ip}")
    public IpLocation queryByPath(@PathVariable("ip") String ip) {
        return query(ip);
    }

    /**
     * 示例：GET /api/ip/query?ip=74.48.4.5
     */
    @GetMapping("/query")
    public IpLocation queryByParam(@RequestParam("ip") String ip) {
        return query(ip);
    }

    private IpLocation query(String ip) {
        IpValidator.requireValid(ip);
        return ipQueryService.query(ip);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(new ApiError(e.getMessage()));
    }

    @ExceptionHandler(IpDataUnavailableException.class)
    public ResponseEntity<ApiError> handleDataUnavailable(IpDataUnavailableException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new ApiError(e.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> handleQueryFailure(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiError(e.getMessage()));
    }

    /**
     * 错误响应体。
     */
    public record ApiError(String error) {
    }
}

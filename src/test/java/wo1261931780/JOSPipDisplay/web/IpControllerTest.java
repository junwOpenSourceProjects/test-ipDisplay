package wo1261931780.JOSPipDisplay.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import wo1261931780.JOSPipDisplay.domain.IpLocation;
import wo1261931780.JOSPipDisplay.service.IpDataUnavailableException;
import wo1261931780.JOSPipDisplay.service.IpQueryService;

@ExtendWith(MockitoExtension.class)
class IpControllerTest {

    @Mock
    private IpQueryService ipQueryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new IpController(ipQueryService)).build();
    }

    @Test
    void queryByPathReturnsLocationJson() throws Exception {
        IpLocation location = new IpLocation(
                "74.48.4.5", "加拿大", "", "安大略", "多伦多", "Telus", "加拿大|0|安大略|多伦多|Telus");
        when(ipQueryService.query("74.48.4.5")).thenReturn(location);

        mockMvc.perform(get("/api/ip/{ip}", "74.48.4.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ip").value("74.48.4.5"))
                .andExpect(jsonPath("$.country").value("加拿大"))
                .andExpect(jsonPath("$.area").value(""))
                .andExpect(jsonPath("$.province").value("安大略"))
                .andExpect(jsonPath("$.city").value("多伦多"))
                .andExpect(jsonPath("$.isp").value("Telus"))
                .andExpect(jsonPath("$.raw").value("加拿大|0|安大略|多伦多|Telus"));

        verify(ipQueryService).query("74.48.4.5");
    }

    @Test
    void queryByRequestParamReturnsLocationJson() throws Exception {
        IpLocation location = new IpLocation(
                "110.242.68.66", "中国", "", "河北省", "保定市", "联通", "中国|0|河北省|保定市|联通");
        when(ipQueryService.query("110.242.68.66")).thenReturn(location);

        mockMvc.perform(get("/api/ip/query").param("ip", "110.242.68.66"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ip").value("110.242.68.66"))
                .andExpect(jsonPath("$.province").value("河北省"))
                .andExpect(jsonPath("$.isp").value("联通"));

        verify(ipQueryService).query("110.242.68.66");
    }

    @Test
    void invalidIpFormatReturnsBadRequestWithoutCallingService() throws Exception {
        mockMvc.perform(get("/api/ip/{ip}", "not-an-ip"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("IP 地址格式不合法")));

        verifyNoInteractions(ipQueryService);
    }

    @Test
    void outOfRangeIpReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/ip/{ip}", "999.1.1.1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("IP 地址格式不合法")));

        verifyNoInteractions(ipQueryService);
    }

    @Test
    void blankPathIpReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/ip/{ip}", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("IP 地址格式不合法")));

        verifyNoInteractions(ipQueryService);
    }

    @Test
    void blankQueryParamReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/ip/query").param("ip", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("IP 地址格式不合法")));

        verifyNoInteractions(ipQueryService);
    }

    @Test
    void missingQueryParamReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/ip/query"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ipQueryService);
    }

    @Test
    void missingDataFileReturnsServiceUnavailable() throws Exception {
        when(ipQueryService.query("74.48.4.5"))
                .thenThrow(new IpDataUnavailableException("IP 数据库文件不存在: ip2region.xdb"));

        mockMvc.perform(get("/api/ip/{ip}", "74.48.4.5"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error", containsString("IP 数据库文件不存在")));
    }

    @Test
    void serviceIllegalArgumentReturnsBadRequest() throws Exception {
        when(ipQueryService.query("74.48.4.5")).thenThrow(new IllegalArgumentException("mock bad"));

        mockMvc.perform(get("/api/ip/{ip}", "74.48.4.5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("mock bad"));
    }

    @Test
    void serviceUnexpectedFailureReturnsInternalServerError() throws Exception {
        when(ipQueryService.query("74.48.4.5")).thenThrow(new IllegalStateException("查询 IP 失败"));

        mockMvc.perform(get("/api/ip/{ip}", "74.48.4.5"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("查询 IP 失败"));
    }
}

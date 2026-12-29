package com.example.demo.config;

import com.example.demo.utils.IOUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * WeBASE-Front REST 客户端
 *
 * 碳链通链上的节点 channel 端口（20200）没有对外开放，只暴露了 WeBASE-Front 前置服务（5002），
 * 因此后端不再用 FISCO BCOS Java SDK 直连节点，而是调用前置的 /trans/handle 接口，
 * 由前置完成 ABI 编解码、用本地私钥账户签名并发交易。
 */
@Slf4j
@Component
public class WeBaseFrontClient {

    /** 合约 ABI（与 AttendanceRegistry.sol 编译产物保持一致） */
    private static final String ABI = IOUtil.readResourceAsString("abi/AttendanceRegistry.abi");

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JsonNode abiArray;

    @Autowired
    private SystemConfig systemConfig;

    public WeBaseFrontClient() {
        // 连接超时 10 秒，读取超时 60 秒：上链要等区块确认，时间给足
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(60000);
        this.restTemplate = new RestTemplate(factory);

        JsonNode abi = null;
        try {
            abi = objectMapper.readTree(ABI);
        } catch (Exception e) {
            log.error("加载合约 ABI 失败", e);
        }
        this.abiArray = abi;
    }

    /**
     * 调用合约方法（读方法和写方法都走这一个接口）
     *
     * @param funcName  合约方法名
     * @param funcParam 方法参数，按 ABI 顺序传入，统一用字符串形式
     * @return 只读方法返回 JSON 数组（解码后的返回值列表）；写方法返回交易回执 JSON 对象
     */
    public JsonNode handle(String funcName, List<Object> funcParam) {
        String url = baseUrl() + "/WeBASE-Front/trans/handle";

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("groupId", systemConfig.getGroupId());
        body.put("contractAddress", systemConfig.getContract().getAttendanceRegistryAddress());
        body.put("contractAbi", abiArray);
        body.put("funcName", funcName);
        body.put("funcParam", funcParam);
        body.put("user", systemConfig.getUserAddress());
        body.put("useAes", false);
        body.put("useCns", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response;
        try {
            response = restTemplate.postForEntity(url, new HttpEntity<>(body, headers), String.class);
        } catch (HttpStatusCodeException e) {
            // 前置把合约执行失败也放在响应体里返回，这里原样带出去便于排查
            throw new IllegalStateException("链上调用失败：" + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            throw new IllegalStateException("无法连接 WeBASE-Front（" + url + "）：" + e.getMessage(), e);
        }

        try {
            JsonNode node = objectMapper.readTree(response.getBody());
            // 前置业务异常时返回 {"code":201xxx,"errorMessage":"..."}
            if (node.has("code") && node.get("code").asInt() != 0) {
                throw new IllegalStateException("链上调用失败：" + node.path("errorMessage").asText(node.toString()));
            }
            return node;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("解析链上返回失败：" + response.getBody(), e);
        }
    }

    /** 前置服务地址，去掉末尾多余的斜杠 */
    private String baseUrl() {
        String base = systemConfig.getFrontUrl();
        if (base == null || base.trim().isEmpty()) {
            base = "http://127.0.0.1:5002";
        }
        base = base.trim();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base;
    }
}

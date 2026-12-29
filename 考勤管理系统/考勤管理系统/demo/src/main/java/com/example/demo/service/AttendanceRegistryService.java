package com.example.demo.service;

import com.example.demo.config.WeBaseFrontClient;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 考勤存证合约 AttendanceRegistry 的链上访问层
 *
 * 与原来的 FISCO BCOS SDK 版本相比，这里改为调用 WeBASE-Front 的 /trans/handle：
 * ABI 编解码、交易签名、发送与回执解析全部由前置完成，后端只关心方法名与参数。
 */
@Service
public class AttendanceRegistryService {

    @Autowired
    private WeBaseFrontClient weBaseFrontClient;

    /** 上链结果：交易哈希 + 落账区块号 */
    public static class ChainTxResult {
        private final String txHash;
        private final long blockNumber;

        public ChainTxResult(String txHash, long blockNumber) {
            this.txHash = txHash;
            this.blockNumber = blockNumber;
        }

        public String getTxHash() {
            return txHash;
        }

        public long getBlockNumber() {
            return blockNumber;
        }
    }

    /**
     * 单条考勤上链
     *
     * @param recordId    链上记录ID（与 attendance.att_id 一致）
     * @param empId       员工ID
     * @param attDate     考勤日期（秒级时间戳口径，与链下计算哈希时保持一致）
     * @param clockIn     签到时间戳，0 表示无
     * @param clockOut    签退时间戳，0 表示无
     * @param attStatus   考勤状态：0正常 1迟到 2早退 3旷工
     * @param dataHashHex 考勤明细哈希（bytes32 的 0x 十六进制串）
     */
    public ChainTxResult uploadAttendance(long recordId, long empId, long attDate,
                                          long clockIn, long clockOut, int attStatus,
                                          String dataHashHex) {
        JsonNode receipt = weBaseFrontClient.handle("uploadAttendance", Arrays.asList(
                String.valueOf(recordId),
                String.valueOf(empId),
                String.valueOf(attDate),
                String.valueOf(clockIn),
                String.valueOf(clockOut),
                String.valueOf(attStatus),
                dataHashHex));

        String txHash = receipt.path("transactionHash").asText("");
        if (txHash.isEmpty()) {
            throw new IllegalStateException("上链失败，未返回交易哈希：" + receipt.toString());
        }
        // 前置返回的 blockNumber 是十进制字符串
        return new ChainTxResult(txHash, parseNumber(receipt.path("blockNumber").asText("")));
    }

    /**
     * 查询单条链上考勤
     *
     * @return 依次为 empId、attDate、clockIn、clockOut、attStatus、dataHash、exists
     */
    public List<JsonNode> getAttendance(long recordId) {
        JsonNode values = weBaseFrontClient.handle("getAttendance",
                Collections.singletonList(String.valueOf(recordId)));
        List<JsonNode> result = new ArrayList<>();
        if (values != null && values.isArray()) {
            for (JsonNode node : values) {
                result.add(node);
            }
        }
        return result;
    }

    /** 核验：链下重算的哈希是否与链上一致 */
    public boolean verify(long recordId, String dataHashHex) {
        JsonNode values = weBaseFrontClient.handle("verify",
                Arrays.asList(String.valueOf(recordId), dataHashHex));
        return values != null && values.isArray() && values.size() > 0 && values.get(0).asBoolean();
    }

    /** 数字字符串转 long，兼容 0x 前缀与空值 */
    private static long parseNumber(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0L;
        }
        try {
            String value = text.trim();
            return value.startsWith("0x") || value.startsWith("0X")
                    ? Long.parseLong(value.substring(2), 16)
                    : Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}

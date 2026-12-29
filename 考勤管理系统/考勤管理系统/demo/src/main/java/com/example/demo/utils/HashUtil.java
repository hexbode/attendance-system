package com.example.demo.utils;

import java.nio.charset.StandardCharsets;

import org.fisco.bcos.sdk.crypto.hash.Keccak256;

/**
 * 上链前的明细哈希工具。
 *
 * 设计：把"员工ID + 考勤日期 + 签到秒 + 签退秒 + 考勤状态"拼接成一个规范字符串，
 * 取 keccak256（FISCO BCOS 使用的哈希算法）得到 32 字节摘要，
 * 转为 0x 开头的十六进制字符串，对应合约里的 bytes32 dataHash。
 * 之后可用 ChainClient.verify 重新计算并比对，实现"链下重算 → 链上核验"。
 */
public class HashUtil {

    private static final Keccak256 KECCAK = new Keccak256();

    public static byte[] hashBytes(int empId, long attDate, long clockIn, long clockOut, int attStatus) {
        String plain = empId + "|" + attDate + "|" + clockIn + "|" + clockOut + "|" + attStatus;
        return KECCAK.hash(plain.getBytes(StandardCharsets.UTF_8));
    }

    /** 返回 0x 开头的 64 位十六进制（即 bytes32 的 hex 表示）。 */
    public static String hashHex(int empId, long attDate, long clockIn, long clockOut, int attStatus) {
        return "0x" + bytesToHex(hashBytes(empId, attDate, clockIn, clockOut, attStatus));
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

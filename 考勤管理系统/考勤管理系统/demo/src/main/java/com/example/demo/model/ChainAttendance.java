package com.example.demo.model;

import lombok.Data;

/**
 * 链上返回的考勤记录（来自合约 getAttendance 解析）。
 * attDate/clockIn/clockOut 与链上一致为数值：
 *   attDate  = yyyyMMdd（如 20261104）
 *   clockIn  = 签到 unix 秒（0 表示无）
 *   clockOut = 签退 unix 秒（0 表示无）
 * dataHash   = bytes32 的 0x 十六进制字符串
 */
@Data
public class ChainAttendance {
    private Integer empId;
    private Long attDate;
    private Long clockIn;
    private Long clockOut;
    private Integer attStatus;
    private String dataHash;
    private Boolean exists;
}

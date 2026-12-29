package com.example.demo.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 每日考勤统计 VO
 */
@Data
public class AttendanceStatVO {
    private String date; // 日期 yyyy-MM-dd
    private Integer normal; // 正常人数
    private Integer late; // 迟到人数
    private Integer early; // 早退人数
    private Integer absent; // 旷工人数
    private BigDecimal rate; // 出勤率 %
}

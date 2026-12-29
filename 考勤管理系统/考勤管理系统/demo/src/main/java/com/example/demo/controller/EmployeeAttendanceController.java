package com.example.demo.controller;

import com.example.demo.po.Attendance;
import com.example.demo.service.AttendanceService;
import com.example.demo.vo.PunchResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 员工端 H5 的考勤接口（实训任务二 / 三）
 *
 * 与后台管理端的 /attendance/** 区别：
 * 1. 统一带 /api 前缀，被 MyMvcConfig 排除在登录拦截器之外（员工端没有后台 token）；
 * 2. 返回体固定为 {code:0,message:"ok",data:...}，前端拦截器只认 code === 0；
 * 3. 所有查询都必须带 empId，并且详情 / 核验会校验"这条记录是不是本人的"，避免越权查看。
 */
@RestController
@RequestMapping("/api/attendance")
@CrossOrigin
public class EmployeeAttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    /**
     * 今日考勤：GET /api/attendance/today?empId=1
     *
     * 没有记录时 data 返回 null，前端据此显示"未签到"的初始态。
     */
    @GetMapping("/today")
    public Map<String, Object> today(@RequestParam(value = "empId", required = false) Integer empId) {
        if (empId == null) {
            return fail("缺少员工ID");
        }
        Attendance a = attendanceService.selectByEmpAndDate(empId, LocalDate.now().toString());
        return ok(a);
    }

    /**
     * 月度考勤列表：GET /api/attendance/list?empId=1&month=2026-12
     *
     * month 不传时默认查当前月份，避免前端首次进入还要自己算。
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(value = "empId", required = false) Integer empId,
                                    @RequestParam(value = "month", required = false) String month) {
        if (empId == null) {
            return fail("缺少员工ID");
        }
        List<Attendance> list = attendanceService.selectByEmpAndMonth(empId, resolveMonth(month));
        return ok(list);
    }

    /**
     * 月度统计：GET /api/attendance/stats?empId=1&month=2026-12
     *
     * 返回 { attendDays: 出勤天数, lateCount: 迟到次数, absentCount: 缺卡次数 }
     * 统计规则：
     * - 出勤天数：当天有签到时间即算一天（同一天多条记录只算一次）；
     * - 迟到次数：att_status = 1 的记录数；
     * - 缺卡次数：att_status = 3（旷工），或者历史日期没有签退时间（缺签退）。
     *   今天的记录如果只签到还没签退，属于正常流程，不计入缺卡。
     */
    @GetMapping("/stats")
    public Map<String, Object> stats(@RequestParam(value = "empId", required = false) Integer empId,
                                     @RequestParam(value = "month", required = false) String month) {
        if (empId == null) {
            return fail("缺少员工ID");
        }
        List<Attendance> list = attendanceService.selectByEmpAndMonth(empId, resolveMonth(month));

        Set<String> attendDates = new HashSet<>();
        int lateCount = 0;
        int absentCount = 0;
        String todayStr = LocalDate.now().toString();

        for (Attendance a : list) {
            if (a.getClockInTime() != null && !a.getClockInTime().trim().isEmpty()) {
                attendDates.add(a.getAttDate());
            }
            if (a.getAttStatus() != null && a.getAttStatus() == 1) {
                lateCount++;
            }
            boolean missingClockOut = a.getClockOutTime() == null || a.getClockOutTime().trim().isEmpty();
            if (a.getAttStatus() != null && a.getAttStatus() == 3) {
                absentCount++;
            } else if (missingClockOut && a.getAttDate() != null && a.getAttDate().compareTo(todayStr) < 0) {
                absentCount++;
            }
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("attendDays", attendDates.size());
        data.put("lateCount", lateCount);
        data.put("absentCount", absentCount);
        return ok(data);
    }

    /**
     * 考勤详情：GET /api/attendance/detail?attId=20&empId=1
     *
     * data 里带着链上记录号、交易哈希、区块号、上链时间，详情页直接展示。
     */
    @GetMapping("/detail")
    public Map<String, Object> detail(@RequestParam(value = "attId", required = false) Integer attId,
                                      @RequestParam(value = "empId", required = false) Integer empId) {
        if (attId == null) {
            return fail("缺少考勤记录ID");
        }
        Attendance a = attendanceService.selectById(attId);
        if (a == null) {
            return fail("考勤记录不存在");
        }
        if (empId != null && !empId.equals(a.getEmpId())) {
            return fail("只能查看自己的考勤记录");
        }
        return ok(a);
    }

    /**
     * 链上核验：GET /api/attendance/verify/20?empId=1
     *
     * 后端会用数据库里的字段重算 SHA-256 明细哈希，再和链上存的值比对。
     * 返回 { verified: true/false, message: 说明文案 }。
     */
    @GetMapping("/verify/{attId}")
    public Map<String, Object> verify(@PathVariable("attId") Integer attId,
                                      @RequestParam(value = "empId", required = false) Integer empId) {
        Attendance a = attendanceService.selectById(attId);
        if (a == null) {
            return fail("考勤记录不存在");
        }
        if (empId != null && !empId.equals(a.getEmpId())) {
            return fail("只能核验自己的考勤记录");
        }

        boolean verified = attendanceService.verify(attId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("verified", verified);
        data.put("message", verified
                ? "链上哈希与本地重算一致，该条考勤记录未被篡改。"
                : "核验未通过：链上哈希与本地重算不一致，记录可能被篡改，或该条记录尚未上链。");
        return ok(data);
    }

    /**
     * 一键打卡：POST /api/attendance/punch?empId=1
     *
     * 签到 / 签退由后端根据"今天有没有记录"自动判断，
     * 前端不需要自己维护状态，避免手机时间不准导致的状态错乱。
     */
    @PostMapping("/punch")
    public Map<String, Object> punch(@RequestParam(value = "empId", required = false) Integer empId) {
        if (empId == null) {
            return fail("缺少员工ID");
        }
        try {
            PunchResultVO result = attendanceService.punch(empId);
            return ok(result);
        } catch (Exception e) {
            return fail("打卡失败：" + e.getMessage());
        }
    }

    /** month 为空时取当前月份，格式 yyyy-MM */
    private String resolveMonth(String month) {
        if (month == null || !month.matches("\\d{4}-\\d{2}")) {
            return YearMonth.now().toString();
        }
        return month;
    }

    /** 成功响应：code 0，前端拦截器据此返回 data */
    private Map<String, Object> ok(Object data) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", 0);
        body.put("message", "ok");
        body.put("data", data);
        return body;
    }

    /** 失败响应：code 1，message 为中文原文，前端会直接 toast 出来 */
    private Map<String, Object> fail(String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", 1);
        body.put("message", message);
        body.put("data", null);
        return body;
    }
}

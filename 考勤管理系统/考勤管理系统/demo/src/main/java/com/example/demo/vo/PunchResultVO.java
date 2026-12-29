package com.example.demo.vo;

import com.example.demo.po.Attendance;
import lombok.Data;

/**
 * 员工端"一键打卡"的返回结果
 *
 * 前端只需要知道三件事：
 * 1. 这次到底是签到、签退，还是今天已经打完了（action）；
 * 2. 该给用户弹什么提示（message，含上链成功 / 失败的差异）；
 * 3. 打完卡后今天这条记录的最新状态（attendance，用于刷新首页卡片）。
 */
@Data
public class PunchResultVO {

    /** in=签到成功；out=签退成功；done=今日打卡已完成 */
    private String action;

    /** 给用户看的提示文案 */
    private String message;

    /** 打卡之后的考勤记录（含链上状态） */
    private Attendance attendance;
}

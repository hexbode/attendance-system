package com.example.demo.service;

import com.example.demo.model.ChainAttendance;
import com.example.demo.po.Attendance;
import com.example.demo.vo.AttendanceStatVO;
import com.example.demo.vo.PunchResultVO;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;


public interface AttendanceService {
    //1.根据id查询
    Attendance selectById(int id);

    //2.查询所有
    PageInfo<Attendance> selectAll(int pageNum, int pageSize,Attendance attendance);

    //3.添加
    int insert(Attendance attendance);

    //4.修改
    int update(Attendance attendance);


    ChainAttendance queryChain(int attId);

     Boolean verify(Integer attId);

     int  complement(Attendance attendance);

    /**
     * 获取指定月份的每日考勤统计
     * @param month 月份 yyyy-MM
     * @return 统计列表
     */
    List<AttendanceStatVO> getMonthlyStats(String month);

    /**
     * 员工端：查询某员工某一天的考勤记录
     *
     * @param empId   员工ID
     * @param attDate 日期 yyyy-MM-dd
     * @return 当天的记录，没有则返回 null
     */
    Attendance selectByEmpAndDate(Integer empId, String attDate);

    /**
     * 员工端：查询某员工某个月的考勤记录
     *
     * @param empId 员工ID
     * @param month 月份 yyyy-MM
     * @return 该月记录列表（日期倒序）
     */
    List<Attendance> selectByEmpAndMonth(Integer empId, String month);

    /**
     * 员工端：一键打卡
     *
     * 今天没有记录 → 签到（先入库，暂不上链）；
     * 已签到但没签退 → 签退，并把整天的考勤数据写进区块链存证；
     * 已签到且已签退 → 直接返回"今日已完成"。
     *
     * @param empId 员工ID
     * @return 打卡结果（动作、提示、最新记录）
     */
    PunchResultVO punch(Integer empId);
}

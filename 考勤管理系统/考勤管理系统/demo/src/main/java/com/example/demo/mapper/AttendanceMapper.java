package com.example.demo.mapper;

import com.example.demo.po.Attendance;
import com.example.demo.vo.AttendanceStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AttendanceMapper {
    //1.根据id查询
    Attendance selectById(int id);

    //2.查询所有
    List<Attendance> selectAll(Attendance attendance);

    //3.添加
    int insert(Attendance attendance);

    //4.修改
    int update(Attendance attendance);

    //5.根据id删除
    int deleteById(int id);


    /**
     * 按月份统计每日考勤数据
     * @param month 月份字符串，格式 yyyy-MM
     * @return 每日统计列表
     */
    List<AttendanceStatVO> selectMonthlyDailyStats(@Param("month") String month);

    /**
     * 员工端：查询某个员工某一天的考勤记录（一天最多一条，用于判断"今天是否已打卡"）
     *
     * @param empId   员工ID
     * @param attDate 考勤日期，格式 yyyy-MM-dd
     * @return 当天的考勤记录，没有则返回 null
     */
    Attendance selectByEmpAndDate(@Param("empId") Integer empId, @Param("attDate") String attDate);

    /**
     * 员工端：查询某个员工某个月份的全部考勤记录（按日期倒序，最新的在最前）
     *
     * @param empId 员工ID
     * @param month 月份，格式 yyyy-MM
     * @return 该月的考勤记录列表
     */
    List<Attendance> selectByEmpAndMonth(@Param("empId") Integer empId, @Param("month") String month);

}

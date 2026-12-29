package com.example.demo.service.impl;

import com.example.demo.mapper.AttendanceMapper;
import com.example.demo.model.ChainAttendance;
import com.example.demo.po.Attendance;
import com.example.demo.service.AttendanceRegistryService;
import com.example.demo.service.AttendanceService;
import com.example.demo.utils.HashUtil;
import com.example.demo.vo.AttendanceStatVO;
import com.example.demo.vo.PunchResultVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AttendanceServiceImpl implements AttendanceService {
    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private  AttendanceRegistryService attendanceRegistryService;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    /** attDate(LocalDate) → yyyyMMdd 整数（如 20261104），与链上口径一致 */
    private long ymd(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return 0L;
        }
        try {
            // 1. 将 "yyyy-MM-dd" 格式的字符串解析为 LocalDate
            LocalDate d = LocalDate.parse(dateStr);

            // 2. 调用你原来的方法转换为 long
            return d.atStartOfDay().toEpochSecond(ZoneOffset.ofHours(8));
        } catch (Exception e) {
            // 捕获格式异常，比如字符串不是标准的 "yyyy-MM-dd"
            return 0L;
        }
    }

    public static long epoch(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty()) {
            return 0L;
        }
        // 将 "2026-09-15 08:30:30" 替换为 ISO-8601 标准格式 "2026-09-15T08:30:30"
        String isoStr = timeStr.replace(" ", "T");

        return LocalDateTime.parse(isoStr).toEpochSecond(ZoneOffset.ofHours(8));
    }

    @Override
    public Attendance selectById(int id) {
        return attendanceMapper.selectById(id);
    }

    @Override
    public PageInfo<Attendance> selectAll(int pageNum, int pageSize,Attendance attendance) {
        PageHelper.startPage(pageNum,pageSize);
        return  new PageInfo<>(attendanceMapper.selectAll(attendance));
    }


    @Override
    public int insert(Attendance attendance) {
        int n = attendanceMapper.insert(attendance);
        if (n > 0) {
            // 1、计算考勤明细哈希（链下与链上口径一致）
            String dataHashHex = HashUtil.hashHex(attendance.getEmpId(), ymd(attendance.getAttDate()),
                    epoch(attendance.getClockInTime()), epoch(attendance.getClockOutTime()), attendance.getAttStatus());
            try {
                // 2、调用链上合约写入存证（经 WeBASE-Front 转发到碳链通链）
                AttendanceRegistryService.ChainTxResult tx = attendanceRegistryService.uploadAttendance(
                        attendance.getAttId(),
                        attendance.getEmpId() == null ? 0L : attendance.getEmpId(),
                        ymd(attendance.getAttDate()),
                        epoch(attendance.getClockInTime()),
                        epoch(attendance.getClockOutTime()),
                        attendance.getAttStatus() == null ? 0 : attendance.getAttStatus(),
                        dataHashHex);
                // 3、回写上链状态
                attendance.setRecordId(attendance.getAttId());
                attendance.setRecordHash(dataHashHex);
                attendance.setTxHash(tx.getTxHash());
                attendance.setBlockNumber((int) tx.getBlockNumber());
                attendance.setChainStatus(1);
                attendance.setChainTime(LocalDateTime.now().format(formatter));
                update(attendance);
            } catch (Exception e) {
                attendance.setChainStatus(2);
                attendance.setChainTime(LocalDateTime.now().format(formatter));
                update(attendance);
                return 0;
            }
        } else {
            attendance.setChainStatus(0);
            update(attendance);
            return 0;
        }
        return n;
    }


    @Override
    public int complement(Attendance attendance) {
        // 1、计算考勤明细哈希
        String dataHashHex = HashUtil.hashHex(attendance.getEmpId(), ymd(attendance.getAttDate()),
                epoch(attendance.getClockInTime()), epoch(attendance.getClockOutTime()), attendance.getAttStatus());
        try {
            // 2、调用链上合约写入存证（经 WeBASE-Front 转发到碳链通链）
            AttendanceRegistryService.ChainTxResult tx = attendanceRegistryService.uploadAttendance(
                    attendance.getAttId(),
                    attendance.getEmpId() == null ? 0L : attendance.getEmpId(),
                    ymd(attendance.getAttDate()),
                    epoch(attendance.getClockInTime()),
                    epoch(attendance.getClockOutTime()),
                    attendance.getAttStatus() == null ? 0 : attendance.getAttStatus(),
                    dataHashHex);
            // 3、回写上链状态
            attendance.setRecordId(attendance.getAttId());
            attendance.setRecordHash(dataHashHex);
            attendance.setTxHash(tx.getTxHash());
            attendance.setBlockNumber((int) tx.getBlockNumber());
            attendance.setChainStatus(1);
            attendance.setChainTime(LocalDateTime.now().format(formatter));
            update(attendance);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public int update(Attendance attendance) {
        return attendanceMapper.update(attendance);
    }

    @Override
    public ChainAttendance queryChain(int attId) {
        try {
            // 链上返回值顺序：empId、attDate、clockIn、clockOut、attStatus、dataHash、exists
            List<JsonNode> values = attendanceRegistryService.getAttendance(attId);
            if (values == null || values.size() < 7 || !values.get(6).asBoolean()) {
                return null;
            }
            ChainAttendance ca = new ChainAttendance();
            ca.setEmpId(values.get(0).asInt());
            ca.setAttDate(values.get(1).asLong());
            ca.setClockIn(values.get(2).asLong());
            ca.setClockOut(values.get(3).asLong());
            ca.setAttStatus(values.get(4).asInt());
            // WeBASE 3.x 前置把 bytes32 输出成 hex:// 前缀，这里统一成 0x 便于展示
            String dataHash = values.get(5).asText();
            if (dataHash.startsWith("hex://")) {
                dataHash = "0x" + dataHash.substring(6);
            }
            ca.setDataHash(dataHash);
            ca.setExists(true);
            return ca;
        } catch (Exception e) {
            return null;
        }
    }

    // ====================== 哈希核验 ======================
    public Boolean verify(Integer attId) {
        Attendance a = attendanceMapper.selectById(attId);
        if (a == null || a.getRecordId() == null) {
            return false;
        }
        String dataHashHex = HashUtil.hashHex(a.getEmpId(), ymd(a.getAttDate()),
                epoch(a.getClockInTime()), epoch(a.getClockOutTime()), a.getAttStatus());
        try {
            return attendanceRegistryService.verify(a.getRecordId(), dataHashHex);
        } catch (Exception e) {
            return false;
        }
    }



    @Override
    public List<AttendanceStatVO> getMonthlyStats(String month) {        // 1. 从数据库获取有数据的日期统计
        List<AttendanceStatVO> dbStats = attendanceMapper.selectMonthlyDailyStats(month);

        // 2. 转换为 Map 以便快速查找 key: date, value: VO
        Map<String, AttendanceStatVO> statMap = dbStats.stream()
                .collect(Collectors.toMap(AttendanceStatVO::getDate, v -> v));

        // 3. 补全当月所有日期（即使没有打卡记录也要显示0）
        List<AttendanceStatVO> fullMonthStats = new ArrayList<>();
        YearMonth yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));

        int daysInMonth = yearMonth.lengthOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            String dateStr = yearMonth.atDay(day).format(DateTimeFormatter.ISO_LOCAL_DATE);

            if (statMap.containsKey(dateStr)) {
                fullMonthStats.add(statMap.get(dateStr));
            } else {
                // 创建空数据对象
                AttendanceStatVO emptyVo = new AttendanceStatVO();
                emptyVo.setDate(dateStr);
                emptyVo.setNormal(0);
                emptyVo.setLate(0);
                emptyVo.setEarly(0);
                emptyVo.setAbsent(0);
                emptyVo.setRate(java.math.BigDecimal.ZERO);
                fullMonthStats.add(emptyVo);
            }
        }

        return fullMonthStats;
    }

    // ====================== 员工端 H5：查询与打卡 ======================

    @Override
    public Attendance selectByEmpAndDate(Integer empId, String attDate) {
        return attendanceMapper.selectByEmpAndDate(empId, attDate);
    }

    @Override
    public List<Attendance> selectByEmpAndMonth(Integer empId, String month) {
        return attendanceMapper.selectByEmpAndMonth(empId, month);
    }

    @Override
    public PunchResultVO punch(Integer empId) {
        LocalDateTime now = LocalDateTime.now();
        String today = now.format(DateTimeFormatter.ISO_LOCAL_DATE);
        // 先看今天有没有记录，再决定这次是签到还是签退
        Attendance record = attendanceMapper.selectByEmpAndDate(empId, today);

        PunchResultVO result = new PunchResultVO();

        // 情况一：今天还没有任何记录 → 签到
        if (record == null) {
            Attendance in = new Attendance();
            in.setEmpId(empId);
            in.setAttDate(today);
            in.setClockInTime(now.format(formatter));
            // 已取消打卡时间限制：任何时间签到都记为正常（0），不再按 9 点判定迟到
            in.setAttStatus(0);
            in.setAttDesc("员工端 H5 签到");
            // 签到阶段还没有签退时间，不能上链，等签退时整条记录一起存证
            in.setChainStatus(0);
            attendanceMapper.insert(in);
            // chain_status 虽然有数据库默认值，这里再回写一次，保证返回给前端的字段完整
            attendanceMapper.update(in);

            result.setAction("in");
            result.setMessage("签到成功");
            result.setAttendance(attendanceMapper.selectById(in.getAttId()));
            return result;
        }

        // 情况二：已签到、还没签退 → 签退，并把这一天完整的考勤数据上链
        boolean noClockOut = record.getClockOutTime() == null || record.getClockOutTime().trim().isEmpty();
        if (noClockOut) {
            record.setClockOutTime(now.format(formatter));
            // 已取消打卡时间限制：任何时间签退都不再判定早退，考勤状态保持原值
            if (record.getAttDesc() == null || record.getAttDesc().trim().isEmpty()) {
                record.setAttDesc("员工端 H5 签退");
            }
            // 1、先把签退时间落库
            attendanceMapper.update(record);
            // 2、complement() 会重算明细哈希、调用合约上链并回写交易哈希 / 区块号
            int chained = complement(record);
            // 3、重新查一次，拿到链上状态的最新值
            Attendance latest = attendanceMapper.selectById(record.getAttId());

            result.setAction("out");
            result.setAttendance(latest);
            result.setMessage(chained > 0
                    ? "签退成功，考勤已上链存证"
                    : "签退成功，但上链失败，请联系管理员在后台补链");
            return result;
        }

        // 情况三：签到签退都做完了 → 不允许重复打卡
        result.setAction("done");
        result.setMessage("今日打卡已完成");
        result.setAttendance(record);
        return result;
    }

}



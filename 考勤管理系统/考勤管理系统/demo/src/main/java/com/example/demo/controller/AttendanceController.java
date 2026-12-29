package com.example.demo.controller;

import com.example.demo.model.ChainAttendance;
import com.example.demo.po.Attendance;
import com.example.demo.service.AttendanceService;
import com.example.demo.vo.AttendanceStatVO;
import com.example.demo.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/attendance")
@CrossOrigin
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/list")   //请求的url
    public Result selectAll(@RequestParam(defaultValue = "1") int pageNum,@RequestParam(defaultValue = "10")  int pageSize,Attendance attendance){

        return Result.success(attendanceService.selectAll(pageNum,pageSize,attendance));
    }

    @GetMapping ("/{id}")
    public Result selectById(@PathVariable int id){
        Attendance attendance = attendanceService.selectById(id);
        if(attendance!=null){
            return Result.success(attendance);
        }else {
            return Result.error(404,"ID不存在");
        }
    }

    @GetMapping ("/chain/{attId}")
    public Result queryChain(@PathVariable int attId){
        ChainAttendance a = attendanceService.queryChain(attId);
        if(a!=null){
            return Result.success(a);
        }else {
            return Result.error(404,"链上查询失败");
        }
    }


    /** 按 attId 做链上核验（重算哈希比对链上值） */
    @GetMapping("/verify/{attId}")
    public Result<?> verify(@PathVariable Integer attId) {
        boolean r = attendanceService.verify(attId);
        if(r){
            return Result.success("链上核验通过");
        }else {
            return Result.error(404,"链上核验失败");
        }
    }

    @PostMapping("/add")
    public Result  add(@RequestBody Attendance attendance){
        try{
            int n = attendanceService.insert(attendance);
            if(n>0){
                return  Result.success();
            }else {
                return Result.error(500,"操作失败");
            }
        }catch (Exception e){
           return Result.error(500,"操作失败"+e.getMessage());
        }
    }

    //补充上链操作
    @PutMapping("/edit")
    public Result  edit(@RequestBody Attendance attendance) {
        int n = attendanceService.complement(attendance);
        if(n>0){
            return  Result.success();
        }else {
            return Result.error(500,"操作失败");
        }
    }



    /**
     * 获取月度考勤统计接口
     * @param month 月份参数，格式 yyyy-MM，例如 2026-12
     * @return 统一响应结果
     */
    @GetMapping("/monthlyStats")
    public Map<String, Object> getMonthlyStats(@RequestParam String month) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 简单校验格式
            if (!month.matches("\\d{4}-\\d{2}")) {
                result.put("code", 400);
                result.put("message", "月份格式错误，应为 yyyy-MM");
                return result;
            }

            List<AttendanceStatVO> stats = attendanceService.getMonthlyStats(month);
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", stats);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "服务器内部错误: " + e.getMessage());
        }
        return result;
    }


}

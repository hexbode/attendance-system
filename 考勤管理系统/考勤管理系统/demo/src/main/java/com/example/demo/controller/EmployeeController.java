
package com.example.demo.controller;

import com.example.demo.po.Employee;
import com.example.demo.service.EmployeeService;
import com.example.demo.vo.Result;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employee")
@CrossOrigin
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    /**
     * 查询所有员工
     * GET /employee/list
     */
    @GetMapping("/list")
    public Result<PageInfo<Employee>> selectAll(@RequestParam(defaultValue = "1") int pageNum,@RequestParam(defaultValue = "10")  int pageSize,String empName,Integer deptId,String startDate,String endDate) {

        return Result.success(employeeService.selectAll(pageNum,pageSize,empName,deptId,startDate,endDate));
    }

    /**
     * 根据ID查询员工
     * GET /employee/{id}
     */
    @GetMapping("/{id}")
    public Result<Employee> selectById(@PathVariable int id) {
        Employee employee = employeeService.selectById(id);
        if (employee != null) {
            return Result.success(employee);
        } else {
            // 假设 404 为业务上的“未找到”
            return Result.error(404, "员工不存在");
        }
    }

    /**
     * 新增员工
     * POST /employee/add
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Employee employee) {
        int rows = employeeService.insert(employee);
        if (rows > 0) {
            return Result.success();
        } else {
            return Result.error(500, "新增员工失败");
        }
    }

    /**
     * 修改员工信息
     * PUT /employee/edit
     */
    @PutMapping("/edit")
    public Result<Void> update(@RequestBody Employee employee) {
        int rows = employeeService.update(employee);
        if (rows > 0) {
            return Result.success();
        } else {
            return Result.error(500, "修改员工信息失败");
        }
    }

    /**
     * 删除员工
     * DELETE /employee/remove/{id}
     */
    @DeleteMapping("/remove/{id}")
    public Result<Void> remove(@PathVariable int id) {
        int rows = employeeService.deleteById(id);
        if (rows > 0) {
            return Result.success();
        } else {
            return Result.error(500, "删除员工失败");
        }
    }
}

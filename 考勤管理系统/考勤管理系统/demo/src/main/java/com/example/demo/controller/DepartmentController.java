package com.example.demo.controller;


import com.example.demo.po.Department;
import com.example.demo.service.DepartmentService;
import com.example.demo.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/department")
@CrossOrigin
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/list")   //请求的url
    public Result selectAll(@RequestParam(defaultValue = "1") int pageNum, @RequestParam(defaultValue = "10") int pageSize) {

        return Result.success(departmentService.selectAll(pageNum, pageSize));
    }

    @GetMapping("/{id}")
//    @ResponseBody
    public Result selectById(@PathVariable int id) {
        Department department = departmentService.selectById(id);
        if (department != null) {
            return Result.success(department);
        } else {
            return Result.error(404, "ID不存在");
        }
    }

    @PostMapping("/add")
    public Result add(@RequestBody Department department) {
        try {
            int n = departmentService.insert(department);
            if (n > 0) {
                return Result.success();
            } else {
                return Result.error(500, "操作失败");
            }
        } catch (Exception e) {
            return Result.error(500, "操作失败" + e.getMessage());
        }
    }

    @PutMapping("/edit")
    public Result update(@RequestBody Department department) {
        try {
            int n = departmentService.update(department);
            if (n > 0) {
                return Result.success();
            } else {
                return Result.error(500, "操作失败");
            }
        } catch (Exception e) {
            return Result.error(500, "操作失败" + e.getMessage());
        }
    }

    @DeleteMapping("/remove/{id}")
    public Result remove(@PathVariable int id) {
        int n = departmentService.deleteById(id);
        if (n > 0) {
            return Result.success();
        } else {
            return Result.error(500, "操作失败");
        }
    }
}
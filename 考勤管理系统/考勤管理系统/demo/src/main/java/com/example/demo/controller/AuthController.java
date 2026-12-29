package com.example.demo.controller;

import com.example.demo.mapper.SysUserMapper;
import com.example.demo.po.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 员工端 H5 登录接口（实训任务一）
 *
 * 与后台管理端的 /login 区别：
 * 1. 路径带 /api 前缀，前端 vite 代理直接透传，不需要 rewrite；
 * 2. 参数走 query（@RequestParam），不是 JSON body；
 * 3. 返回体是 {code:0,message:"ok",data:...}，code 为 0 才算成功。
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 员工登录：POST /api/auth/login?username=2026001&password=123456
     *
     * username 传的是工号（sys_user.emp_no），不是后台管理端的 username 字段
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam(value = "username", required = false) String username,
                                     @RequestParam(value = "password", required = false) String password) {
        if (username == null || password == null) {
            return fail("工号或密码不能为空");
        }
        SysUser user = sysUserMapper.selectByUsername(username.trim());
        if (user == null) {
            return fail("工号不存在");
        }
        if (!password.equals(user.getPassword())) {
            return fail("密码错误");
        }

        // 教学项目后端不签发 JWT，这里把前端路由守卫需要的字段原样返回
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", user.getUserId());
        data.put("empId", user.getEmpId());
        data.put("username", user.getUsername());
        data.put("password", user.getPassword());
        data.put("role", user.getRole());
        // 个人中心要展示的姓名 / 工号 / 部门，登录时一并返回，避免前端再请求一次
        data.put("empNo", user.getEmpNo());
        data.put("empName", user.getEmpName());
        data.put("deptId", user.getDeptId());
        data.put("deptName", user.getDeptName());
        data.put("avatar", user.getAvatar());
        return ok(data);
    }

    /** 员工端修改密码：PUT /api/auth/password?userId=1&oldPassword=123456&newPassword=654321 */
    @PutMapping("/password")
    public Map<String, Object> changePassword(@RequestParam(value = "userId", required = false) Integer userId,
                                              @RequestParam(value = "oldPassword", required = false) String oldPassword,
                                              @RequestParam(value = "newPassword", required = false) String newPassword) {
        if (userId == null || oldPassword == null || newPassword == null) {
            return fail("参数不完整");
        }
        if (newPassword.trim().isEmpty()) {
            return fail("新密码不能为空");
        }
        int rows = sysUserMapper.updatePassword(userId, oldPassword, newPassword);
        return rows > 0 ? ok(null) : fail("原密码错误");
    }

    /** 成功响应：code 0 */
    private Map<String, Object> ok(Object data) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", 0);
        body.put("message", "ok");
        body.put("data", data);
        return body;
    }

    /** 失败响应：code 1，message 为后端原文，前端拦截器会直接弹出来 */
    private Map<String, Object> fail(String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", 1);
        body.put("message", message);
        body.put("data", null);
        return body;
    }
}

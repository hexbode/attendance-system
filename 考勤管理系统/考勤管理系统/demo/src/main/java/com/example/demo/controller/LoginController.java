package com.example.demo.controller;

import com.example.demo.po.LoginVO;
import com.example.demo.vo.Result;
import com.example.demo.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
public class LoginController {

    @Autowired
    private LoginService loginService;

    /** POST /login  body: {"username":"admin","password":"123456"} */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) {
            return Result.error(400, "账号或密码不能为空");
        }
        LoginVO vo = loginService.login(username, password);

        return vo == null ? Result.error(400, "用户名或密码错误") : Result.success(vo);
    }

    /** POST /logout  header: Authorization: <token> */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        loginService.logout(token);
        return Result.success();
    }

    /** GET /user/info  用于刷新页面后恢复顶栏用户信息 */
    @GetMapping("/user/info")
    public Result<LoginVO> info(@RequestHeader(value = "Authorization", required = false) String token) {
        LoginVO vo = loginService.getByToken(token);
        return vo == null ? Result.error(401, "未登录或登录已过期") : Result.success(vo);
    }
}
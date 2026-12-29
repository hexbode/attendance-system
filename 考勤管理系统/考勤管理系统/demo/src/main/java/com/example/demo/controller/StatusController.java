package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 后端根路径状态页
 *
 * 背景：根路径原本被 LoginInterceptor 拦住，浏览器直接打开 http://localhost:8090/
 * 只会看到 {"code":401,"message":"未登录或登录已过期"}，很容易被误认为"服务没启动"。
 * 这里单独提供一个公开的状态页（已在 MyMvcConfig 中排除拦截），
 * 用来一眼确认服务是否正常，并列出常用接口与真正的前端地址。
 */
@RestController
public class StatusController {

    @Value("${server.port:8090}")
    private String port;

    @GetMapping(value = "/", produces = "text/html;charset=UTF-8")
    public String index() {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
                .append("<title>考勤后端服务 · 运行中</title><style>")
                .append("*{box-sizing:border-box}body{margin:0;padding:32px 20px;font-family:-apple-system,'PingFang SC','Microsoft YaHei',sans-serif;background:#f7f8fa;color:#323233}")
                .append(".wrap{max-width:640px;margin:0 auto}")
                .append(".card{background:#fff;border-radius:12px;padding:20px 22px;box-shadow:0 4px 16px rgba(31,59,99,.08)}")
                .append("h1{margin:0 0 6px;font-size:18px;color:#1f3b63}")
                .append(".ok{display:inline-flex;align-items:center;gap:6px;padding:2px 10px;border-radius:20px;background:#e7f8ee;color:#0a9f4e;font-size:12px}")
                .append(".dot{width:6px;height:6px;border-radius:50%;background:#0a9f4e}")
                .append(".meta{margin:10px 0 18px;font-size:12px;color:#8a97a8;line-height:1.9}")
                .append("h2{font-size:13px;color:#1f3b63;margin:18px 0 8px}")
                .append("ul{margin:0;padding-left:18px;font-size:12px;line-height:2;color:#646566}")
                .append("code{font-family:Consolas,monospace;color:#1677d2}")
                .append(".tip{margin-top:16px;padding:10px 12px;border-radius:8px;background:#fff8e8;border:1px solid #f6e2b3;font-size:12px;color:#8a6d3b;line-height:1.8}")
                .append("a{color:#1989fa;text-decoration:none}")
                .append("</style></head><body><div class=\"wrap\"><div class=\"card\">")
                .append("<h1>区块链考勤存证系统 · 后端服务</h1>")
                .append("<span class=\"ok\"><i class=\"dot\"></i>运行中</span>")
                .append("<div class=\"meta\">端口 ").append(port)
                .append("　·　当前时间 ").append(now)
                .append("<br>本地址只是后端接口服务，没有业务页面。</div>")

                .append("<h2>前端页面</h2><ul>")
                .append("<li>员工端 H5：<a href=\"http://localhost:5174\" target=\"_blank\">http://localhost:5174</a></li>")
                .append("<li>后台管理端：<a href=\"http://localhost:8082\" target=\"_blank\">http://localhost:8082</a>（需先启动该前端工程）</li>")
                .append("</ul>")

                .append("<h2>常用接口</h2><ul>")
                .append("<li><code>POST /login</code>　后台登录，JSON：{\"username\":\"2026001\",\"password\":\"123456\"}</li>")
                .append("<li><code>POST /api/auth/login?username=2026002&amp;password=123456</code>　员工端登录</li>")
                .append("<li><code>GET /api/attendance/today?empId=2</code>　今日考勤</li>")
                .append("<li><code>GET /api/attendance/list?empId=2&amp;month=2026-12</code>　月度考勤</li>")
                .append("<li><code>GET /api/attendance/stats?empId=2&amp;month=2026-12</code>　月度统计</li>")
                .append("</ul>")

                .append("<div class=\"tip\">说明：除 <code>/api/**</code>、<code>/login</code> 外，其余接口都需要请求头 <code>Authorization: token</code>，")
                .append("不带 token 访问会返回 401，这是正常的鉴权拦截，不是服务故障。</div>")
                .append("</div></div></body></html>");
        return html.toString();
    }
}

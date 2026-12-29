package com.example.demo.dto;

import lombok.Data;

/** 登录请求体：工号 + 密码 */
@Data
public class LoginDTO {
    private String empNo;
    private String password;
}

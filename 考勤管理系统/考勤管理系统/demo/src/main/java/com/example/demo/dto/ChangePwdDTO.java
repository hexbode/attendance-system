package com.example.demo.dto;

import lombok.Data;

/** 修改密码请求体：工号 + 原密码 + 新密码 + 确认密码 */
@Data
public class ChangePwdDTO {
    private String empNo;
    private String oldPassword;
    private String newPassword;
    private String confirmPassword;
}

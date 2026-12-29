package com.example.demo.po;

import lombok.Data;

/** 登录成功返回给前端的数据：刻意不包含 password */
@Data
public class LoginVO {
    private String  token;
    private Integer userId;
    private Integer empId;
    private String  username;
    private String  empName;
    private Integer role;
    private Integer deptId;
    private String  deptName;
    private String  avatar;
}
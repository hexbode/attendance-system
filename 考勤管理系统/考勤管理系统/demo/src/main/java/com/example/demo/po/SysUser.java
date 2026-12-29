package com.example.demo.po;

import lombok.Data;

/** sys_user 表实体，并携带联表查出的员工展示字段 */
@Data
public class SysUser {
    private Integer userId;
    private Integer empId;
    private String  username;
    private String  password;      // 只在服务端使用，永不返回前端
    private Integer role;          // 1管理员 2普通员工
    private String  empNo;
    private String  empName;
    private Integer deptId;
    private String  deptName;
    private String avatar;
}
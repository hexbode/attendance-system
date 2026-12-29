package com.example.demo.mapper;

import com.example.demo.po.Employee;
import com.example.demo.po.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysUserMapper {
    /** 按登录账号查询，联表带出姓名与部门名 */
    SysUser selectByUsername(String empNo);

    int insert(Employee employee);

    /** 员工端修改密码：原密码匹配才更新 */
    int updatePassword(@Param("userId") Integer userId,
                       @Param("oldPassword") String oldPassword,
                       @Param("newPassword") String newPassword);

}
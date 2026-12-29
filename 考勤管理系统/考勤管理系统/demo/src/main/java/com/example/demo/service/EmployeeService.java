package com.example.demo.service;


import com.example.demo.po.Employee;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 员工服务层接口
 * 定义业务逻辑规范，与Mapper层解耦
 */
public interface EmployeeService {

    /**
     * 根据ID查询员工
     * @param id 员工ID
     * @return 员工对象
     */
    Employee selectById(int id);

    /**
     * 查询所有员工
     * @return 员工列表
     */
    PageInfo<Employee> selectAll(int pageNum, int pageSize,String empName,Integer deptId,String startDate,String endDate);

    /**
     * 添加员工
     * @param employee 员工对象
     * @return 影响行数
     */
    int insert(Employee employee);

    /**
     * 修改员工信息
     * @param employee 员工对象
     * @return 影响行数
     */
    int update(Employee employee);

    /**
     * 根据ID删除员工
     * @param id 员工ID
     * @return 影响行数
     */
    int deleteById(int id);
}
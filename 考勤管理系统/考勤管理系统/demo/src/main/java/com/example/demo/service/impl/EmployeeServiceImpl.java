package com.example.demo.service.impl;

import com.example.demo.mapper.EmployeeMapper;
import com.example.demo.mapper.SysUserMapper;
import com.example.demo.po.Employee;
import com.example.demo.service.EmployeeService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 员工服务层实现类
 * 实现具体的业务逻辑，调用Mapper进行数据持久化操作
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public Employee selectById(int id) {
        // 这里可以添加额外的业务逻辑，例如权限校验、日志记录等
        return employeeMapper.selectById(id);
    }

    @Override
    public PageInfo<Employee> selectAll(int pageNum, int pageSize,String empName,Integer deptId,String startDate,String endDate) {
        PageHelper.startPage(pageNum,pageSize);
        return new PageInfo<>(employeeMapper.selectAll(empName,deptId,startDate,endDate));
    }

    @Override
    public int insert(Employee employee) {
        int n = employeeMapper.insert(employee);
        if(n>0){
            sysUserMapper.insert(employee);
        }
        return n;
    }

    @Override
    public int update(Employee employee) {
        // 业务逻辑示例：检查员工是否存在
        return employeeMapper.update(employee);
    }

    @Override
    public int deleteById(int id) {
        // 业务逻辑示例：软删除或关联数据检查
        return employeeMapper.deleteById(id);
    }
}
package com.example.demo.service.impl;

import com.example.demo.mapper.DepartmentMapper;
import com.example.demo.po.Department;
import com.example.demo.service.DepartmentService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    public Department selectById(int id) {
        return departmentMapper.selectById(id);
    }

    @Override
    public PageInfo<Department> selectAll(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        return  new PageInfo<>(departmentMapper.selectAll());
    }

    @Override
    public int insert(Department department) {
        return departmentMapper.insert(department);
    }

    @Override
    public int update(Department department) {
        return departmentMapper.update(department);
    }

    @Override
    public int deleteById(int id) {
        return departmentMapper.deleteById(id);
    }
}

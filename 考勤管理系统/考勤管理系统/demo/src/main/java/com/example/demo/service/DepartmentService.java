package com.example.demo.service;

import com.example.demo.po.Department;
import com.github.pagehelper.PageInfo;

public interface DepartmentService {
    //1.根据id查询
    Department selectById(int id);

    //2.查询所有
    PageInfo<Department> selectAll(int pageNum, int pageSize);

    //3.添加
    int insert(Department department);

    //4.修改
    int update(Department department);

    //5.根据id删除
    int deleteById(int id);

}

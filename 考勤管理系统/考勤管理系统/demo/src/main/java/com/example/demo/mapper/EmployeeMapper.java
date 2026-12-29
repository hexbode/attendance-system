package com.example.demo.mapper;

import com.example.demo.po.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
public interface EmployeeMapper {
    //    设计函数：1.需要什么参数；2.返回什么类型
    //select ,insert,update,delete
    //find  ,add    ,edit   ,remove
    //1.根据id查询
    Employee selectById(int id);

    //2.查询所有
    List<Employee> selectAll(@Param("empName") String empName,@Param("deptId") Integer deptId,@Param("startDate") String startDate,@Param("endDate") String endDate);

    //3.添加
    int insert(Employee employee);

    //4.修改
    int update(Employee employee);

    //5.根据id删除
    int deleteById(int id);


}

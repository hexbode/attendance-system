package com.example.demo.mapper;

import com.example.demo.po.Department;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.util.List;
@Mapper
public interface DepartmentMapper {
//    设计函数：1.需要什么参数；2.返回什么类型
        //select ,insert,update,delete
        //find  ,add    ,edit   ,remove
     //1.根据id查询
     Department selectById(int id);

    //2.查询所有
    List<Department> selectAll();

    //3.添加
    int insert(Department department);

    //4.修改
    int update(Department department);

    //5.根据id删除
    int deleteById(int id);


}

package com.example.demo.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Employee {
    private Integer empId;
    private String empNo;
    private String empName;
    private Integer sex;
    private String phone;
    private Integer deptId;
    private String entryDate;
    private String remark;

    private String avatar;



    private Department department;

}

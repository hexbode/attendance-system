package com.example.demo.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Attendance {
    private Integer attId;
    private Integer empId;
    private String attDate;
    private String clockInTime;
    private String clockOutTime;
    private Integer attStatus;
    private String attDesc;

    private Integer recordId;
    private String recordHash;
    private String txHash;
    private Integer blockNumber;
    private Integer chainStatus;
    private String chainTime;

    private Employee employee;

}

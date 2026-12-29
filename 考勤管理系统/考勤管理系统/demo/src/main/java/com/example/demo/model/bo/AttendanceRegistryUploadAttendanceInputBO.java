package com.example.demo.model.bo;

import java.lang.Object;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRegistryUploadAttendanceInputBO {
  private BigInteger recordId;

  private BigInteger empId;

  private BigInteger attDate;

  private BigInteger clockIn;

  private BigInteger clockOut;

  private BigInteger attStatus;

  private byte[] dataHash;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(recordId);
    args.add(empId);
    args.add(attDate);
    args.add(clockIn);
    args.add(clockOut);
    args.add(attStatus);
    args.add(dataHash);
    return args;
  }
}

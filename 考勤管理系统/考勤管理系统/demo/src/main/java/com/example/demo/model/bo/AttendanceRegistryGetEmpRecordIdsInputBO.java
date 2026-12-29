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
public class AttendanceRegistryGetEmpRecordIdsInputBO {
  private BigInteger empId;

  private BigInteger offset;

  private BigInteger limit;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(empId);
    args.add(offset);
    args.add(limit);
    return args;
  }
}

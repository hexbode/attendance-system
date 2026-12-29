package com.example.demo.model.bo;

import java.lang.Object;
import java.lang.String;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRegistryBindEmployeeWalletInputBO {
  private BigInteger empId;

  private String wallet;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(empId);
    args.add(wallet);
    return args;
  }
}

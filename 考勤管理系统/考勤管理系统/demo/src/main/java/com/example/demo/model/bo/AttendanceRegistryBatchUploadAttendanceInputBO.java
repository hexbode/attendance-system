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
public class AttendanceRegistryBatchUploadAttendanceInputBO {
  private List<BigInteger> recordIds;

  private List<BigInteger> empIds;

  private List<BigInteger> attDates;

  private List<BigInteger> clockIns;

  private List<BigInteger> clockOuts;

  private List<BigInteger> attStatuses;

  private List<byte[]> dataHashes;

  public List<Object> toArgs() {
    List args = new ArrayList();
    args.add(recordIds);
    args.add(empIds);
    args.add(attDates);
    args.add(clockIns);
    args.add(clockOuts);
    args.add(attStatuses);
    args.add(dataHashes);
    return args;
  }
}

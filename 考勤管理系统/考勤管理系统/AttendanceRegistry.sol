// SPDX-License-Identifier: MIT
pragma solidity ^0.6.10;

/**
 * @title AttendanceRegistry
 * @dev 考勤存证合约【无管理员权限版本】
 * 所有账户都可以上传考勤、绑定员工钱包，仅用于实训演示，无访问控制
 * recordId = attendance.att_id，一对一锚定。
 * 链上只存"可查询、可核验"的结构化字段 + 明细哈希，att_desc 等文本留链下。
 */
contract AttendanceRegistry {

    address public admin;

    struct AttendanceRecord {
        uint256 empId;      // employee.emp_id
        uint256 attDate;    // yyyyMMdd，如 20261104
        uint256 clockIn;    // 签到 unix 秒，0 表示无
        uint256 clockOut;   // 签退 unix 秒，0 表示无
        uint8   attStatus;  // 0正常 1迟到 2早退 3旷工
        bytes32 dataHash;   // 明细哈希
        bool    exists;
    }

    mapping(uint256 => AttendanceRecord) private records;        // att_id => 记录
    mapping(uint256 => address) public  employeeWallets;         // emp_id => 员工地址
    mapping(uint256 => uint256[]) private empRecordIds;          // emp_id => att_id 列表

    event AttendanceLogged(
        uint256 indexed recordId,
        uint256 indexed empId,
        uint256 attDate,
        uint8   attStatus,
        bytes32 dataHash,
        address operator
    );
    event EmployeeWalletBound(uint256 empId, address wallet, address operator);
    event AdminChanged(address oldAdmin, address newAdmin);

    constructor() public {
        admin = msg.sender;
    }

    /// 绑定员工链上地址（任意账户都可以调用）
    function bindEmployeeWallet(uint256 empId, address wallet) public {
        require(wallet != address(0), "invalid wallet");
        employeeWallets[empId] = wallet;
        emit EmployeeWalletBound(empId, wallet, msg.sender);
    }

    /// 单条考勤上链（任意账户都可以调用）
    function uploadAttendance(
        uint256 recordId,
        uint256 empId,
        uint256 attDate,
        uint256 clockIn,
        uint256 clockOut,
        uint8   attStatus,
        bytes32 dataHash
    ) public {
        require(!records[recordId].exists, "record exists");
        require(attStatus <= 3, "invalid status");
        require(dataHash != bytes32(0), "empty hash");

        records[recordId] = AttendanceRecord(
            empId, attDate, clockIn, clockOut, attStatus, dataHash, true
        );
        empRecordIds[empId].push(recordId);

        emit AttendanceLogged(recordId, empId, attDate, attStatus, dataHash, msg.sender);
    }

    /// 批量上链，一次交易写多条，节省 gas；已存在的自动跳过（幂等）
    function batchUploadAttendance(
        uint256[] memory recordIds,
        uint256[] memory empIds,
        uint256[] memory attDates,
        uint256[] memory clockIns,
        uint256[] memory clockOuts,
        uint8[]   memory attStatuses,
        bytes32[] memory dataHashes
    ) public {
        uint256 len = recordIds.length;
        require(len > 0 && len <= 100, "invalid length");
        require(len == empIds.length && len == attDates.length
             && len == clockIns.length && len == clockOuts.length
             && len == attStatuses.length && len == dataHashes.length, "length mismatch");

        for (uint256 i = 0; i < len; i++) {
            if (records[recordIds[i]].exists) continue;
            if (attStatuses[i] > 3 || dataHashes[i] == bytes32(0)) continue;
            records[recordIds[i]] = AttendanceRecord(
                empIds[i], attDates[i], clockIns[i], clockOuts[i],
                attStatuses[i], dataHashes[i], true
            );
            empRecordIds[empIds[i]].push(recordIds[i]);
            emit AttendanceLogged(recordIds[i], empIds[i], attDates[i], attStatuses[i], dataHashes[i], msg.sender);
        }
    }

    /// 查询单条
    function getAttendance(uint256 recordId) public view returns (
        uint256 empId, uint256 attDate, uint256 clockIn, uint256 clockOut,
        uint8 attStatus, bytes32 dataHash, bool exists
    ) {
        AttendanceRecord storage r = records[recordId];
        return (r.empId, r.attDate, r.clockIn, r.clockOut, r.attStatus, r.dataHash, r.exists);
    }

    /// 核验：链下重算的 hash 是否与链上一致
    function verify(uint256 recordId, bytes32 dataHash) public view returns (bool) {
        AttendanceRecord storage r = records[recordId];
        return r.exists && r.dataHash == dataHash;
    }

    /// 员工考勤记录数
    function getEmpRecordCount(uint256 empId) public view returns (uint256) {
        return empRecordIds[empId].length;
    }

    /// 员工考勤记录分页（记录多时必须分页，避免返回超长数组）
    function getEmpRecordIds(uint256 empId, uint256 offset, uint256 limit)
        public view returns (uint256[] memory)
    {
        uint256[] storage all = empRecordIds[empId];
        if (offset >= all.length) {
            return new uint256[](0);
        }
        uint256 end = offset + limit;
        if (end > all.length) end = all.length;
        uint256[] memory page = new uint256[](end - offset);
        for (uint256 i = offset; i < end; i++) {
            page[i - offset] = all[i];
        }
        return page;
    }

    // changeAdmin 这里保留了，但是现在没有函数调用它了，你嫌多余可以直接删掉这一整个函数
    function changeAdmin(address newAdmin) public {
        require(newAdmin != address(0), "invalid admin");
        emit AdminChanged(admin, newAdmin);
        admin = newAdmin;
    }
}

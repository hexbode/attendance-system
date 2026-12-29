package com.example.demo.service.impl;

import com.example.demo.mapper.SysUserMapper;
import com.example.demo.po.LoginVO;
import com.example.demo.po.SysUser;
import com.example.demo.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private SysUserMapper sysUserMapper;

    /** 教学级会话表：token -> 用户。重启服务即清空；生产请换 Redis / JWT */
    private static final Map<String, LoginVO> TOKENS = new ConcurrentHashMap<>();

    @Override
    public LoginVO login(String username, String password) {
        SysUser u = sysUserMapper.selectByUsername(username);
        // 课堂库是明文口令；生产必须改为 BCrypt.matches(明文, 密文)
        if (u == null || !password.equals(u.getPassword())) {
            return null;
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(u.getUserId());
        vo.setEmpId(u.getEmpId());
        vo.setUsername(u.getUsername());
        vo.setEmpName(u.getEmpName());
        vo.setRole(u.getRole());
        vo.setDeptId(u.getDeptId());
        vo.setDeptName(u.getDeptName());
        vo.setAvatar(u.getAvatar());
        TOKENS.put(token, vo);
        return vo;
    }

    @Override
    public LoginVO getByToken(String token) {
        return token == null ? null : TOKENS.get(token);
    }

    @Override
    public void logout(String token) {
        if (token != null) TOKENS.remove(token);
    }
}
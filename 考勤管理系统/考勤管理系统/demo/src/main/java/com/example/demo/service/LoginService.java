package com.example.demo.service;

import com.example.demo.po.LoginVO;

public interface LoginService {
    LoginVO login(String username, String password);
    LoginVO getByToken(String token);
    void    logout(String token);
}
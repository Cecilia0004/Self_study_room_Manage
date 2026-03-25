package com.example.demo15test11.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo15test11.entity.SysUser;
import com.example.demo15test11.util.Result;

import java.util.List;

public interface SysUserService extends IService<SysUser> {
    // 登录方法：参数是账号、密码、角色；返回Result（包含用户信息）
    Result<SysUser> login(String userNo,String password,String role);

    // 注册方法
    boolean register(SysUser sysUser);
    // 检查用户编号是否已存在
    boolean isUserNoExists(String userNo);

    List<SysUser> search2(String kw, Integer role, Integer status);
}

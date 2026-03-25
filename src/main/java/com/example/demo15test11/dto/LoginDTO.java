package com.example.demo15test11.dto;

import lombok.Data;

// 登录请求参数
@Data
public class LoginDTO {
    private String userNo;  // 用户编号（学号/工号）
    private String password; // 密码（前端传明文，后端验证）
    private String role;// 前端传的角色（user/admin）
}

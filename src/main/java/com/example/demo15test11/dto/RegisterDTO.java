package com.example.demo15test11.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    private String userNo;      // 用户编号
    private String username;    // 用户名
    private String password;    // 密码（明文）
    private Integer role;       // 角色：1-学生 2-管理员
    private String phone;       // 电话（可选）
    private String email;       // 邮箱（可选）
}
package com.example.demo15test11.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data  // Lombok注解，简化代码
@TableName("sys_user")  // 对应数据库表名
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;         // 主键ID
    private String userNo;   // 用户编号（学号/工号）
    private String username; // 用户名
    private String password; // 加密后的密码
    private Integer role;    // 角色：1-学生，2-管理员（用Integer接收TINYINT）
    private String phone;    // 联系电话
    private String email;    // 邮箱
    private Integer status = 1;  // 状态：1-正常，0-禁用
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
}

package com.example.demo15test11.controller;

import com.example.demo15test11.dto.RegisterDTO;
import com.example.demo15test11.entity.SysUser;
import com.example.demo15test11.mapper.SysUserMapper;
import com.example.demo15test11.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {
    @Resource
    private SysUserMapper sysUserMapper; // 注入用户Mapper
    @Resource
    private SysUserService sysUserService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(); // 密码加密器

    // 新增：修改用户信息（含密码）
    @PostMapping("/updateUserInfo")
    public Map<String, Object> updateUserInfo(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long userId = Long.parseLong(params.get("userId").toString());
            String oldPwd = params.get("oldPwd").toString();
            String newPwd = params.get("newPwd").toString();
            String phone = params.get("phone").toString();
            String email = params.get("email").toString();

            // 1. 查询用户原密码
            SysUser user = sysUserMapper.selectById(userId);
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在！");
                return result;
            }

            // 2. 验证原密码是否正确
            if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
                result.put("success", false);
                result.put("message", "原密码输入错误！");
                return result;
            }

            // 3. 加密新密码并更新用户信息
            String encryptedNewPwd = passwordEncoder.encode(newPwd);
            user.setPassword(encryptedNewPwd);
            user.setPhone(phone);
            user.setEmail(email);

            int updateCount = sysUserMapper.updateById(user);
            if (updateCount > 0) {
                result.put("success", true);
                result.put("message", "信息修改成功！");
            } else {
                result.put("success", false);
                result.put("message", "修改失败，请重试！");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "系统异常：" + e.getMessage());
        }
        return result;
    }
    // 新增注册接口
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterDTO registerDTO) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 1. 检查用户编号是否已存在
            if (sysUserService.isUserNoExists(registerDTO.getUserNo())) {
                result.put("code", 500);
                result.put("msg", "用户编号已存在！");
                return result;
            }

            // 2. 转换DTO为实体类
            SysUser sysUser = new SysUser();
            sysUser.setUserNo(registerDTO.getUserNo());
            sysUser.setUsername(registerDTO.getUsername());
            sysUser.setPassword(registerDTO.getPassword()); // 明文，Service中加密
            sysUser.setRole(registerDTO.getRole());
            sysUser.setPhone(registerDTO.getPhone());
            sysUser.setEmail(registerDTO.getEmail());

            // 3. 调用Service注册
            boolean success = sysUserService.register(sysUser);
            if (success) {
                result.put("code", 200);
                result.put("msg", "注册成功");
            } else {
                result.put("code", 500);
                result.put("msg", "注册失败，请重试");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "系统异常：" + e.getMessage());
        }
        return result;
    }


}

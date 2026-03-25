package com.example.demo15test11.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo15test11.entity.SysUser;
import com.example.demo15test11.mapper.SysUserMapper;
import com.example.demo15test11.service.SysUserService;
import com.example.demo15test11.util.Result;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;


@Service  // 标识为Spring服务类
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    // 注入Spring Security的BCrypt密码编码器（已在SecurityConfig中配置）
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Resource
    private SysUserMapper sysUserMapper;
    // 密码加密器（与登录一致）
    private final BCryptPasswordEncoder pwEncoder = new BCryptPasswordEncoder();
    @Override
    public Result<SysUser> login(String userNo, String password, String role){

//       1. 先检查传递的参数是否为空，后续再判定正误
        if (userNo == null||userNo.isEmpty()){
            return Result.error("账号不能为空！");
        }
        if (password == null||password.isEmpty()){
            return Result.error("密码不能为空！");
        }
        if (!"user".equals(role)&&!"admin".equals(role)){
            return Result.error("角色选择错误！");
        }
//        将前端角色转换为数字1/2
        Integer dbRole = "user".equals(role) ? 1 : 2;
        // 3. 根据“账号+数字角色”查数据库
        SysUser user = baseMapper.selectByUserNoAndRole(userNo,dbRole);
        if (user == null){
            return Result.error("账号不存在或角色选错了！");
        }
        // 4. 用BCrypt比对密码：前端明文 vs 数据库密文
        if (!passwordEncoder.matches(password,user.getPassword())){
            return Result.error("密码错误！");
        }
//        boolean isPwdRight = BCryptUtil.match(password,user.getPassword());
//        if (!isPwdRight){
//            return Result.error("密码错误！");
//        }
//        5.登录成功
        user.setPassword(null);
        return Result.success(user,"登录成功！");

    }

    @Override
    public boolean register(SysUser sysUser) {
        // 1. 加密密码
        String encryptedPwd = pwEncoder.encode(sysUser.getPassword());
        sysUser.setPassword(encryptedPwd);
        // 2. 插入数据库
        return sysUserMapper.insert(sysUser) > 0;
    }

    @Override
    public boolean isUserNoExists(String userNo) {
        // 查询用户编号是否已存在
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUserNo, userNo);
        return sysUserMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public List<SysUser> search2(String kw, Integer role, Integer status){
        return lambdaQuery()
                .like(kw != null && !kw.isBlank(), SysUser::getUserNo, kw)
                .or()
                .like(kw != null && !kw.isBlank(), SysUser::getUsername, kw)
                .eq(role != null, SysUser::getRole, role)
                .eq(status != null, SysUser::getStatus, status)
                .list();
    }

}

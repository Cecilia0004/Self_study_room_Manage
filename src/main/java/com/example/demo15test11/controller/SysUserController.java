package com.example.demo15test11.controller;

import com.example.demo15test11.dto.LoginDTO;
import com.example.demo15test11.entity.SysUser;
import com.example.demo15test11.service.SysUserService;
import com.example.demo15test11.util.Result;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController  // 标识为接口控制器，返回JSON
@RequestMapping("/user")  // 接口前缀：http://localhost:8080/user/xxx
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    // 登录接口：POST请求，接收JSON参数
    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody LoginDTO loginDTO, HttpSession session) {
        // 调用Service的登录方法
        Result<SysUser> result = sysUserService.login(loginDTO.getUserNo(), loginDTO.getPassword(), loginDTO.getRole());
        // 如果登录成功，把用户信息存到Session（防止未登录直接访问页面）
        if (result.getCode() == 200){
            session.setAttribute("loginUser",result.getData());
        }
        // 返回结果给前端
        return result;
    }

    /* ===================== 管理员-用户列表 & 搜索 ===================== */
    @GetMapping("/users")              // 原 /user 前缀不变
    public List<SysUser> listAll(){
        return sysUserService.list();   // MyBatis-Plus 内置方法
    }

    @GetMapping("/users/search")       // 原 /user 前缀不变
    public List<SysUser> search(@RequestParam String kw){
        return sysUserService.lambdaQuery()
                .like(SysUser::getUserNo, kw)
                .or()
                .like(SysUser::getUsername, kw)
                .or()
                .like(SysUser::getPhone, kw)
                .list();
    }
    /* 根据ID查询用户（弹窗回显） */
    @GetMapping("/user/{id}")
    public SysUser getUserById(@PathVariable Long id){
        return sysUserService.getById(id);
    }

    /* 保存修改（不含密码） */
    @PostMapping("/user/update")
    public Result<Void> updateUser(@RequestBody SysUser user){
        // 前端不传password，这里只更新允许字段
        sysUserService.lambdaUpdate()
                .set(SysUser::getPhone,   user.getPhone())
                .set(SysUser::getEmail,   user.getEmail())
                .set(SysUser::getRole,    user.getRole())
                .set(SysUser::getStatus,  user.getStatus())
                .set(SysUser::getUpdateTime, LocalDateTime.now())
                .eq(SysUser::getId,       user.getId())
                .update();
        return Result.success();
    }

    /* 一键重置密码为 123456（BCrypt 加密） */
    @PostMapping("/user/resetPwd")
    public Result<Void> resetPwd(@RequestParam Long id){
        String encrypted = new BCryptPasswordEncoder().encode("123456");
        sysUserService.lambdaUpdate()
                .set(SysUser::getPassword, encrypted)
                .set(SysUser::getUpdateTime, LocalDateTime.now())
                .eq(SysUser::getId, id)
                .update();
        return Result.success();
    }

    /* 快速切换状态（禁用/启用） */
    @PostMapping("/user/toggleStatus")
    public Result<Void> toggleStatus(@RequestParam Long id){
        SysUser u = sysUserService.getById(id);
        Integer newStatus = u.getStatus() == 1 ? 0 : 1;
        sysUserService.lambdaUpdate()
                .set(SysUser::getStatus, newStatus)
                .set(SysUser::getUpdateTime, LocalDateTime.now())
                .eq(SysUser::getId, id)
                .update();
        return Result.success();
    }

    /* 复合搜索：关键字 + 角色 + 状态 */
    @GetMapping("/users/search2")
    public List<SysUser> search2(@RequestParam(required = false) String kw,
                                 @RequestParam(required = false) Integer role,
                                 @RequestParam(required = false) Integer status){
        return sysUserService.search2(kw, role, status);
    }

    /* 管理员后台：新增用户 */
    @PostMapping("/user/add")
    public Result<Void> addUser(@RequestBody SysUser user){
        if (sysUserService.isUserNoExists(user.getUserNo())){
            return Result.error("用户编号已存在");
        }
        boolean ok = sysUserService.register(user);   // 通过 Service 调用
        return ok ? Result.success() : Result.error("新增失败");
    }

}

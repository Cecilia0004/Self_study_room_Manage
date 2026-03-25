package com.example.demo15test11.controller;

import com.example.demo15test11.entity.SysUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/page")  // 统一页面跳转前缀
public class PageController {
    // 映射访问/login.html的请求到templates下的login.html
    //跳登录页
    @GetMapping("/login")
    public String toLoginPage() {
        return "redirect:/login.html"; // 返回模板文件名（不用加.html）
    }
    //跳用户页（必须是“学生”且已登录）

    @GetMapping("/user")
    public String toUser(HttpSession session, Model model){
        SysUser user = (SysUser) session.getAttribute("loginUser");//为什么代码这样写，语法是吗 用HttpSession存登录状态，防止未登录直接访问页面；
        if (user == null||user.getRole()!=1){
            return "redirect:/login.html";
        }
        System.out.println("用户信息: " + user);
        model.addAttribute("loginUser", user);
        return "user";
    }
    // 跳管理员页面（必须是“管理员”且已登录）
    @GetMapping("/admin")
    public String toAdmin(HttpSession session){
        SysUser user = (SysUser) session.getAttribute("loginUser");
        if ((user == null||user.getRole()!= 2)){
            return "redirect:/login.html";
        }
        return "admin";
    }

    @GetMapping("/register")
    public String toRegister() {
        return "register";
    }
}//登录界面跳转

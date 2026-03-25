package com.example.demo15test11.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 密码加密器（必须有）
    @Bean
    public PasswordEncoder passwordEncoder() {
        // 直接用无参构造（自动兼容$2a/$2b/$2y版本，覆盖你的数据库密码格式）
        return new BCryptPasswordEncoder();
    }

    // 核心过滤链（彻底关闭默认拦截）
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. 关闭CSRF（否则POST请求被拦截）
                .csrf(csrf -> csrf.disable())

                // 2. 放行所有请求（临时测试，后续再加权限）
                .authorizeHttpRequests(auth -> auth.requestMatchers("/login.html", "/page/register","/page/admin","/page/user", "/css/**", "/js/**").permitAll().anyRequest().permitAll())

                // 3. 关闭默认表单登录
                .formLogin(form -> form.disable())

                // 4. 关闭HTTP Basic认证
                .httpBasic(basic -> basic.disable())

                // 5. 保留Session
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                );

        return http.build();
    }
}


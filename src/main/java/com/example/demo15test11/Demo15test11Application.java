package com.example.demo15test11;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.demo15test11.mapper")  // 添加这行
public class Demo15test11Application {

    public static void main(String[] args) {
        SpringApplication.run(Demo15test11Application.class, args);
    }

}
//http://localhost:8080/login.html

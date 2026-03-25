package com.example.demo15test11.util;

import lombok.Data;

// 统一返回结果
@Data
public class Result<T> {
    private Integer code;  // 状态码：200成功，500失败
    private String msg;    // 提示信息
    private T data;        // 返回数据

    // 成功（无数据）
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        return result;
    }

    // 成功（带数据）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    // 新增：成功（带数据+自定义消息）
    public static <T> Result<T> success(T data,String msg) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }


    // 失败
    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }
}
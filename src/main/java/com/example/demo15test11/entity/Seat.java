package com.example.demo15test11.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Seat {
    private Long id;                // 适配数据库bigint类型
    private Long roomId;            // 关联自习室ID（bigint）
    private String seatNo;          // 座位编号（seat_no）
    private Integer status;         // 座位状态：1-可用，0-损坏
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
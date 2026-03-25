package com.example.demo15test11.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class StudyRoom {
    private Long id;
    private String roomName;      // 驼峰（匹配数据库room_name）
    private String location;
    private Integer totalSeats;   // 驼峰（匹配数据库total_seats）
    private LocalTime openTime;
    private LocalTime closeTime;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    // 修正：新增字段改为驼峰命名（匹配MyBatis自动映射）
    private Integer availableSeats;   // 对应数据库available_seats
    private Integer occupiedSeats;    // 对应数据库occupied_seats
    private Integer remainSeats;      // 对应数据库remain_seats（或后端计算的）
    public StudyRoom(){}
}
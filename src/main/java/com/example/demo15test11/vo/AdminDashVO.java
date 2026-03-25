package com.example.demo15test11.vo;

import lombok.Data;
@Data
public class AdminDashVO {
    private Long totalUsers;      // 总用户数
    private Long todayReserves;   // 今日预约数
    private Long totalRooms;      // 自习室总数
    private Long remainSeats;     // 剩余座位总数（seat.status=1 且未被预约）
}
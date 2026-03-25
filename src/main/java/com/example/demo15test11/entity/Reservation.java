package com.example.demo15test11.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class Reservation {
    private Long id;                // 适配数据库bigint类型
    private Long userId;            // 预约用户ID（bigint）
    private Long roomId;            // 预约自习室ID（bigint）
    private Long seatId;            // 预约座位ID（bigint）
    private LocalDate reserveDate;  // 预约日期
    private LocalTime startTime;    // 开始时间
    private LocalTime endTime;      // 结束时间
    private Integer reserveStatus;  // 预约状态：1-待签到，2-已签到，3-已取消，4-已完成，5-违约
    private LocalDateTime checkinTime; // 签到时间
    private LocalDateTime checkoutTime; // 离开时间
    private Integer leaveStatus;    // 暂离状态：0-未暂离，1-暂离中
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 扩展字段（用于前端展示）
    private String roomName;        // 自习室名称
    private String seatNo;          // 座位编号
    // 已有其他字段
    private Integer auditStatus;   // 1-待审核 2-已通过 3-已驳回
    // 用于弹窗回显
    private String userNo;
    private String username;
}

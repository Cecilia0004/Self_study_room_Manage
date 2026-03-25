package com.example.demo15test11.vo;

import lombok.Data;

@Data
public class TodayReserveVO {
    private Long id;
    private String username;
    private String roomName;
    private String seatNo;
    private String reserveDate;
    private String startTime;
    private String endTime;
    private Integer auditStatus; // 统一用 auditStatus，不要混用
}

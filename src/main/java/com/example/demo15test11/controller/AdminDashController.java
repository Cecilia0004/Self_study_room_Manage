package com.example.demo15test11.controller;

import com.example.demo15test11.entity.Reservation;
import com.example.demo15test11.service.ReservationService;
import com.example.demo15test11.service.StudyRoomService;
import com.example.demo15test11.util.Result;
import com.example.demo15test11.vo.AdminDashVO;
import com.example.demo15test11.vo.TodayReserveVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminDashController {
    @Resource
    private StudyRoomService studyRoomService;

    @GetMapping("/dash")
    public AdminDashVO dash(){
        return studyRoomService.getDashBoard();
    }


    @GetMapping("/todayReserve")
    public List<TodayReserveVO> today(){
        return studyRoomService.getTodayReservations();
    }

//    @GetMapping("/allReservations")
//    public List<Reservation> allReservations() {
//        return reservationService.listAllForAudit();   // 已有 SQL，直接返回实体
//    }

    /* ===== 以下全部是新增 ===== */
    @Resource
    private ReservationService reservationService;   // 已存在，直接注入

    /**
     * 管理端：返回全部预约记录（含所有审核状态）
     */
    @GetMapping("/allReservations")
    public List<Reservation> allReservations(){
        return reservationService.listAllForAudit();
    }

    /**
     * 管理端：取消预约（审核状态→已取消）
     */
    @PostMapping("/cancelReserve")
    public Result<Void> cancelReserve(@RequestParam Long id){
        reservationService.updateAuditStatus(id, 4);
        return Result.success();
    }

    /**
     * 管理端：重新审核（审核状态→待审核）
     */
    @PostMapping("/reAudit")
    public Result<Void> reAudit(@RequestParam Long id){
        reservationService.updateAuditStatus(id, 1);
        return Result.success();
    }

    /**
     * 批量通过（只对待审核）
     */
    @PostMapping("/batchPass")
    public Result<Void> batchPass(@RequestParam List<Long> ids){
        ids.forEach(id -> reservationService.updateAuditStatus(id, 2));
        return Result.success();
    }

    /**
     * 批量驳回（只对待审核）
     */
    @PostMapping("/batchReject")
    public Result<Void> batchReject(@RequestParam List<Long> ids){
        ids.forEach(id -> reservationService.updateAuditStatus(id, 3));
        return Result.success();
    }


}

package com.example.demo15test11.controller;

import com.example.demo15test11.entity.Reservation;
import com.example.demo15test11.entity.Seat;
import com.example.demo15test11.service.ReservationService;
import com.example.demo15test11.service.SeatService;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReservationController {
    @Resource
    private SeatService seatService;
    @Resource
    private ReservationService reservationService;
    // 1. 根据自习室ID查询座位
    @GetMapping("/getSeatsByRoomId")
    public List<Seat> getSeatsByRoomId(@RequestParam() Long roomId){
        return seatService.getSeatsByRoomId(roomId);
    }

    // 2. 提交预约
    @PostMapping("/submitReservation")
    public Map<String,Object> submitReservation(@RequestBody Reservation reservation){
        Map<String,Object> result = new HashMap<>();//作用是什么？
        try {
            boolean success = reservationService.submitReservation(reservation);
            result.put("success",success);
            if (success){
                result.put("message", "预约成功");
            }else {
                result.put("message", "该座位已被预约，请选择其他座位");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "系统异常：" + e.getMessage());
        }
        return result;
        }

    // 3. 查询我的预约
    @GetMapping("/getMyReservations")
    public List<Reservation> getMyReservations(@RequestParam Long userId){
        return reservationService.getMyReservations(userId);
    }
    // 4. 取消预约
    @PostMapping("/cancelReservation")
    public Map<String,Object> cancelReservation(@RequestParam Long reserveId){
        Map<String,Object> result = new HashMap<>();
        try {
            boolean success = reservationService.cancelReservation(reserveId);
            result.put("success", success);
            result.put("message", success ? "取消成功" : "取消失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "系统异常：" + e.getMessage());
        }
        return result;
        }
    // 签到接口：将状态改为2（已签到）
    @PostMapping("/signIn")
    public Map<String,Object> signIn(@RequestParam Long reserveId){
        Map<String,Object> result = new HashMap<>();
        try {
            // 更新预约状态为2（已签到）
            boolean success = reservationService.updateReserveStatus(reserveId, 2);
            result.put("success", success);
            result.put("message", success ? "签到成功" : "签到失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "系统异常：" + e.getMessage());
        }
        return result;
    }

    // 签退接口：将状态改为4（已完成）
    @PostMapping("/signOut")
    public Map<String, Object> signOut(@RequestParam Long reserveId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 1. 通过Service查询预约对应的座位ID（不再直接调用Mapper）
            Reservation reservation = reservationService.getReservationById(reserveId);
            if (reservation == null) {
                result.put("success", false);
                result.put("message", "预约记录不存在");
                return result;
            }
            // 2. 更新预约状态为4（已完成）
            boolean updateSuccess = reservationService.updateReserveStatus(reserveId, 4);
            // 3. 解锁座位（置为可用）
            boolean seatSuccess = seatService.updateSeatStatus(reservation.getSeatId(), 1);

            result.put("success", updateSuccess && seatSuccess);
            result.put("message", updateSuccess && seatSuccess ? "签退成功" : "签退失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "系统异常：" + e.getMessage());
        }
        return result;
    }
}



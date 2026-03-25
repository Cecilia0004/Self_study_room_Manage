package com.example.demo15test11.controller;

import com.example.demo15test11.entity.Reservation;
import com.example.demo15test11.mapper.ReservationMapper;
import com.example.demo15test11.service.ReservationService;
import com.example.demo15test11.util.Result;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AuditController {
    @Resource
    private ReservationService reservationService;

    @GetMapping("/auditDetail")
    public Reservation auditDetail(@RequestParam Long id){
        return reservationService.getAuditDetail(id);
    }

    @PostMapping("/auditPass")
    public Result<Void> auditPass(@RequestParam Long id){
        reservationMapper.updateAuditStatus(id, 2);   // 2=已通过
        return Result.success();
    }

    @PostMapping("/auditReject")
    public Result<Void> auditReject(@RequestParam Long id){
        reservationMapper.updateAuditStatus(id, 3);   // 3=已驳回
        return Result.success();
    }

    @Resource
    private ReservationMapper reservationMapper;
    @DeleteMapping("/deleteReserve")
    public Result<Void> deleteReserve(@RequestParam Long id){
        reservationMapper.deleteById(id);         // 物理删除
        return Result.success();
    }
}
//管理员首页弹窗
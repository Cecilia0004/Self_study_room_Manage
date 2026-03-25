package com.example.demo15test11.service;

import com.example.demo15test11.entity.Reservation;

import java.util.List;

public interface ReservationService {
    boolean submitReservation(Reservation reservation);
    List<Reservation> getMyReservations(Long userId);
    boolean cancelReservation(Long reserveId);
    // 新增：修改预约状态的方法
    boolean updateReserveStatus(Long reserveId, Integer status);
    // 新增：根据ID查询预约
    Reservation getReservationById(Long reserveId);
    Reservation getAuditDetail(Long id);
    boolean updateAuditStatus(Long id, Integer auditStatus);
    boolean removeById(Long id);
    List<Reservation> listAllForAudit();


}

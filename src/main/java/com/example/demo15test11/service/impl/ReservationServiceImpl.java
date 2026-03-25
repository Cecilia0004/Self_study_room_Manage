package com.example.demo15test11.service.impl;

import com.example.demo15test11.entity.Reservation;
import com.example.demo15test11.mapper.ReservationMapper;
import com.example.demo15test11.service.ReservationService;
import com.example.demo15test11.service.SeatService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservationServiceImpl implements ReservationService {
    @Resource
    private ReservationMapper reservationMapper;
    @Resource
    private SeatService seatService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitReservation(Reservation reservation) {
        // 1. 检查座位是否已被预约（同一日期+待签到/已签到状态）
        int count = reservationMapper.checkSeatReserved(
                reservation.getSeatId(),
                reservation.getReserveDate().toString()
        );
        if (count > 0) {
            return false; // 座位已被预约，返回失败
        }
        // 2. 新增预约记录
        boolean reserveSuccess = reservationMapper.insertReservation(reservation) > 0;
        if (!reserveSuccess){
            return false;
        }
        boolean seatLockSuccess = seatService.updateSeatStatus(reservation.getSeatId(),0);
        if (!seatLockSuccess){
            // 事务回滚：预约记录新增成功，但座位锁定失败，回滚所有操作    事务回滚是什么？
            throw new RuntimeException("预约记录创建成功，但座位锁定失败，事务回滚");
        }
        return true;
    }
//    查询我的预约记录
    @Override
    public List<Reservation> getMyReservations(Long userId) {
        return reservationMapper.selectMyReservations(userId);
    }
//    取消预约（修改状态为3-已取消）
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelReservation(Long reserveId) {

        Reservation reservation = reservationMapper.selectReservationById(reserveId);
        if (reservation==null){
            return false;
        }

        boolean cancelSuccess = reservationMapper.updateReserveStatus(reserveId, 3) > 0;
        if (!cancelSuccess){
            return false;
        }
        boolean seatUnlockSuccess = seatService.updateSeatStatus(reservation.getSeatId(),1);
        if (!seatUnlockSuccess){
            throw new RuntimeException("预约取消成功，但座位解锁失败，事务回滚");
        }
        return true;
    }

    // 新增：实现修改预约状态的方法
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateReserveStatus(Long reserveId, Integer status) {
        return reservationMapper.updateReserveStatus(reserveId, status) > 0;
    }

    // 新增：根据ID查询预约
    @Override
    public Reservation getReservationById(Long reserveId) {
        return reservationMapper.selectReservationById(reserveId);
    }
    @Override
    public Reservation getAuditDetail(Long id){
        return reservationMapper.getAuditDetail(id);
    }
//    @Override
//    public boolean updateAuditStatus(Long id, Integer auditStatus) {
//        Reservation r = new Reservation();
//        r.setId(id);
//        r.setAuditStatus(auditStatus);
//        return reservationMapper.updateAuditStatus(id, auditStatus) > 0;
//    }

    @Override
    public boolean updateAuditStatus(Long id, Integer auditStatus) {
        return reservationMapper.updateAuditStatus(id, auditStatus) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return reservationMapper.deleteById(id) > 0;
    }

    @Override
    public List<Reservation> listAllForAudit() {
        return reservationMapper.selectAllForAudit();
    }



}

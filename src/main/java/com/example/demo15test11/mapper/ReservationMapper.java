package com.example.demo15test11.mapper;

import com.example.demo15test11.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ReservationMapper {
    // 新增预约记录
    int insertReservation(Reservation reservation);

    // 根据用户ID查询我的预约（参数改为Long）
    List<Reservation> selectMyReservations(@Param("userId") Long userId);

    // 修改预约状态（取消预约，参数改为Long）
    int updateReserveStatus(@Param("reserveId") Long reserveId, @Param("status") Integer status);

    // 检查座位是否已被预约（参数改为Long）
    int checkSeatReserved(@Param("seatId") Long seatId, @Param("reserveDate") String reserveDate);

    //根据预约ID查询预约详情
    Reservation selectReservationById(@Param("reserveId") Long reserveId);
    Reservation getAuditDetail(@Param("id") Long id);
//    @Update("UPDATE reservation SET audit_status = #{auditStatus}, update_time = NOW() WHERE id = #{id}")
//    int updateAuditStatus(@Param("id") Long id, @Param("auditStatus") Integer auditStatus);
    int deleteById(Long id);

    /**
     * 管理端：查询全部预约记录（含用户、自习室、座位关联）
     */
    List<Reservation> selectAllForAudit();

    /**
     * 通用：修改审核状态
     */
    int updateAuditStatus(@Param("id") Long id, @Param("auditStatus") Integer auditStatus);



}

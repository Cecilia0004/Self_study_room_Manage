package com.example.demo15test11.mapper;

import com.example.demo15test11.entity.Seat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SeatMapper {
//    自习室ID查询座位
    List<Seat> selectSeatsByRoomId(@Param("roomId") Long roomId);
    // 新增：更新座位状态
    int updateSeatStatus(@Param("seatId") Long seatId,@Param("status") Integer status);
}

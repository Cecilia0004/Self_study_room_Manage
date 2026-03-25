package com.example.demo15test11.service;

import com.example.demo15test11.entity.StudyRoom;
import com.example.demo15test11.vo.AdminDashVO;
import com.example.demo15test11.vo.TodayReserveVO;

import java.util.List;

public interface StudyRoomService {

    List<StudyRoom> getAllRooms();

    List<StudyRoom> getRoomWithRemainSeats();

    /* 管理员首页：4 个数字 + 今日预约列表 */
    AdminDashVO getDashBoard();   // 4 个数字
    List<TodayReserveVO> getTodayReservations(); // 今日预约

    StudyRoom getById(Long id);
    void updateById(StudyRoom room);
    /* 仅更新状态（快速切换用） */
    void toggleStatus(Long id);

    List<StudyRoom> getAllRoomsAdmin();
    List<StudyRoom> searchRooms(String kw, Integer status);

    // StudyRoomService.java



}

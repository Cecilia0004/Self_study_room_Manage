package com.example.demo15test11.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.demo15test11.entity.StudyRoom;
import com.example.demo15test11.mapper.StudyRoomMapper;
import com.example.demo15test11.service.StudyRoomService;
import com.example.demo15test11.vo.AdminDashVO;
import com.example.demo15test11.vo.TodayReserveVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static com.baomidou.mybatisplus.core.toolkit.Wrappers.lambdaQuery;
import static com.baomidou.mybatisplus.extension.toolkit.Db.list;

@Service
public class StudyRoomServiceImpl implements StudyRoomService{
    @Autowired
    private StudyRoomMapper studyRoomMapper;

    @Override
    public List<StudyRoom> getAllRooms() {
        return studyRoomMapper.selectAllRooms();
    }

    @Override
    public List<StudyRoom> getRoomWithRemainSeats() {
        List<StudyRoom> roomList = studyRoomMapper.selectRoomWithRemainSeats();
        for (StudyRoom room : roomList) {
            // 修正：用驼峰的get方法
            Integer available = room.getAvailableSeats() == null ? 0 : room.getAvailableSeats();
            Integer occupied = room.getOccupiedSeats() == null ? 0 : room.getOccupiedSeats();
            // 修正：用驼峰的set方法
            room.setRemainSeats(available - occupied);
        }
        return roomList;
    }

    @Override
    public AdminDashVO getDashBoard(){
        return studyRoomMapper.getDashBoard();
    }
    @Override
    public List<TodayReserveVO> getTodayReservations(){
        return studyRoomMapper.getTodayReservations();
    }

    @Override
    public StudyRoom getById(Long id){
        return studyRoomMapper.selectById(id);
    }

    @Override
    public void updateById(StudyRoom room){
        studyRoomMapper.updateById(room);
    }

    @Override
    public void toggleStatus(Long id){
        StudyRoom r = studyRoomMapper.selectById(id);
        int newStatus = r.getStatus() == 1 ? 0 : 1;
        studyRoomMapper.updateStatus(id, newStatus);   // 自己写的 SQL
    }

    @Override
    public List<StudyRoom> getAllRoomsAdmin() {
        return studyRoomMapper.selectAllRoomsAdmin();
    }

//    @Override
//    public List<StudyRoom> searchRooms(String kw, Integer status) {
//        return lambdaQuery()
//                .like(kw != null && !kw.isBlank(), StudyRoom::getRoomName, kw)
//                .or()
//                .like(kw != null && !kw.isBlank(), StudyRoom::getLocation, kw)
//                .or()
//                .like(kw != null && !kw.isBlank(), StudyRoom::getId, kw)
//                .eq(status != null, StudyRoom::getStatus, status)
//                .list();
//    }


    @Override
    public List<StudyRoom> searchRooms(String kw, Integer status) {
        return studyRoomMapper.searchRooms(kw, status);
    }




}

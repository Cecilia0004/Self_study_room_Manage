package com.example.demo15test11.controller;

import com.example.demo15test11.entity.StudyRoom;
import com.example.demo15test11.mapper.StudyRoomMapper;
import com.example.demo15test11.service.StudyRoomService;
import com.example.demo15test11.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class StudyRoomController {
    @Autowired
    private StudyRoomService studyRoomService;

    @GetMapping("/getStudyRooms")
    public List<StudyRoom> getStudyRooms(){
        return studyRoomService.getAllRooms();
    }

    @GetMapping("/getStudyRoomsWithRemainSeats")
    public List<StudyRoom> getStudyRoomsWithRemainSeats(){
        return studyRoomService.getRoomWithRemainSeats();
    }

    /* ===== 自习室管理 ===== */
    @GetMapping("/room/{id}")               // 回显用
    public StudyRoom getRoomById(@PathVariable Long id){
        return studyRoomService.getById(id);
    }

    @PostMapping("/room/update")            // 保存编辑
    public Result<Void> updateRoom(@RequestBody StudyRoom room){
        studyRoomService.updateById(room);
        return Result.success();
    }

    // 快速切换状态
    @PostMapping("/room/toggleStatus")
    public Result<Void> toggleRoomStatus(@RequestParam Long id){
        studyRoomService.toggleStatus(id);   // ← 用你自己的手写方法
        return Result.success();
    }


    @GetMapping("/admin/allRooms")
    public List<StudyRoom> allRoomsAdmin(){
        return studyRoomService.getAllRoomsAdmin();
    }

    /* 管理端：按关键字+状态搜索 */
    // StudyRoomController 里已有
    @GetMapping("/admin/rooms/search")
    public List<StudyRoom> searchRooms(@RequestParam(required = false) String kw,
                                       @RequestParam(required = false) Integer status){
        return studyRoomService.searchRooms(kw, status);
    }

    @Autowired          // ← 补上
    private StudyRoomMapper studyRoomMapper;
    // StudyRoomController.java
    @PostMapping("/room/add")
    public Result<Void> addRoom(@RequestBody StudyRoom room){
        studyRoomMapper.insert(room); // 直接使用 Mapper 插入
        return Result.success();
    }
}//（提供接口）

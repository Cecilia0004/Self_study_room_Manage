package com.example.demo15test11.service.impl;

import com.example.demo15test11.entity.Seat;
import com.example.demo15test11.mapper.SeatMapper;
import com.example.demo15test11.service.SeatService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeatServiceImpl implements SeatService {
    @Resource
    private SeatMapper seatMapper;
    @Override
    public List<Seat> getSeatsByRoomId(Long roomId){
        return seatMapper.selectSeatsByRoomId(roomId);
    }
    @Override
    public boolean updateSeatStatus(Long seatId,Integer status){
        return seatMapper.updateSeatStatus(seatId,status) > 0;
    }
}

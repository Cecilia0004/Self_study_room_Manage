package com.example.demo15test11.service;

import com.example.demo15test11.entity.Seat;

import java.util.List;

public interface SeatService {
    List<Seat> getSeatsByRoomId(Long roomId);
    boolean updateSeatStatus(Long seatId,Integer status);
}

package com.example.demo15test11.mapper;

import com.example.demo15test11.entity.StudyRoom;
import com.example.demo15test11.vo.AdminDashVO;
import com.example.demo15test11.vo.TodayReserveVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudyRoomMapper {
    //查询所有用户      用来进行数据库操作的，写方法的
    List<StudyRoom> selectAllRooms();

    //查询剩余座位
    List<StudyRoom> selectRoomWithRemainSeats();

    /* 管理员首页：4 个数字 + 今日预约列表 */
    AdminDashVO getDashBoard();   // 4 个数字

    List<TodayReserveVO> getTodayReservations();

    /* 单条查询 */
    /* 单条查询 */
    StudyRoom selectById(Long id);

    /* 全字段更新 */
    int updateById(StudyRoom room);

    /* 仅更新状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    List<StudyRoom> selectAllRoomsAdmin();
    List<StudyRoom> searchRooms(@Param("kw") String kw, @Param("status") Integer status);

    // 新增：插入自习室（和你Controller调用的insert方法对应）
    int insert(StudyRoom room);

}

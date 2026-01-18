package com.itheima.huadianchat.common.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.huadianchat.common.chat.domain.entity.PointsRecord;
import com.itheima.huadianchat.common.chat.domain.entity.RoomFriend;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.mapstruct.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PointsRecordMapper extends BaseMapper<PointsRecord> {
    @Select("SELECT SUM(points) FROM points_record WHERE user_id  = #{userId} AND type =#{type} AND create_time >= #{begin} AND create_time<= #{end}")
    int queryUserTodayPoint(@Param("userId") Long userId, @Param("type") Integer type, @Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end);


     //插入积分记录（如果需要手动插入）

    @Insert("INSERT INTO points_record (user_id, type, points, create_time) " +
            "VALUES (#{userId}, #{type}, #{points}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertPointsRecord(PointsRecord record);

    @Select("SELECT  type , SUM(points) points  FROM points_record WHERE user_id  = #{userId} AND create_time >= #{begin} AND create_time<= #{end} GROUP BY type")
    List<PointsRecord> queryMyPointToday(@Param("userId") Long userId, @Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end);
}

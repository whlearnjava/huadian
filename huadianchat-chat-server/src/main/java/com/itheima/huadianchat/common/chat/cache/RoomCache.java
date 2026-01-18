package com.itheima.huadianchat.common.chat.cache;


import com.itheima.huadianchat.common.chat.dao.RoomDao;
import com.itheima.huadianchat.common.chat.dao.RoomFriendDao;
import com.itheima.huadianchat.common.chat.domain.entity.Room;
import com.itheima.huadianchat.common.common.constant.RedisKey;
import com.itheima.huadianchat.common.common.service.cache.AbstractRedisStringCache;
import com.itheima.huadianchat.common.user.dao.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Description: 房间基本信息的缓存
 */
@Component
public class RoomCache extends AbstractRedisStringCache<Long, Room> {
    @Autowired
    private UserDao userDao;
    @Autowired
    private RoomDao roomDao;
    @Autowired
    private RoomFriendDao roomFriendDao;

    @Override
    protected String getKey(Long roomId) {
        return RedisKey.getKey(RedisKey.ROOM_INFO_STRING, roomId);
    }

    @Override
    protected Long getExpireSeconds() {
        return 5 * 60L;
    }

    @Override
    protected Map<Long, Room> load(List<Long> roomIds) {
        List<Room> rooms = roomDao.listByIds(roomIds);
        return rooms.stream().collect(Collectors.toMap(Room::getId, Function.identity()));
    }
}

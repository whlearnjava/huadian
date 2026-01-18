package com.itheima.huadianchat.common.common.event.listener;

import com.itheima.huadianchat.common.chat.dao.MessageDao;
import com.itheima.huadianchat.common.common.event.UserBlackEvent;
import com.itheima.huadianchat.common.user.domain.enums.WSBaseResp;
import com.itheima.huadianchat.common.user.domain.enums.WSRespTypeEnum;
import com.itheima.huadianchat.common.user.domain.vo.response.ws.WSBlack;
import com.itheima.huadianchat.common.user.service.WebSocketService;
import com.itheima.huadianchat.common.user.service.cache.UserCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * ClassName: UserBlackListener
 * Package: com.itheima.huadianchat.common.common.event.listener
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/2 17:50
 * @Version 1.0
 */
@Slf4j
@Component
public class UserBlackListener {
    @Autowired
    private MessageDao messageDao;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private UserCache userCache;
    @Async
    @EventListener(classes = UserBlackEvent.class)
    public void refreshRedis(UserBlackEvent event) {
        userCache.evictBlackMap();
        userCache.remove(event.getUser().getId());
    }

    @Async
    @EventListener(classes = UserBlackEvent.class)
    public void deleteMsg(UserBlackEvent event) {
        messageDao.invalidByUid(event.getUser().getId());
    }

    @Async
    @EventListener(classes = UserBlackEvent.class)
    public void sendPush(UserBlackEvent event) {
        Long uid = event.getUser().getId();
        WSBaseResp<WSBlack> resp = new WSBaseResp<>();
        WSBlack black = new WSBlack(uid);
        resp.setData(black);
        resp.setType(WSRespTypeEnum.BLACK.getType());
        webSocketService.sendToAllOnline(resp, uid);
    }
}

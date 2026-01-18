package com.itheima.huadianchat.common.common.event.listener;


import com.itheima.huadian.transaction.service.MQProducer;
import com.itheima.huadianchat.common.chat.cache.GroupMemberCache;
import com.itheima.huadianchat.common.chat.cache.HotRoomCache;
import com.itheima.huadianchat.common.chat.cache.RoomCache;
import com.itheima.huadianchat.common.chat.dao.ContactDao;
import com.itheima.huadianchat.common.chat.dao.MessageDao;
import com.itheima.huadianchat.common.chat.dao.RoomDao;
import com.itheima.huadianchat.common.chat.dao.RoomFriendDao;
import com.itheima.huadianchat.common.chat.domain.entity.Message;
import com.itheima.huadianchat.common.chat.domain.entity.Room;
import com.itheima.huadianchat.common.chat.domain.enums.HotFlagEnum;
import com.itheima.huadianchat.common.chat.service.ChatService;
import com.itheima.huadianchat.common.common.constant.MQConstant;
import com.itheima.huadianchat.common.common.domain.dto.dto.MsgSendMessageDTO;
import com.itheima.huadianchat.common.common.event.MessageSendEvent;
import com.itheima.huadianchat.common.user.service.WebSocketService;
import com.itheima.huadianchat.common.user.service.cache.UserCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.validation.constraints.NotNull;
import java.util.Objects;

/**
 * 消息发送监听器
 *
 */
@Slf4j
@Component
public class MessageSendListener {
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private ChatService chatService;
    @Autowired
    private MessageDao messageDao;
    @Autowired
    private RoomCache roomCache;
    @Autowired
    private RoomDao roomDao;
    @Autowired
    private GroupMemberCache groupMemberCache;
    @Autowired
    private UserCache userCache;
    @Autowired
    private RoomFriendDao roomFriendDao;
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
    @Autowired
    private ContactDao contactDao;
    @Autowired
    private HotRoomCache hotRoomCache;
    @Autowired
    private MQProducer mqProducer;

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT, classes = MessageSendEvent.class, fallbackExecution = true)
    public void messageRoute(MessageSendEvent event) {
        Long msgId = event.getMsgId();
        mqProducer.sendSecureMsg(MQConstant.SEND_MSG_TOPIC, new MsgSendMessageDTO(msgId), msgId);
    }


    public boolean isHotRoom(Room room) {
        return Objects.equals(HotFlagEnum.YES.getType(), room.getHotFlag());
    }


}
